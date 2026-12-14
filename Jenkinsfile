pipeline {
    agent any

    triggers {
        pollSCM('* * * * *')   // check GitHub every minute; build automatically on a new push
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
            steps { bat 'mvn -B clean compile' }
        }
        stage('Test') {
            steps { bat 'mvn -B test' }
            post {
                always { junit 'target/surefire-reports/*.xml' }
            }
        }
        stage('Package') {
            steps { bat 'mvn -B package -DskipTests' }
        }
        stage('Docker Build') {
            steps { bat 'docker build -t %IMAGE_NAME%:%IMAGE_TAG% .' }
        }
        stage('Run Container') {
            steps {
                // Secret-text credential 'slack-webhook' = Slack Incoming Webhook URL (app posts task events to Slack)
                withCredentials([string(credentialsId: 'slack-webhook', variable: 'SLACK_WEBHOOK_URL')]) {
                    bat '''
                      docker rm -f stm || ver >nul
                      docker run -d --name stm -p 9091:8080 -e SLACK_WEBHOOK_URL=%SLACK_WEBHOOK_URL% %IMAGE_NAME%:%IMAGE_TAG%
                      ping -n 16 127.0.0.1 >nul
                      curl.exe -f http://localhost:9091/health
                    '''
                }
            }
        }
    }

    post {
        success {
            slackSend(channel: '#devops-builds', color: 'good', tokenCredentialId: 'slacks-token',
                message: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BUILD_URL})")
        }
        failure {
            slackSend(channel: '#devops-builds', color: 'danger', tokenCredentialId: 'slacks-token',
                message: "FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BUILD_URL})")
        }
    }
}
