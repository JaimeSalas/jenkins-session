pipeline {
    agent none

    environment {
        IMAGE_NAME = "local-node24-app"
        IMAGE_TAG  = "${env.BUILD_NUMBER}"
        FULL_IMAGE = "${IMAGE_NAME}:${IMAGE_TAG}"
        DIND_ARGS  = "-u root -v /var/run/docker.sock:/var/run/docker.sock"
    }

    stages {
        stage('Audit Nodejs 24 Dependencies') {
            agent {
                docker {
                    image 'node:24-alpine'
                }
            }
            steps {
                dir("${WORKSPACE}/solution") {
                    sh 'node -v'
                    sh 'npm audit --audit-level=high --json > npm-audit-report.json'
                }
            }
            post {
                always {
                    // Path is relative to the workspace root
                    archiveArtifacts artifacts: 'solution/npm-audit-report.json', allowEmptyArchive: true
                }
            }
        }

        stage('Scan Lockfiles') {
            agent {
                docker {
                    image 'aquasec/trivy:latest'
                    args '--entrypoint=""'
                }
            }
            environment {
                HOME = '/tmp'
                TRIVY_CACHE_DIR = '/tmp/trivy-cache'
            }
            steps {
                dir("${WORKSPACE}/solution") {
                    sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --format json -o node-deps-report.json .'
                    sh 'trivy config --severity HIGH,CRITICAL --exit-code 0 .'
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'solution/node-deps-report.json', allowEmptyArchive: true
                }
            }
        }

        stage('Build Docker Image') {
            agent any

            steps {
                dir("${WORKSPACE}/solution") {
                    sh 'docker build -t ${FULL_IMAGE} .'
                }
            }
        }

        stage('Scan Built Docker Image') {
            agent {
                docker {
                    image 'aquasec/trivy:latest'
                    args "--entrypoint=\"\" ${DIND_ARGS}"
                }
            }
            steps {
                dir("${WORKSPACE}/solution") {
                    // Trivy connects to DinD over DOCKER_HOST to scan the built image
                    sh 'trivy image --severity HIGH,CRITICAL --format json -o docker-image-report.json ${FULL_IMAGE} || true'
                    catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
                        sh 'trivy image --severity HIGH,CRITICAL --exit-code 1 ${FULL_IMAGE}'
                    }
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'solution/docker-image-report.json', allowEmptyArchive: true
                }
            }
        }
    }

    post {
        always {
            node('built-in') {
                sh 'docker rmi ${FULL_IMAGE} || true'
            }
        }
    }
}

