// Pipeline de Sunkan.
// Hay un job de Jenkins por entorno: sunkan-test (rama test) y sunkan-prod (rama prod).
// El entorno se toma de la rama; main y develop nunca se despliegan.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Preparar entorno') {
            steps {
                script {
                    env.SUNKAN_ENTORNO = (env.GIT_BRANCH ?: '').replaceFirst('^origin/', '')
                    if (!(env.SUNKAN_ENTORNO in ['test', 'prod'])) {
                        error("La rama '${env.SUNKAN_ENTORNO}' no se despliega. Solo test y prod.")
                    }
                    echo "Entorno de despliegue: ${env.SUNKAN_ENTORNO}"
                }
            }
        }

        stage('Pruebas backend') {
            steps {
                sh 'docker run --rm -v "$PWD/backend":/app -v maven-repo:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn -B verify'
            }
        }

        stage('Pruebas y build frontend') {
            steps {
                sh 'docker run --rm -v "$PWD/frontend":/app -w /app node:22-alpine sh -c "npm ci && npm test && npm run build"'
            }
        }

        stage('Desplegar') {
            steps {
                withCredentials([file(credentialsId: "sunkan-${env.SUNKAN_ENTORNO}-env", variable: 'ENV_FILE')]) {
                    sh '''
                        cp "$ENV_FILE" .env
                        docker compose -f docker-compose.deploy.yml -p "sunkan-$SUNKAN_ENTORNO" up -d --build --remove-orphans
                        docker compose -f docker-compose.deploy.yml -p "sunkan-$SUNKAN_ENTORNO" ps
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
