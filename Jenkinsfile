pipeline {
    agent any

    tools {
        maven 'Maven3'      // name configured in Manage Jenkins > Tools
        jdk   'JDK17'
    }

    environment {
        IMAGE_NAME = 'student-task-manager'
        IMAGE_TAG  = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps { sh 'mvn -B clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post {
                always { junit 'target/surefire-reports/*.xml' }
            }
        }
        stage('Package') {
            steps { sh 'mvn -B package -DskipTests' }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t $IMAGE_NAME:$IMAGE_TAG .' }
        }
        stage('Run Container') {
            steps {
                sh '''
                  docker rm -f stm || true
                  docker run -d --name stm -p 8081:8080 $IMAGE_NAME:$IMAGE_TAG
                  sleep 15
                  curl -f http://localhost:8081/health
                '''
            }
        }
    }

    post {
        success {
            slackSend(channel: '#devops-builds', color: 'good',
                message: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BUILD_URL})")
        }
        failure {
            slackSend(channel: '#devops-builds', color: 'danger',
                message: "FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BUILD_URL})")
        }
    }
}
