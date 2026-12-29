# 앱 실행용 이미지 (jar 는 Jenkins 가 먼저 빌드) / 작성일 : 2026-12-29
FROM eclipse-temurin:25-jre

ENV TZ=Asia/Seoul
WORKDIR /app

# .env 와 uploads 는 이미지에 넣지 않고 실행할 때 서버 폴더를 연결
COPY target/starsoverme-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-Xmx1g", "-jar", "app.jar"]
