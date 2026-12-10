// Pipeline de Sunkan.
// Hay un job de Jenkins por entorno: sunkan-test (rama test) y sunkan-prod (rama prod).
// El entorno se toma de la rama; main y develop nunca se despliegan.
pipeline {
    agent any

    // Marca de tiempo en el log, un build a la vez y solo los últimos 20 builds guardados.
    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        // Toma el nombre de la rama (test o prod) y detiene el pipeline si es otra.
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

        // Corre las pruebas de Spring Boot dentro de un contenedor de Maven. Si fallan, no se despliega.
        stage('Pruebas backend') {
            steps {
                sh 'docker run --rm -v "$PWD/backend":/app -v maven-repo:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn -B verify'
            }
        }

        // Instala dependencias, corre Vitest y compila el frontend dentro de un contenedor de Node.
        stage('Pruebas y build frontend') {
            steps {
                sh 'docker run --rm -v "$PWD/frontend":/app -w /app node:22-alpine sh -c "npm ci && npm test && npm run build"'
            }
        }

        // Copia el .env guardado como credencial en Jenkins y levanta los contenedores del entorno.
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

    // Al final, pase lo que pase, borra el .env para no dejar secretos en el workspace.
    post {
        always {
            sh 'rm -f .env'
        }
    }
}
