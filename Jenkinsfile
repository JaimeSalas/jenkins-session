pipeline {
    agent none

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
    }
}