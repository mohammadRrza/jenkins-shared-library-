package com.helper

class DockerHelper implements Serializable {
    def script

    DockerHelper(script) {
        this.script = script
    }

    void buildImages(List services, String dockerhubUsername, String imageTag) {
        if (!services || !dockerhubUsername || !imageTag) {
            script.error("Missing required arguments in buildImages")
        }

        services.each { service ->
            script.echo "Building image for ${service}"
            script.docker.build(
                "${dockerhubUsername}/${service}:${imageTag}",
                "./services/${service}"
            )
        }
    }

    void pushImages(List services, String dockerhubUsername, String imageTag, String credentialsId) {
        if (!services || !dockerhubUsername || !imageTag || !credentialsId) {
            script.error("Missing required arguments in pushImages")
        }

        script.docker.withRegistry('', credentialsId) {
            services.each { service ->
                script.echo "Pushing image for ${service}"
                script.docker.image("${dockerhubUsername}/${service}:${imageTag}").push()
                script.docker.image("${dockerhubUsername}/${service}:${imageTag}").push('latest')
            }
        }
    }
}