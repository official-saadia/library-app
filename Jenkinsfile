pipeline {
    agent none
    options {
        skipDefaultCheckout()
        timeout(time: 15, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    parameters {
        booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: 'Skip the Test stage')
        booleanParam(name: 'DEPLOY_TO_CLIENT', defaultValue: true, description: 'Deploy and smoke test on the client')
        string(name: 'APP_PORT', defaultValue: '8080', description: 'Port the app listens on')
    }
    environment {
        APP_PORT = "${params.APP_PORT}"
    }

    triggers { githubPush() }
    stages {
        stage('Build and test') {
            agent any
            tools { maven 'maven-3' }
            stages {
                stage('Checkout') {
                    steps { checkout scm }
                }
                stage('Build') {
                    steps { sh 'mvn -B clean package -DskipTests' }
                }
                stage('Test') {
                    when { expression { !params.SKIP_TESTS } }
                    steps { sh 'mvn -B test' }
                }
                stage('Stash') {
                    steps {
                        stash name: 'app', includes: 'target/*.jar, smoke-test.sh'
                    }
                }
            }
            post {
                always { junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true }
                success { archiveArtifacts artifacts: 'target/*.jar', fingerprint: true }
                failure {
                    mail to: 'skhdev88@gmail.com',
                         subject: "FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                         body: "Build failed. Details: ${env.BUILD_URL}"
                }
            }
        }
        stage('Deploy to client') {
            when { expression { params.DEPLOY_TO_CLIENT } }
            agent { label 'client' }
            steps {
                unstash 'app'
                sh '''
                    pkill -f 'java -jar target' || true
                    JENKINS_NODE_COOKIE=dontKillMe nohup setsid java -jar target/*.jar --server.port=$APP_PORT > app.log 2>&1 &
                '''
            }
        }
        stage('Smoke test') {
            when { expression { params.DEPLOY_TO_CLIENT } }
            agent { label 'client' }
            steps {
                sh 'bash smoke-test.sh http://localhost:$APP_PORT'
            }
        }
    }
}