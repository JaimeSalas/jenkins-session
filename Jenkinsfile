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
                dir("${WORSPACE}/solution")
                sh 'node -v'
                sh 'node audit --audit-level=high'
            }
        }
    }
}