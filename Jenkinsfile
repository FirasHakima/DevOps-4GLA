// on va ecrire le code du jenkinsfile pour definir le pipeline CI/CD
pipeline {
    agent { label 'agent-java' }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        IMAGE_NAME = "${env.DOCKERHUB_REPO ?: 'task-management'}"
        IMAGE_TAG = "${env.BUILD_NUMBER}"
        CI_NETWORK = 'ci-network'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Secret scan') {
            steps {
                sh '''
                    docker run --rm \
                        -v "$PWD:/repo" \
                        zricethezav/gitleaks:latest \
                        detect --source=/repo --config=/repo/.gitleaks.toml --no-git
                '''
            }
        }

        stage('Unit tests') {
            steps {
                sh 'mvn clean test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Integration tests') {
            steps {
                sh 'mvn verify -Dskip.unit.tests=true'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
                }
            }
        }

        stage('SonarQube') {
            when {
                allOf {
                    expression { return env.SONAR_HOST_URL?.trim() }
                    expression { return env.SONAR_TOKEN?.trim() }
                }
            }
            steps {
                sh 'mvn sonar:sonar -Dsonar.host.url=$SONAR_HOST_URL -Dsonar.login=$SONAR_TOKEN'
            }
        }

        stage('Functional tests') {
            steps {
                sh '''
                    docker network inspect "$CI_NETWORK" >/dev/null 2>&1 || docker network create "$CI_NETWORK"
                    docker compose -f compose.test.yaml down --remove-orphans || true
                    docker compose -f compose.test.yaml up -d --build
                    for i in $(seq 1 60); do
                        curl -fsS http://task-app:8080/actuator/health >/dev/null && break
                        sleep 2
                    done
                    curl -fsS http://task-app:8080/actuator/health >/dev/null
                    mvn -Pui-tests verify \
                        "-Dselenium.remote-url=http://task-selenium:4444" \
                        "-Dapp.base-url=http://task-app:8080"
                '''
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
                    sh 'docker compose -f compose.test.yaml down --remove-orphans || true'
                }
            }
        }

        stage('Build and package') {
            steps {
                sh 'mvn -DskipTests package'
            }
        }

        stage('Docker image') {
            steps {
                sh '''
                    docker build -t "$IMAGE_NAME:$IMAGE_TAG" .
                    docker tag "$IMAGE_NAME:$IMAGE_TAG" "$IMAGE_NAME:latest"
                '''
            }
        }

        stage('Trivy scan') {
            steps {
                sh '''
                    docker run --rm \
                        -v /var/run/docker.sock:/var/run/docker.sock \
                        aquasec/trivy:latest image \
                        --severity HIGH,CRITICAL \
                        --exit-code 1 \
                        "$IMAGE_NAME:$IMAGE_TAG"
                '''
            }
        }

        stage('Publish image') {
            when {
                allOf {
                    branch 'main'
                    expression { return env.DOCKERHUB_REPO?.trim() }
                }
            }
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub',
                    usernameVariable: 'DOCKERHUB_USERNAME',
                    passwordVariable: 'DOCKERHUB_PASSWORD'
                )]) {
                    sh '''
                        echo "$DOCKERHUB_PASSWORD" | docker login -u "$DOCKERHUB_USERNAME" --password-stdin
                        docker push "$IMAGE_NAME:$IMAGE_TAG"
                        docker push "$IMAGE_NAME:latest"
                    '''
                }
            }
        }

        stage('Deploy') {
            when {
                branch 'main'
            }
            steps {
                sh '''
                    docker network inspect "$CI_NETWORK" >/dev/null 2>&1 || docker network create "$CI_NETWORK"
                    docker compose -f compose.deploy.yaml up -d --build
                    for i in $(seq 1 60); do
                        curl -fsS http://task-app:8080/actuator/health >/dev/null && break
                        sleep 2
                    done
                    curl -fsS http://task-app:8080/actuator/health >/dev/null
                '''
            }
        }

        stage('OWASP ZAP') {
            when {
                branch 'main'
            }
            steps {
                sh '''
                    docker run --rm \
                        --network "$CI_NETWORK" \
                        -v "$WORKSPACE/zap:/zap/wrk" \
                        ghcr.io/zaproxy/zaproxy:stable \
                        zap-baseline.py -t http://task-app:8080 -r zap-report.html -I
                '''
                publishHTML target: [
                    allowMissing: true,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'zap',
                    reportFiles: 'zap-report.html',
                    reportName: 'OWASP ZAP Report'
                ]
            }
        }
    }

    post {
        cleanup {
            sh 'docker compose -f compose.test.yaml down --remove-orphans >/dev/null 2>&1 || true'
        }
    }
}