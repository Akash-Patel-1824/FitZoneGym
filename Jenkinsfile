pipeline {
    agent any

    environment {
        AWS_REGION = 'us-east-1'
        AWS_ACCOUNT_ID = '224603709851'
        ECR_REPO = 'fitzone-app'
        IMAGE_TAG = 'latest'
        APP_SERVER = '10.0.1.7'
        ECR_URI = '224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-app:latest'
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
                sh 'docker build -t $ECR_REPO:$IMAGE_TAG .'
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
                    docker tag $ECR_REPO:$IMAGE_TAG $ECR_URI
                    docker push $ECR_URI
                '''
            }
        }

        stage('Deploy to App Server') {
            steps {
                sh '''
                    ssh -i /var/lib/jenkins/.ssh/id_ed25519 \
                    -o StrictHostKeyChecking=accept-new \
                    ec2-user@$APP_SERVER '
                        set -e

                        test -f /home/ec2-user/fitzone.env

                        aws ecr get-login-password --region us-east-1 |
                        docker login --username AWS --password-stdin \
                        224603709851.dkr.ecr.us-east-1.amazonaws.com

                        docker pull \
                        224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-app:latest

                        docker rm -f fitzone-app 2>/dev/null || true

                        docker run -d \
                        --name fitzone-app \
                        --restart unless-stopped \
                        --env-file /home/ec2-user/fitzone.env \
                        -p 8080:8080 \
                        224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-app:latest

                        sleep 15

                        if [ "$(docker inspect -f "{{.State.Running}}" fitzone-app)" != "true" ]; then
                            docker logs --tail 80 fitzone-app
                            exit 1
                        fi

                        echo "FitZone container is running"
                    '
                '''
            }
        }
    }

    post {
        success {
            echo 'FitZone build and deployment completed successfully!'
        }

        failure {
            echo 'FitZone pipeline failed. Check Console Output.'
        }
    }
}