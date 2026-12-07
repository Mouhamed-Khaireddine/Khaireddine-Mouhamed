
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
                echo 'Checking out GitHub repository...'
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                echo 'Compiling Spring Boot application...'

                dir('backend') {
                    sh 'mvn compile'
                }
            }
        }

        stage('Tests') {
            steps {
                echo 'Running Maven tests with MySQL...'

                dir('backend') {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'mysql-backend-credentials',
                            usernameVariable: 'DB_USER',
                            passwordVariable: 'DB_PASS'
                        )
                    ]) {
                        sh '''
                            set +x
                            set -e

                            docker run --rm \
                              --user "$(id -u):$(id -g)" \
                              --network devops-network \
                              -v "$PWD":/workspace \
                              -w /workspace \
                              -e HOME=/tmp \
                              -e MAVEN_CONFIG=/tmp/.m2 \
                              -e SPRING_DATASOURCE_URL="$DATABASE_URL" \
                              -e SPRING_DATASOURCE_USERNAME="$DB_USER" \
                              -e SPRING_DATASOURCE_PASSWORD="$DB_PASS" \
                              maven:3.9-eclipse-temurin-21 \
                              mvn test
                        '''
                    }
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Analyzing code with SonarQube...'

                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                              -Dsonar.projectKey=Backend-App-DevOps \
                              -Dsonar.projectName=Backend-App-DevOps
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                echo 'Checking SonarQube Quality Gate...'

                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Maven Package') {
            steps {
                echo 'Packaging the Spring Boot JAR...'

                dir('backend') {
                    sh 'mvn package -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'

                dir('backend') {
                    sh '''
                        docker build -t backend-app:latest .
                        docker tag backend-app:latest "$DOCKER_IMAGE"
                    '''
                }
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Publishing Docker image...'

                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set +x
                        set -e

                        printf '%s' "$DOCKER_PASS" | \
                            docker login -u "$DOCKER_USER" --password-stdin

                        docker push "$DOCKER_IMAGE"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                echo 'Checking MySQL deployment...'

                sh '''
                    set -e

                    docker network inspect "$DOCKER_NETWORK" \
                      >/dev/null 2>&1 || \
                      docker network create "$DOCKER_NETWORK"

                    if ! docker container inspect "$MYSQL_CONTAINER" \
                        >/dev/null 2>&1; then
                        echo "ERROR: MySQL container does not exist."
                        exit 1
                    fi

                    if [ "$(docker inspect -f '{{.State.Running}}' "$MYSQL_CONTAINER")" != "true" ]; then
                        docker start "$MYSQL_CONTAINER"
                    fi

                    docker network connect \
                      "$DOCKER_NETWORK" "$MYSQL_CONTAINER" \
                      2>/dev/null || true

                    docker ps --filter "name=^/mysql$"
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                echo 'Deploying Spring Boot backend...'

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

                        printf '%s' "$DOCKER_PASS" | \
                          docker login -u "$DOCKER_USER" --password-stdin

                        docker pull "$DOCKER_IMAGE"
                        docker logout

                        docker rm -f "$BACKEND_CONTAINER" \
                          2>/dev/null || true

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
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                echo 'Verifying Spring Boot deployment...'

                sh '''
                    set -e

                    for i in $(seq 1 45); do

                        if docker logs "$BACKEND_CONTAINER" 2>&1 | \
                            grep -q 'Started BackendApplication'; then

                            if [ "$(docker inspect -f '{{.State.Running}}' "$BACKEND_CONTAINER")" = "true" ]; then

                                echo "SUCCESS: Spring Boot started!"
                                docker ps
                                docker logs --tail 40 "$BACKEND_CONTAINER"
                                exit 0
                            fi
                        fi

                        RESTARTS=$(docker inspect -f '{{.RestartCount}}' "$BACKEND_CONTAINER")

                        if [ "$RESTARTS" -gt 0 ]; then
                            echo "ERROR: Backend container restarted"
                            docker logs --tail 80 "$BACKEND_CONTAINER"
                            exit 1
                        fi

                        sleep 2
                    done

                    echo "ERROR: Backend startup timed out"
                    docker logs --tail 80 "$BACKEND_CONTAINER"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: CI + SONARQUBE + CD PIPELINE COMPLETED!'
        }

        failure {
            echo 'FAILED: Check Jenkins Console Output.'
        }

        always {
            echo 'Pipeline execution finished.'
        }
    }
}
