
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

    // GitHub Webhook
    triggers {
        githubPush()
    }

    parameters {
        booleanParam(
            name: 'WAIT_QUALITY_GATE',
            defaultValue: false,
            description: 'Attendre et appliquer le Quality Gate SonarQube'
        )
    }

    stages {

        // 1. CHECKOUT
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. INFRASTRUCTURE
        stage('Ensure Infrastructure') {
            steps {
                sh 'docker start mysql-db sonarqube || true'

                timeout(time: 2, unit: 'MINUTES') {
                    sh '''
                        until docker exec mysql-db \
                        mysqladmin ping -uroot -proot --silent; do
                            sleep 3
                        done
                    '''
                }
            }
        }

        // 3. BUILD
        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        // 4. TESTS + JACOCO
        stage('Tests & JaCoCo') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: 'backend/target/surefire-reports/*.xml'
                    )

                    archiveArtifacts(
                        artifacts: 'backend/target/site/jacoco/**',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        // 5. SONARQUBE
        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                            -Dsonar.projectKey=appgestion \
                            -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        '''
                    }
                }
            }
        }

        // 6. QUALITY GATE
        stage('Quality Gate') {
            when {
                expression {
                    return params.WAIT_QUALITY_GATE
                }
            }

            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // 7. DOCKER BUILD
        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                    -t $IMAGE_NAME:$IMAGE_TAG \
                    -t $IMAGE_NAME:latest backend
                '''
            }
        }

        // 8. DOCKER PUSH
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
            echo "Pipeline SUCCESS: ${IMAGE_NAME}:${IMAGE_TAG}"
        }

        failure {
            echo 'Pipeline FAILED: consultez les logs Jenkins.'
        }
    }
}
