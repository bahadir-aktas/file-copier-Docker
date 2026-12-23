pipeline {
    agent any

    parameters {
        choice(name: 'RUN_STAGE',
               choices: ['ALL', 'BuildAndPush', 'Deploy', 'Scapy'], // Removed 'BuildImagePush'
               description: 'Select stage to run')
    }

    environment {
        ARTIFACT_NAME = 'selenium-project-1.0-SNAPSHOT.jar'
        DOCKER_IMAGE = 'file-copier-with-docker'
        DOCKERFILE_DIR = 'file_copier_withDocker'
    }

    stages {
        stage('Build and Test (Maven in Docker)') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'BuildAndPush' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                echo "🐳 Running Maven build inside Maven container..."
                sh '''
                     docker run --rm \
                       -v $PWD:/usr/src/app \
                       -v maven_cache:/root/.m2 \
                       -w /usr/src/app \
                       maven:3.9-eclipse-temurin-17 \
                       mvn clean install
                 '''
            }
        }

        stage('Build Docker Image') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'BuildAndPush' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                echo "🐳 Building the runtime Docker image..."
                sh "docker build -t ${DOCKER_IMAGE}:latest -f Dockerfile ."

            }
        }

        stage('Push Docker Image') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'BuildAndPush' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                echo "🚀 Logging into Docker Hub and pushing image..."
                withCredentials([usernamePassword(credentialsId: 'docker_hub_cred', usernameVariable: 'DOCKER_HUB_USER', passwordVariable: 'DOCKER_HUB_PASSWORD')]) {
                    sh '''
                        echo "$DOCKER_HUB_PASSWORD" | docker login -u "$DOCKER_HUB_USER" --password-stdin
                        docker tag ${DOCKER_IMAGE}:latest "$DOCKER_HUB_USER/${DOCKER_IMAGE}:latest"
                        docker push "$DOCKER_HUB_USER/${DOCKER_IMAGE}:latest"
                    '''
                }
            }
        }

        stage('Deploy') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Deploy' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                echo "📂 Deploying jar to server directory..."
                sh "cp target/${ARTIFACT_NAME} /var/lib/jenkins/deploy/"
            }
        }

        stage('Verify Copy') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Deploy' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                echo "✅ Verifying deployed jar exists..."
                sh """
                    if [ -f /var/lib/jenkins/deploy/${ARTIFACT_NAME} ]; then
                        echo "✅ File found!"
                    else
                        echo "❌ File missing!"
                        exit 1
                    fi
                """
            }
        }

     stage('Run Scapy') {
         when {
             anyOf {
                 expression { params.RUN_STAGE == 'Scapy' }
                 expression { params.RUN_STAGE == 'ALL' }
             }
         }
         steps {
             echo "🐍 Running Scapy script inside Docker container (mounted)..."
             sh '''
                 docker run --rm \
                   --entrypoint python3 \
                   -v $PWD/scapy_test.py:/app/scapy_test.py \
                   -w /app \
                   ${DOCKER_IMAGE} scapy_test.py
             '''
         }
     }



        stage('Cleanup Docker Images') {
            steps {
                echo "🧹 Cleaning up dangling Docker images..."
                sh 'docker rmi $(docker images -f "dangling=true" -q) || true'
            }
        }
    }
}
