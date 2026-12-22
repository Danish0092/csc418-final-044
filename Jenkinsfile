
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        IMAGE_NAME = 'shopcalc-44'
        CONTAINER_NAME = 'shopcalc-44'
        APP_PORT = '8044'
        REG_NO = '044'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
                echo 'Source code checked out from GitHub'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar',
                                 fingerprint: true
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                      -t ${IMAGE_NAME}:${BUILD_NUMBER} .
                '''
            }
        }

        stage('Manual Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: 'Approve deployment of ShopCalc?',
                          ok: 'Deploy'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f ${CONTAINER_NAME} || true

                    docker run -d \
                      --name ${CONTAINER_NAME} \
                      --restart unless-stopped \
                      -p ${APP_PORT}:8080 \
                      -e REG_NO=${REG_NO} \
                      ${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    echo "Waiting for ShopCalc to start..."

                    for i in $(seq 1 30); do
                        if curl -fsS http://localhost:${APP_PORT}/health; then
                            break
                        fi
                        sleep 2
                    done

                    echo "Testing score with x=5"
                    RESULT1=$(curl -fsS \
                      "http://localhost:${APP_PORT}/score?x=5")

                    echo "Result: $RESULT1"
                    test "$RESULT1" = "55"

                    echo "Testing score with x=10"
                    RESULT2=$(curl -fsS \
                      "http://localhost:${APP_PORT}/score?x=10")

                    echo "Result: $RESULT2"
                    test "$RESULT2" = "105"

                    echo "Both smoke tests passed!"
                '''
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            sh 'docker image prune -f'
        }

        success {
            echo 'ShopCalc CI/CD pipeline completed successfully!'
        }

        failure {
            echo 'ShopCalc CI/CD pipeline failed. Check the console logs.'
        }
    }
}
