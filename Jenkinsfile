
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
        

stage('SonarQube Analysis') {
    steps {
        echo 'Starting SonarQube Cloud Analysis'

        withSonarQubeEnv('SonarCloud') {
            sh '''
                mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                -Dsonar.projectKey=AbhishekK612_taxi-booking-app \
                -Dsonar.organization=abhishekk612 \
                -Dsonar.host.url=https://sonarcloud.io
            '''
        }
    }
}
        
        stage('Quality Gate') {
            steps {
                echo 'Waiting for SonarQube Quality Gate result'

                timeout(time: 2, unit: 'MINUTES') {
                    script {
                        def qualityGate = waitForQualityGate()

                        echo "SonarQube Quality Gate Status: ${qualityGate.status}"

                        if (qualityGate.status != 'OK') {
                            error "Pipeline stopped: SonarQube Quality Gate failed!"
                        }
                    }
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
        
        stage('Trivy Image Scan') {
            steps {
                echo 'Scanning Docker Image for Vulnerabilities'

                sh '''
                    mkdir -p /var/tmp/trivy-tmp

                    TMPDIR=/var/tmp/trivy-tmp trivy image \
                        --exit-code 1 \
                        --severity HIGH,CRITICAL \
                        441618596903.dkr.ecr.ap-southeast-2.amazonaws.com/taxi-booking:${BUILD_NUMBER}
                '''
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
        

       


stage('Deploy') {
    steps {
        echo 'Deploying Taxi Booking Application'

        sshagent(credentials: ['taxiapp-ssh-key']) {
            sh '''
                ssh -o StrictHostKeyChecking=yes ec2-user@15.134.186.190 "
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

        emailext(
            subject: "SUCCESS: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
            body: """
                <h2>Taxi Booking Deployment Successful</h2>
                <p><b>Job:</b> ${env.JOB_NAME}</p>
                <p><b>Build Number:</b> ${env.BUILD_NUMBER}</p>
                <p><b>Status:</b> SUCCESS</p>
                <p><b>Build URL:</b> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
            """,
            to: 'abhiskatageri@gmail.com'
        )
    }

    failure {
        echo 'Taxi Booking CI/CD Pipeline FAILURE'

        emailext(
            subject: "FAILURE: ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
            body: """
                <h2>Taxi Booking Pipeline Failed</h2>
                <p><b>Job:</b> ${env.JOB_NAME}</p>
                <p><b>Build Number:</b> ${env.BUILD_NUMBER}</p>
                <p><b>Status:</b> FAILURE</p>
                <p><b>Build URL:</b> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
            """,
            to: 'abhiskatageri@gmail.com'
        )
    }
}

}

