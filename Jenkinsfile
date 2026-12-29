
pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo 'GitHub source code checked out'
            }
        }

        stage('Verify Tools') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'git --version'
            }
        }

        stage('Build and Test') {
            steps {
                sh 'mvn clean verify'
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts(
                    artifacts: '**/target/*.war, **/target/*.jar',
                    allowEmptyArchive: true
                )
            }
        }
    }

    post {
        success {
            echo 'Taxi Booking CI pipeline successful'
        }

        failure {
            echo 'Taxi Booking CI pipeline failed'
        }
    }
}
