pipeline {
    agent any

    parameters {
        choice(name: 'RUN_STAGE', choices: ['ALL', 'Build', 'Test', 'Deploy', 'Scapy'], description: 'Select which stage to run')
    }

    environment {
        PROJECT_NAME = 'file_copier_pipeline'
        BUILD_DIR = 'build'
        ARTIFACT_NAME = 'selenium-project-1.0-SNAPSHOT.jar'
        DOCKER_IMAGE = 'bahadir61/file-copier-with-docker'
        DOCKERFILE_DIR = 'file_copier_withDocker'  // Ensure this is the correct relative path
    }

    stages {
        stage('Build') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Build' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    git branch: 'master', url: 'ssh://git@localhost:2222/bahadir/file_copier_pipeline.git'
                    sh 'mvn clean install'
                }
            }
        }

        stage('Test') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Test' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                sh 'mvn test'
            }
        }

        stage('Build Docker Image') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Build' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    // Debugging steps
                    sh 'pwd'  // Print current working directory
                    sh 'ls -l'  // List files in the current directory
                    sh 'ls -l file_copier_withDocker'  // List files inside the Dockerfile directory

                    // Build the Docker image
                    sh "docker build -t ${DOCKER_IMAGE}:latest -f /home/bahadir/IdeaProjects/file_copier_pipeline/file_copier_docker/file_copier_withDocker/Dockerfile /home/bahadir/IdeaProjects/file_copier_pipeline/file_copier_docker/file_copier_withDocker"

                    // Clean up dangling images safely
                    sh 'docker rmi $(docker images -f "dangling=true" -q) || true'
                }
            }
        }


        stage('Push Docker Image') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Deploy' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    withCredentials([string(credentialsId: 'docker_hub_cred', variable: 'DOCKER_HUB_PASSWORD')]) {
                        sh '''
                            set -ex

                            echo "🔑 Logging in to Docker Hub as bahadir61..."
                            echo "$DOCKER_HUB_PASSWORD" | docker login -u bahadir61 --password-stdin

                            echo "🔍 Verifying local Docker images:"
                            docker images | grep ${DOCKER_IMAGE} || echo "Image ${DOCKER_IMAGE} not found!"

                            echo "🚀 Pushing Docker image: ${DOCKER_IMAGE}:latest"
                            docker push ${DOCKER_IMAGE}:latest

                            echo "✅ Docker image pushed successfully!"
                        '''
                    }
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
                sh "cp target/selenium-project-1.0-SNAPSHOT.jar /var/lib/jenkins/deploy/"
            }
        }

        stage('Network Analysis with Scapy (Docker)') {
            when {
                anyOf {
                    expression { params.RUN_STAGE == 'Scapy' }
                    expression { params.RUN_STAGE == 'ALL' }
                }
            }
            steps {
                sh "docker run --rm ${DOCKER_IMAGE} python3 scapy_test.py"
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
                sh '''
                    if [ -f /var/lib/jenkins/deploy/selenium-project-1.0-SNAPSHOT.jar ]; then
                        echo "✅ File exists!"
                    else
                        echo "❌ File does NOT exist!"
                        exit 1
                    fi
                '''
            }
        }
    }
}
