pipeline {
    agent any

    stages {
        stage('Vérifier Compose') {
            steps {
                sh 'docker compose config -q'
            }
        }

        stage('Maven Build & Tests') {
            steps {
                withEnv([
                    'DB_URL=jdbc:mysql://172.17.0.1:3307/test_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false',
                    'DB_USERNAME=root'
                ]) {
                    sh '''
                        set +x
                        DB_PASSWORD=$(docker exec minikube \
                          /var/lib/minikube/binaries/v1.37.0/kubectl \
                          --kubeconfig=/etc/kubernetes/admin.conf \
                          get secret mysql-secret \
                          -o jsonpath='{.data.password}' | base64 -d)

                        export DB_PASSWORD
                        cd backend
                        chmod +x mvnw
                        ./mvnw clean package -DskipTests
                    '''
                }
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

                        printf '%s' "$DOCKERHUB_TOKEN" | docker login \
                          -u "$DOCKERHUB_USER" --password-stdin

                        for s in backend frontend; do
                            docker tag "atelier4-$s:${BUILD_NUMBER}" \
                              "$DOCKERHUB_USER/atelier4-$s:${BUILD_NUMBER}"
                            docker push "$DOCKERHUB_USER/atelier4-$s:${BUILD_NUMBER}"
                        done
                    '''
                }
            }
        }

        stage('Déployer sur Kubernetes') {
            steps {
                sh '''
                    K="docker exec minikube /var/lib/minikube/binaries/v1.37.0/kubectl --kubeconfig=/etc/kubernetes/admin.conf"

                    for s in backend frontend; do
                        docker save "atelier4-$s:${BUILD_NUMBER}" | \
                          docker exec -i minikube ctr -n k8s.io images import -

                        $K set image deployment/$s \
                          $s=docker.io/library/atelier4-$s:${BUILD_NUMBER}

                        $K rollout status deployment/$s --timeout=600s
                    done
                '''
            }
        }
    }
}
