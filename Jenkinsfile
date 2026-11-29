
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'mouhamedkh/backend-app:latest'
        DOCKER_NETWORK = 'devops-network'
        MYSQL_CONTAINER = 'mysql'
        BACKEND_CONTAINER = 'backend-app'
        DATABASE_URL = 'jdbc:mysql://mysql:3306/devops_db'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                dir('backend') {
                    sh 'mvn compile'
                }
            }
        }

        stage('Maven Package') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t backend-app:latest .'
                    sh 'docker tag backend-app:latest "$DOCKER_IMAGE"'
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set +x
                        printf '%s' "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push "$DOCKER_IMAGE"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    set -e

                    echo "Checking Docker network..."
                    docker network inspect "$DOCKER_NETWORK" >/dev/null 2>&1 || \
                        docker network create "$DOCKER_NETWORK"

                    echo "Checking MySQL container..."

                    if ! docker container inspect "$MYSQL_CONTAINER" >/dev/null 2>&1; then
                        echo "ERROR: MySQL container does not exist."
                        echo "Create MySQL before running this pipeline."
                        exit 1
                    fi

                    if [ "$(docker inspect -f '{{.State.Running}}' "$MYSQL_CONTAINER")" != "true" ]; then
                        docker start "$MYSQL_CONTAINER"
                    fi

                    docker network connect "$DOCKER_NETWORK" "$MYSQL_CONTAINER" 2>/dev/null || true

                    echo "MySQL container:"
                    docker ps --filter "name=^/mysql$"
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    ),
                    usernamePassword(
                        credentialsId: 'mysql-backend-credentials',
                        usernameVariable: 'DB_USER',
                        passwordVariable: 'DB_PASS'
                    )
                ]) {
                    sh '''
                        set -e
                        set +x

                        echo "Logging in to Docker Hub..."
                        printf '%s' "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin

                        echo "Pulling latest backend image..."
                        docker pull "$DOCKER_IMAGE"
                        docker logout

                        echo "Removing previous backend container..."
                        docker rm -f "$BACKEND_CONTAINER" 2>/dev/null || true

                        echo "Deploying Spring Boot backend..."
                        export SPRING_DATASOURCE_PASSWORD="$DB_PASS"

                        docker run -d \
                            --name "$BACKEND_CONTAINER" \
                            --network "$DOCKER_NETWORK" \
                            --restart unless-stopped \
                            -p 8083:8080 \
                            -e SPRING_DATASOURCE_URL="$DATABASE_URL" \
                            -e SPRING_DATASOURCE_USERNAME="$DB_USER" \
                            -e SPRING_DATASOURCE_PASSWORD \
                            "$DOCKER_IMAGE"

                        echo "Backend container created."
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    set -e

                    echo "Waiting for Spring Boot to start..."

                    for i in $(seq 1 45); do

                        if docker logs "$BACKEND_CONTAINER" 2>&1 | grep -q 'Started BackendApplication'; then

                            if [ "$(docker inspect -f '{{.State.Running}}' "$BACKEND_CONTAINER")" = "true" ]; then
                                echo "SUCCESS: Spring Boot started!"
                                echo "Running Docker containers:"
                                docker ps

                                echo "Backend logs:"
                                docker logs --tail 40 "$BACKEND_CONTAINER"

                                exit 0
                            fi
                        fi

                        RESTARTS=$(docker inspect -f '{{.RestartCount}}' "$BACKEND_CONTAINER")

                        if [ "$RESTARTS" -gt 0 ]; then
                            echo "ERROR: Backend restarted $RESTARTS time(s)"
                            docker logs --tail 80 "$BACKEND_CONTAINER"
                            exit 1
                        fi

                        sleep 2
                    done

                    echo "ERROR: Spring Boot startup timed out."
                    docker logs --tail 80 "$BACKEND_CONTAINER"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD PIPELINE COMPLETED SUCCESSFULLY!'
        }

        failure {
            echo 'CI/CD PIPELINE FAILED. Check Console Output.'
        }

        always {
            echo 'Jenkins pipeline execution finished.'
        }
    }
}
