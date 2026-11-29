
pipeline {
    agent any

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
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x
                        echo "$DOCKER_TOKEN" | docker login \
                          -u "$DOCKER_USER" --password-stdin

                        docker tag backend-app:latest \
                          "$DOCKER_USER/backend-app:latest"

                        docker push "$DOCKER_USER/backend-app:latest"
                    '''
                }
            }
        }

stage('Deploy MySQL') {
    steps {
        sh '''
            docker network inspect devops-network >/dev/null 2>&1 || docker network create devops-network

            docker container inspect mysql >/dev/null 2>&1 || {
                echo "ERROR: MySQL container does not exist"
                exit 1
            }

            if [ "$(docker inspect -f '{{.State.Running}}' mysql)" != "true" ]; then
                docker start mysql
            fi

            docker network connect devops-network mysql 2>/dev/null || true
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
                set +x
                printf '%s' "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin

                docker pull mouhamedkh/backend-app:latest
                docker logout

                docker rm -f backend-app 2>/dev/null || true

                export SPRING_DATASOURCE_PASSWORD="$DB_PASS"

                docker run -d \
                  --name backend-app \
                  --network devops-network \
                  --restart unless-stopped \
                  -p 8083:8080 \
                  -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/devops_db" \
                  -e SPRING_DATASOURCE_USERNAME="$DB_USER" \
                  -e SPRING_DATASOURCE_PASSWORD \
                  mouhamedkh/backend-app:latest
            '''
        }
    }
}

stage('Verify Deployment') {
    steps {
        sh '''
            set -e

            for i in $(seq 1 45); do
                if docker logs backend-app 2>&1 | grep -q 'Started BackendApplication'; then
                    echo "Spring Boot started successfully"
                    docker ps
                    docker logs --tail 30 backend-app
                    exit 0
                fi

                if [ "$(docker inspect -f '{{.State.RestartCount}}' backend-app)" != "0" ]; then
                    echo "Backend failed and restarted"
                    docker logs --tail 80 backend-app
                    exit 1
                fi

                sleep 2
            done

            echo "Backend startup verification timed out"
            docker logs --tail 80 backend-app
            exit 1
        '''
    }
}

        
    }
}
