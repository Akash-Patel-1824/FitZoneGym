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
                sh 'mvn -B clean package -DskipTests'
            }
        }

        stage('Build Success') {
            steps {
                echo 'FitZone Gym build completed successfully!'
            }
        }
    }
}