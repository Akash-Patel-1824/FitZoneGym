pipeline {
    agent any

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
                sh 'docker build -t fitzone-gym:latest .'
            }
        }

        stage('ECR Login') {
            steps {
                sh '''
                aws ecr get-login-password --region us-east-1 |
                docker login --username AWS --password-stdin 224603709851.dkr.ecr.us-east-1.amazonaws.com
                '''
            }
        }

        stage('Push to ECR') {
            steps {
                sh '''
                docker tag fitzone-gym:latest 224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-gym:latest
                docker push 224603709851.dkr.ecr.us-east-1.amazonaws.com/fitzone-gym:latest
                '''
            }
        }
    }
}