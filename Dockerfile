# syntax=docker/dockerfile:1.7
#########################################################
# 목적 : egovframe-modulith-common-components (Spring Boot 실행 JAR) 도커 이미지 생성 (멀티 스테이지 빌드)
#   1단계(build)   : Maven 으로 JAR 빌드 후 실행 구조(app.jar + lib/)로 추출 (사전에 mvn package 불필요)
#   2단계(runtime) : JRE 17 에서 구동, root 가 아닌 계정(UID/GID 1000)으로 실행
#   포트 : 9000 (server.port)
#   DB : 내장 HSQLDB (기동 시마다 DATABASE/hsql 스크립트로 초기화)
#   검색 : 기본 비활성. docker-compose.opensearch.yml 또는 OPENSEARCH_* / APP_SEARCHCONFIGPATH 환경변수로 활성화
# 실행방법 : 프로젝트 루트디렉토리에서(Dockerfile 경로) 아래 명령어 실행
# (명령어) docker build -t egovframe-modulith-common-components:5.1.0 .
# 접속 URL : http://localhost:9000/
#########################################################

# ---------- Build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp dependency:go-offline

COPY src ./src
# 내장 HSQL DB 초기화 스크립트 (pom.xml 에서 classpath:/db/hsql 로 패키징)
COPY DATABASE/hsql ./DATABASE/hsql
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -DskipTests package && \
    java -Djarmode=tools -jar target/egovframe-modulith-common-components.jar \
        extract --destination /workspace/app

# ---------- Runtime ----------
FROM eclipse-temurin:17-jre AS runtime

LABEL org.opencontainers.image.title="egovframe-modulith-common-components" \
      org.opencontainers.image.version="5.1.0" \
      org.opencontainers.image.url="https://www.egovframe.go.kr" \
      org.opencontainers.image.licenses="Apache-2.0"

# HOME 고정 : 검색 설정(searchConfig.json)의 ${HOME} 경로와 첨부파일 경로 기준 (k8s runAsUser 와 무관하게 동일)
ENV HOME=/app
WORKDIR /app

# 첨부파일 경로 생성 및 실행 계정(UID/GID 1000) 권한 부여 (k8s runAsUser 와 동일)
RUN mkdir -p /upload/board /upload/ckeditor /app/EgovSearch-Config && \
    chown -R 1000:1000 /upload /app

COPY --from=build --chown=1000:1000 /workspace/app /app
USER 1000:1000

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError" \
    # 게시판·CKEditor 첨부파일 경로 (file.board.upload-dir, file.ck.upload-dir)
    FILE_BOARD_UPLOADDIR=/upload/board \
    FILE_CK_UPLOADDIR=/upload/ckeditor \
    # 검색 기본 비활성 : 설정 파일 미지정 시 임베딩 모델을 적재하지 않고, 색인 이벤트를 발행하지 않음
    APP_SEARCHCONFIGPATH="" \
    OPENSEARCH_SYNCLOG_ENABLED=false \
    OPENSEARCH_KEYSTORE_PATH="" \
    # 컨테이너 기본 로그 (application.yml 기본값 debug / true)
    EGOV_LOG_LEVEL=info \
    JPA_SHOW_SQL=false

# 첨부파일 저장 경로
VOLUME ["/upload"]

# 웹서버 포트
EXPOSE 9000

# 헬스체크 (actuator readiness)
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
  CMD curl -fsS -o /dev/null http://127.0.0.1:9000/actuator/health/readiness || exit 1

# 컨테이너 시작 시 애플리케이션 구동 (exec 로 PID 1 이 되어 SIGTERM 정상 종료)
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/egovframe-modulith-common-components.jar"]
