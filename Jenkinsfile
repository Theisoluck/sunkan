// Pipeline de Sunkan. Ramas:
// develop: pruebas unitarias. test: pruebas de integración y despliegue de pruebas. prod: despliegue oficial.
// main: solo integra el código, nunca se despliega.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Pruebas backend') {
            steps {
                sh 'docker run --rm -v "$PWD/backend":/app -w /app maven:3.9-eclipse-temurin-21 mvn -B verify'
            }
        }

        stage('Pruebas y build frontend') {
            steps {
                sh 'docker run --rm -v "$PWD/frontend":/app -w /app node:22-alpine sh -c "npm ci && npm test && npm run build"'
            }
        }

        stage('Desplegar test') {
            when { branch 'test' }
            steps {
                withCredentials([file(credentialsId: 'sunkan-test-env', variable: 'ENV_FILE')]) {
                    sh '''
                        cp "$ENV_FILE" .env
                        SUNKAN_ENTORNO=test docker compose -f docker-compose.deploy.yml -p sunkan-test up -d --build --remove-orphans
                        SUNKAN_ENTORNO=test docker compose -f docker-compose.deploy.yml -p sunkan-test ps
                    '''
                }
            }
        }

        stage('Desplegar prod') {
            when { branch 'prod' }
            steps {
                withCredentials([file(credentialsId: 'sunkan-prod-env', variable: 'ENV_FILE')]) {
                    sh '''
                        cp "$ENV_FILE" .env
                        SUNKAN_ENTORNO=prod docker compose -f docker-compose.deploy.yml -p sunkan-prod up -d --build --remove-orphans
                        SUNKAN_ENTORNO=prod docker compose -f docker-compose.deploy.yml -p sunkan-prod ps
                    '''
                }
            }
        }
    }

    post {
        always {
            sh 'rm -f .env'
        }
    }
}
