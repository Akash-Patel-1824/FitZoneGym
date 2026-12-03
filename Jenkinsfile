pipeline {
    agent any

    environment {
        AWS_REGION = 'us-east-1'
        AWS_ACCOUNT_ID = '224603709851'
        ECR_REPO = 'fitzone-app'
        IMAGE_TAG = 'latest'
        APP_SERVER = '10.0.1.7'
    }

    stages {

        stage('Git Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build -t $ECR_REPO:$IMAGE_TAG .
                '''
            }
        }

        stage('ECR Login') {
            steps {
                sh '''
                    aws ecr get-login-password --region $AWS_REGION |
                    docker login --username AWS --password-stdin \
                    $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com
                '''
            }
        }

        stage('Push to ECR') {
            steps {
                sh '''
                    docker tag $ECR_REPO:$IMAGE_TAG \
                    $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPO:$IMAGE_TAG

                    docker push \
                    $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPO:$IMAGE_TAG
                '''
            }
        }

        stage('Deploy to App Server') {
            steps {
                sh '''
                    ssh -i /var/lib/jenkins/.ssh/id_ed25519 \
                    -o StrictHostKeyChecking=accept-new \
                    ec2-user@$APP_SERVER '
                    
                    aws ecr get-login-password --region us-east-1 |
                    docker login --username AWS --password-stdin \
                    224603709851.dkr.ecr.us-east-1.amazonaws.com

                    docker pull \
                    224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-app:latest

                    docker rm -f fitzone-app || true

                    docker run -d \
                    --name fitzone-app \
                    --restart unless-stopped \
                    -p 8080:8080 \
                    224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-app:latest
                    '
                '''
            }
        }
    }

    post {
        success {
            echo 'FitZone application deployed successfully!'
        }

        failure {
            echo 'FitZone pipeline failed. Check Console Output.'
        }
    }
}