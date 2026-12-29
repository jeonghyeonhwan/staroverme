// develop 변경 감지 -> 빌드/테스트 -> Docker Hub 푸시 -> 서버 배포 / 작성일 : 2026-12-29
pipeline {
    agent any

    triggers {
        // 2분마다 새 커밋이 있는지 확인
        pollSCM('H/2 * * * *')
    }

    options {
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        // Jenkins 에 등록한 Docker Hub 계정 (DOCKERHUB_USR, DOCKERHUB_PSW 로 나뉨)
        DOCKERHUB = credentials('dockerhub')
        MAVEN_OPTS = '-Xmx512m'
    }

    stages {
        stage('Build & Test') {
            steps {
                // StarsovermeApplicationTests 는 실제 DB 가 필요해서 제외
                sh "sh mvnw -B clean package '-Dtest=!StarsovermeApplicationTests'"
            }
        }

        stage('Docker Push') {
            steps {
                sh '''
                    docker build --pull -t "$DOCKERHUB_USR/starsoverme:$BUILD_NUMBER" -t "$DOCKERHUB_USR/starsoverme:latest" .
                    echo "$DOCKERHUB_PSW" | docker login -u "$DOCKERHUB_USR" --password-stdin
                    docker push "$DOCKERHUB_USR/starsoverme:$BUILD_NUMBER"
                    docker push "$DOCKERHUB_USR/starsoverme:latest"
                '''
            }
        }

        stage('Deploy') {
            steps {
                // host 네트워크 : 앱이 localhost 로 MySQL, RabbitMQ 에 접속
                sh '''
                    docker pull "$DOCKERHUB_USR/starsoverme:$BUILD_NUMBER"
                    docker rm -f starsoverme || true
                    docker run -d --name starsoverme --restart always --network host \
                        -v /opt/starsoverme/.env:/app/.env:ro \
                        -v /opt/starsoverme/uploads:/app/uploads \
                        "$DOCKERHUB_USR/starsoverme:$BUILD_NUMBER"
                '''
            }
        }

        stage('Health Check') {
            steps {
                // 최대 2분 동안 메인 화면이 열리는지 확인
                sh '''
                    for i in $(seq 1 24); do
                        if curl -fsS -m 5 -o /dev/null http://localhost/; then
                            echo "배포 성공"
                            exit 0
                        fi
                        sleep 5
                    done
                    echo "배포 실패 : 앱이 응답하지 않음"
                    docker logs --tail 100 starsoverme
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
            sh 'docker image prune -f || true'
        }
    }
}
