pipeline {
    agent any

    stages {
        stage('Vérifier Compose') {
            steps {
                sh 'docker compose config -q'
            }
        }

        stage('Construire les images') {
            steps {
                sh '''
                    docker build -t "atelier4-backend:${BUILD_NUMBER}" ./backend
                    docker build -t "atelier4-frontend:${BUILD_NUMBER}" ./frontend
                '''
            }
        }

        stage('Publier sur Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub',
                    usernameVariable: 'DOCKERHUB_USER',
                    passwordVariable: 'DOCKERHUB_TOKEN'
                )]) {
                    sh '''
                        set +x
                        export DOCKER_CONFIG="$(mktemp -d)"
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                        printf '%s' "$DOCKERHUB_TOKEN" |
                            docker login -u "$DOCKERHUB_USER" --password-stdin

                        for service in backend frontend; do
                            local_image="atelier4-${service}:${BUILD_NUMBER}"
                            remote_image="${DOCKERHUB_USER}/atelier4-${service}:${BUILD_NUMBER}"
                            docker tag "$local_image" "$remote_image"
                            docker push "$remote_image"
                        done
                    '''
                }
            }
        }
    }
}
