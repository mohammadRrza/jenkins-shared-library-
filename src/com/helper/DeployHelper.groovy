package com.helper

class DeployHelper implements Serializable {
    def script

    DeployHelper(script) {
        this.script = script
    }

    void deployWithCompose(Map config = [:]) {
        def credentialsId = config.credentialsId
        def server = config.server
        def remoteDir = config.remoteDir
        def imageTag = config.imageTag
        def composeFile = config.composeFile ?: 'deploy/docker-compose.prod.yml'

        if (!credentialsId || !server || !remoteDir || !imageTag) {
            script.error("Missing required config in deployWithCompose")
        }

        script.withCredentials([
            script.sshUserPrivateKey(
                credentialsId: credentialsId,
                keyFileVariable: 'SSH_KEY',
                usernameVariable: 'USER'
            )
        ]) {
            script.withEnv([
                "DEPLOY_SERVER=${server}",
                "REMOTE_DIR=${remoteDir}",
                "DEPLOY_TAG=${imageTag}",
                "COMPOSE_FILE_PATH=${composeFile}"
            ]) {
                script.sh '''
                    ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$USER@$DEPLOY_SERVER" "mkdir -p $REMOTE_DIR"

                    scp -i "$SSH_KEY" -o StrictHostKeyChecking=no \
                        "$COMPOSE_FILE_PATH" \
                        "$USER@$DEPLOY_SERVER:$REMOTE_DIR/docker-compose.yml"

                    ssh -i "$SSH_KEY" -o StrictHostKeyChecking=no "$USER@$DEPLOY_SERVER" "
                        cd $REMOTE_DIR
                        echo IMAGE_TAG=$DEPLOY_TAG > .env
                        docker compose pull
                        docker compose up -d
                    "
                '''
            }
        }
    }
}