
pipeline {
    agent any

    environment {
        DOCKER_USER = 'oubeidallah'
        IMAGE_NAME  = "${DOCKER_USER}/devops"
        IMAGE_TAG   = "${BUILD_NUMBER}"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 30, unit: 'MINUTES')
    }

    // Webhook GitHub (si configure)
    triggers {
        githubPush()
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                            -Dsonar.projectKey=appgestion
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                    -t $IMAGE_NAME:$IMAGE_TAG \
                    -t $IMAGE_NAME:latest backend
                '''
            }
        }

        stage('Docker Push') {
            steps {
                retry(3) {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'dockerhub-credentials',
                            usernameVariable: 'DH_USER',
                            passwordVariable: 'DH_PASS'
                        )
                    ]) {
                        sh '''
                            echo "$DH_PASS" | docker login \
                            -u "$DH_USER" --password-stdin

                            docker push $IMAGE_NAME:$IMAGE_TAG
                            docker push $IMAGE_NAME:latest
                        '''
                    }
                }
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'

            archiveArtifacts(
                artifacts: 'backend/target/*.jar',
                allowEmptyArchive: true,
                fingerprint: true
            )
        }

        success {
            echo "Pipeline OK : ${IMAGE_NAME}:${IMAGE_TAG}"
        }

        failure {
            echo 'Pipeline en echec : consultez les logs.'
        }
    }
}
