pipeline {
    agent any

    environment {
        DOCKER_USER = 'marambenwarred'
        IMAGE_NAME  = 'backend-app'
        IMAGE_TAG   = 'latest'
        FULL_IMAGE  = "${DOCKER_USER}/${IMAGE_NAME}:${IMAGE_TAG}"
        NETWORK     = 'app-network'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/marambenwarred1-bit/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean test -Dtest=!BackendApplicationTests -Dsurefire.failIfNoSpecifiedTests=false'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn sonar:sonar \
                                -Dsonar.projectKey=devops-backend-pipeline \
                                -Dsonar.host.url=$SONAR_HOST_URL \
                                -Dsonar.token=$SONAR_AUTH_TOKEN
                        '''
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} ."
                    sh "docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${FULL_IMAGE}"
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'docker-registry-creds',
                    usernameVariable: 'DOCKER_USERNAME',
                    passwordVariable: 'DOCKER_PASSWORD'
                )]) {
                    sh 'echo "$DOCKER_PASSWORD" | docker login -u "$DOCKER_USERNAME" --password-stdin'
                    sh "docker push ${FULL_IMAGE}"
                }
            }
        }

        stage('Déploiement MySQL') {
            steps {
                sh """
                    docker network inspect ${NETWORK} >/dev/null 2>&1 || docker network create ${NETWORK}
                    if [ -z "\$(docker ps -q -f name=^/${'mysql'}\$)" ]; then
                        docker rm -f mysql >/dev/null 2>&1 || true
                        docker run -d \\
                            --name mysql \\
                            --network ${NETWORK} \\
                            -e MYSQL_ROOT_PASSWORD=root \\
                            -e MYSQL_DATABASE=test_db \\
                            -p 3307:3306 \\
                            mysql:8.0
                        sleep 20
                    fi
                """
            }
        }

        stage('Déploiement backend-app') {
            steps {
                sh """
                    docker rm -f backend-app >/dev/null 2>&1 || true
                    docker pull ${FULL_IMAGE}
                    docker run -d \\
                        --name backend-app \\
                        --network ${NETWORK} \\
                        -p 8081:8080 \\
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false" \\
                        -e SPRING_DATASOURCE_USERNAME=root \\
                        -e SPRING_DATASOURCE_PASSWORD=root \\
                        ${FULL_IMAGE}
                    sleep 15
                """
            }
        }

        stage('Vérification avec logs') {
            steps {
                sh 'docker ps'
                sh 'docker logs backend-app'
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
