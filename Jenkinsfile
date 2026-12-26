pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        timeout(time: 1, unit: 'HOURS')
    }

    triggers {
        // Regarde toutes les 2 minutes environ s'il y a un nouveau commit
        pollSCM('H/2 * * * *')
    }

    environment {
        TAG = "build-${BUILD_NUMBER}"
    }

    stages {
        stage('Tests') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml, target/failsafe-reports/TEST-*.xml'
                }
            }
        }

        stage('Image Docker') {
            steps {
                sh 'docker build --provenance=false -t minibank:$TAG .'
                sh 'kind load docker-image minibank:$TAG --name minibank'
            }
        }

        stage('Déploiement test') {
            steps {
                sh 'kind export kubeconfig --internal --name minibank'
                sh './scripts/create-env.sh test'
                sh './scripts/deploy.sh test $TAG'
            }
        }

        stage('Vérification test') {
            steps {
                sh 'curl --fail --silent --show-error --retry 10 --retry-delay 3 --retry-all-errors http://minibank-control-plane:30081/actuator/health'
            }
        }

        stage('Validation humaine') {
            steps {
                input message: "Déployer ${TAG} en production ?", ok: 'Déployer'
            }
        }

        stage('Déploiement prod') {
            steps {
                sh './scripts/create-env.sh prod'
                sh './scripts/deploy.sh prod $TAG'
                sh 'curl --fail --silent --show-error --retry 10 --retry-delay 3 --retry-all-errors http://minibank-control-plane:30082/actuator/health'
            }
        }
    }
}
