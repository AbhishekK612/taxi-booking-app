
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Taxi Booking source code'
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                echo 'Starting Maven Build'

                withEnv([
                    'JAVA_HOME=/usr/lib/jvm/java-21-amazon-corretto.x86_64',
                    'PATH+JAVA=/usr/lib/jvm/java-21-amazon-corretto.x86_64/bin'
                ]) {
                    sh 'java -version'
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Unit Test') {
            steps {
                echo 'Running Unit Tests'

                withEnv([
                    'JAVA_HOME=/usr/lib/jvm/java-21-amazon-corretto.x86_64',
                    'PATH+JAVA=/usr/lib/jvm/java-21-amazon-corretto.x86_64/bin'
                ]) {
                    sh 'mvn test'
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Taxi Booking Docker Image'

                sh """
                    docker build -t 441618596903.dkr.ecr.ap-southeast-2.amazonaws.com/taxi-booking:${BUILD_NUMBER} .
                """
            }
        }

        stage('ECR Login') {
            steps {
                echo 'Authenticating with AWS ECR'

                sh '''
                    aws ecr get-login-password --region ap-southeast-2 |
                    docker login --username AWS --password-stdin 441618596903.dkr.ecr.ap-southeast-2.amazonaws.com
                '''
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Pushing Docker Image to AWS ECR'

                sh '''
                    docker push 441618596903.dkr.ecr.ap-southeast-2.amazonaws.com/taxi-booking:${BUILD_NUMBER}
                '''
            }
        }
        stage('Failure Test') {
    steps {
        echo 'Testing Jenkins failure handling'
        sh 'exit 1'
    }
}

       


stage('Deploy') {
    steps {
        echo 'Deploying Taxi Booking Application'

        sshagent(credentials: ['taxiapp-ssh-key']) {
            sh '''
                ssh -o StrictHostKeyChecking=yes ec2-user@3.25.187.81 "
                    aws ecr get-login-password --region ap-southeast-2 |
                    sudo docker login --username AWS --password-stdin 441618596903.dkr.ecr.ap-southeast-2.amazonaws.com &&
                    
                    sudo docker pull 441618596903.dkr.ecr.ap-southeast-2.amazonaws.com/taxi-booking:${BUILD_NUMBER} &&
                    
                    sudo docker stop taxi-booking-app || true
                    sudo docker rm taxi-booking-app || true
                    
                    sudo docker run -d \
                        --name taxi-booking-app \
                        --restart unless-stopped \
                        -p 8080:8080 \
                        441618596903.dkr.ecr.ap-southeast-2.amazonaws.com/taxi-booking:${BUILD_NUMBER}
                "
            '''
        }
    }
}



    }
post {
    always {
        echo 'Pipeline execution completed'
    }

    success {
        echo 'Taxi Booking CI/CD Pipeline SUCCESS'
    }

    failure {
        echo 'Taxi Booking CI/CD Pipeline FAILURE'
    }
}
}

