# 표준프레임워크 Modulith 공통컴포넌트

[![eGovFrame](https://img.shields.io/badge/eGovFrame-5.1.0-134F8C?labelColor=white&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxNzMuMjgyIDE3My4yODIiPjxwYXRoIGZpbGw9IiNmZmYiIGQ9Ik0xNzMuMjgyIDg2LjY1YzAgNDcuODQ0LTM4Ljc5NCA4Ni42MzItODYuNjQ2IDg2LjYzMkMzOC43OTkgMTczLjI4MiAwIDEzNC40OTQgMCA4Ni42NSAwIDM4Ljc4OCAzOC43OTkgMCA4Ni42MzYgMGM0Ny44NTIgMCA4Ni42NDYgMzguNzg4IDg2LjY0NiA4Ni42NSIvPjxwYXRoIGZpbGw9IiMwMDM3NjQiIGQ9Ik0xMjcuMzg5IDgwLjU5OGMtMTMuNzkxLTkuMzY1LTMxLjQzOS01LjU0Mi00MC43MTcgOC41MzMtNy43MiAxMS43NjctMTkuNDA1IDEzLjIzNS0yMy45MDYgMTMuMjM1LTE0Ljc1MSAwLTI0LjgyNC0xMC4zNjctMjcuODE4LTIxLjA5NWgtLjAxYy0uMDM5LS4xMDgtLjA1OS0uMi0uMDktLjMwNy0uMDI1LS4xMi0uMDU2LS4yMzMtLjA4OS0uMzY2LTEuMTc3LTQuNDY3LTEuNDY3LTYuNjA5LTEuNDY3LTExLjM2OCAwLTI1LjY1IDI2LjMyMS01NC4yMTMgNjQuMjE1LTU0LjIxMyAzOC44MjkgMCA2MS4wNSAyOS41NDUgNjYuNzggNDUuOTc5LS4xMDctLjI5NS0uMjA5LS41ODEtLjI5MS0uODc3LTExLjAxNS0zMi4xMjUtNDEuNDc0LTU1LjIxNi03Ny4zNTctNTUuMjE2LTQ1LjEzIDAtODEuNzI5IDM2LjU5LTgxLjcyOSA4MS43MzkgMCA0MC4zNTEgMjkuMTA4IDc0Ljg5MSA2OS40NzkgNzQuODkxIDMyLjE5NyAwIDUzLjg0Mi0xOC4wNTIgNjMuNzU3LTQyLjkzIDUuNDUtMTMuNjE0IDEuNTk1LTI5LjYwNS0xMC43NTctMzguMDA1Ii8%2BPHBhdGggZmlsbD0iI2U0MDMyZSIgZD0iTTE2NC43ODggNjIuNTg5Yy00Ljc3Ny0xNi4wMjYtMjcuMTUzLTQ3LjU3MS02Ny4yODItNDcuNTcxLTM3Ljg5NCAwLTY0LjIxNCAyOC41NjMtNjQuMjE0IDU0LjIxMiAwIDQuNzU5LjI5IDYuOTAxIDEuNDY2IDExLjM2OC0uNDg5LTEuOTUxLS43NC0zLjkwOC0uNzQtNS44MjMgMC0yNi43MjEgMjYuNzQxLTQ1LjIyNyA1NC4yNDgtNDUuMjI3IDM3LjIxOCAwIDY3LjM4OCAzMC4xNzQgNjcuMzg4IDY3LjM5IDAgMjkuMTczLTE2Ljc4NSA1NC40MzctNDEuMTc5IDY2LjU2NXYuMDIzYzMxLjQ1NS0xMS4zOTEgNTMuOTA4LTQxLjUxMiA1My45MDgtNzYuODg0IDAtOC4zNzgtMS4xMjctMTUuNzU5LTMuNTk1LTI0LjA1MyIvPjwvc3ZnPg%3D%3D)](https://www.egovframe.go.kr)
[![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-F2F4F9?logo=spring-boot)](https://spring.io/projects/spring-boot)
[![Spring Modulith](https://img.shields.io/badge/Spring%20Modulith-1.4.11-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-modulith)
[![KRDS](https://img.shields.io/badge/KRDS-HTML%20Component%20Kit-256EF4)](https://github.com/KRDS-uiux/krds-uiux)
[![OpenSearch](https://img.shields.io/badge/OpenSearch-2.19.1-005EB8?logo=opensearch&logoColor=white)](https://opensearch.org/)
[![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apache-maven&logoColor=white)](https://maven.apache.org/)
![workflow](https://github.com/eGovFramework/egovframe-modulith-common-components/actions/workflows/maven.yml/badge.svg)

- [1. 서비스 설명](#1-서비스-설명)
- [2. 아키텍처](#2-아키텍처)
- [3. 인증·인가 / 권한 / 소유권](#3-인증인가--권한--소유권)

## 1. 서비스 설명

전자정부 표준프레임워크 공통컴포넌트(게시판, 설문, 권한, 공통코드, 로그인 등)를 **하나의 Spring Boot 애플리케이션** 안에서 **모듈 단위**로 구성한 서비스이다.
MSA 공통컴포넌트처럼 기능별 경계를 유지하면서도 배포·운영은 단일 애플리케이션으로 한다.

| 항목       | 내용                                                                     |
|:-----------|:-------------------------------------------------------------------------|
| 기반       | 전자정부 표준프레임워크 5.1.0 (`egovframe-boot-starter-parent:5.1.0`, `egovframe-boot-starter-*`), Spring Boot 3.5.x, Java 17 |
| 모듈 구성  | Spring Modulith 1.4.11                                                   |
| 화면       | Thymeleaf (서버 렌더링) + JSON API                                        |
| 데이터     | Spring Data JPA, QueryDSL / 기본 내장 HSQLDB (`DATABASE/{db}` 에 DB별 DDL·DML) |
| 보안       | Spring Security (`egovframe-boot-starter-security`), BCrypt                |
| 검색(선택) | OpenSearch (텍스트·벡터 검색), ONNX 임베딩 모델                            |

### 모듈 구성

| 모듈 ID         | 패키지                 | 기능                                 | 하위 모듈                                                    |
|:----------------|:-----------------------|:-------------------------------------|:-------------------------------------------------------------|
| `common`        | `cmm`                  | 공통 인프라 (설정, 필터, 보안, 예외) | - (OPEN 모듈)                                                |
| `main`          | `web`                  | 메인 화면                            |                                                              |
| `login`         | `uat.uia`              | 로그인, 사용자 조회                  |                                                              |
| `loginpolicy`   | `uat.uap`              | 로그인 정책                          |                                                              |
| `author`        | `sec`                  | 권한·롤·그룹 관리                    | `ram` 권한, `rmt` 롤, `gmt` 그룹, `rgm` 사용자권한            |
| `cmmncode`      | `sym`                  | 공통코드                             | `ccc` 분류코드, `cca` 코드, `cde` 상세코드                     |
| `board`         | `cop`                  | 게시판                               | `bbs` 게시판, `brd` 게시글, `bls` 블로그, `cmy` 커뮤니티       |
| `questionnaire` | `uss`                  | 설문                                 | `qtm` 템플릿, `qmc` 설문지, `qqm` 문항, `qim` 항목, `qrm` 응답자, `qri` 응답결과 |
| `search`        | `ext`                  | OpenSearch 색인·검색                 |                                                              |

패키지는 모두 `egovframework.com` 하위이다.

### 빌드 및 실행

```bash
mvn clean package
```

```bash
java -jar target/*.jar
```

- 기본 포트는 `9000` 이다. 내장 HSQLDB 는 기동할 때마다 `DATABASE/hsql` 스크립트로 초기화된다.
- 외부 DB 를 쓰려면 `DB_DRIVER`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` 를 지정한다 (예: `DB_DRIVER=com.mysql.cj.jdbc.Driver`, `DB_URL=jdbc:mysql://localhost:3306/com?connectionCollation=utf8mb4_unicode_ci`). 이 경우 스크립트를 자동 실행하지 않으므로 `DATABASE/{db}` 의 DDL·DML 을 미리 적재한다. `DB_URL` 을 지정하지 않으면 내장 HSQLDB 를 쓴다.
- 외부 DB 연결 한도는 인스턴스마다 업무 풀(`datasource.hikari.maximum-pool-size`) 외에 ID 블록 예약용 연결 1개를 추가로 고려한다. 업무가 롤백돼도 예약한 번호는 되돌리지 않으므로 ID에 공백이 생길 수 있다.
- SQL 로그(`JPA_SHOW_SQL`)와 Swagger UI(`SPRINGDOC_ENABLED`)는 기본 비활성이며, 필요하면 `true` 로 지정한다.
- 검색 모듈을 사용하려면 `opensearch.*` 설정과 `app.search-config-path`(임베딩 설정 JSON 파일 경로)를 환경에 맞게 지정한다. `application.yml` 의 `opensearch.synclog.enabled` 기본값은 `true` 이고, 컨테이너 이미지는 `OPENSEARCH_SYNCLOG_ENABLED=false`, `APP_SEARCHCONFIGPATH=""` 로 검색을 비활성화한다 ([k8s/README.md](k8s/README.md) 참고).
- `application.yml` 의 `app.search-config-path`, `opensearch.keystore.path` 기본값은 로컬 개발 경로이므로 실행 환경에 맞게 변경하거나 환경변수(`APP_SEARCHCONFIGPATH`, `OPENSEARCH_TRUSTSTORE_PATH` 또는 기존 `OPENSEARCH_KEYSTORE_PATH`)로 덮어쓴다. OpenSearch 주소는 `OPENSEARCH_HOST`, `OPENSEARCH_PORT` 로 지정한다.
- 운영 배포 시 `EGOV_CRYPTO_ALGORITHM_KEY`, `EGOV_CRYPTO_ALGORITHM_KEY_HASH` 를 반드시 교체한다.

### 컨테이너 / 쿠버네티스 실행

```bash
docker compose up -d --build                                                      # 내장 HSQLDB, 검색 비활성
docker compose -f docker-compose.yml -f docker-compose.opensearch.yml up -d --build # 검색(OpenSearch) 연동
kubectl apply -f k8s/                                                             # 쿠버네티스 (NodePort 30090)
```

이미지 환경변수, 검색 설정 마운트, 쿠버네티스 배포 절차는 [k8s/README.md](k8s/README.md) 를 참고한다.

### 테스트

```bash
mvn test
```

| 테스트                                                                  | 검증 내용                                    |
|:------------------------------------------------------------------------|:---------------------------------------------|
| `ApplicationModulesTests`                                               | 모듈 경계 위반 여부, 모듈 문서 생성          |
| `EgovModulithAsyncConfigTests`                                          | `@ApplicationModuleListener` 비동기 실행     |
| `EgovSecurityFilterChainTests`                                          | 보안 헤더, 로그인, CSRF, URL 롤 인가         |
| `OwnershipCheckTests`, `QustnrStartedLockTests`                         | 소유권 확인, 시작된 설문의 수정·삭제 잠금    |
| `QuestionnaireCascadeDeleteTests`, `QuestionnaireResponseSubmitTests`   | 동기 이벤트를 통한 설문 하위 데이터 삭제·응답 등록 |

## 2. 아키텍처

### 2.1 Spring Modulith 특징

Spring Modulith 는 하나의 애플리케이션 안에서 패키지를 **애플리케이션 모듈**로 보고, 모듈 간 의존을 규칙으로 제한한다.

```
egovframework.com
 ├─ cmm   (common, OPEN)  … 모든 모듈이 내부까지 사용 가능
 ├─ cop   (board)
 │   ├─ api    @NamedInterface("api")    … 다른 모듈에 공개하는 조회 API
 │   ├─ event  @NamedInterface("event")  … 다른 모듈에 공개하는 이벤트
 │   ├─ bbs, brd, bls, cmy               … 하위 모듈 (내부 구현)
 │   └─ ...
 ├─ ext   (search)
 └─ ...
```

| 특징             | 이 서비스의 적용                                                                                              |
|:-----------------|:--------------------------------------------------------------------------------------------------------------|
| 모듈 선언        | 각 최상위 패키지의 `package-info.java` 에 `@ApplicationModule(id = ...)` 로 선언. 하위 패키지도 하위 모듈로 선언 |
| 공개 범위        | 다른 모듈은 `@NamedInterface` 로 공개된 `api`·`event` 패키지만 참조할 수 있다. 엔티티·리포지토리·서비스 구현은 비공개 |
| 공통 모듈        | `common`(`cmm`)은 `Type.OPEN` 으로 선언하여 모든 모듈이 사용                                                     |
| 경계 검증        | `ApplicationModulesTests` 의 `modules.verify()` 가 비공개 패키지 참조, 순환 의존을 빌드 단계에서 검출            |
| 문서화           | 같은 테스트의 `Documenter` 가 모듈 구성도(PlantUML)와 모듈 캔버스를 `target/spring-modulith-docs` 에 생성        |
| 이벤트           | 모듈 간 쓰기 작업은 직접 호출 대신 애플리케이션 이벤트로 전달 (2.3)                                             |

### 2.2 모듈 간 통신

| 방식       | 용도                                              | 예                                                                                         |
|:-----------|:--------------------------------------------------|:-------------------------------------------------------------------------------------------|
| 조회 API   | 다른 모듈의 데이터를 읽기 (동기 메서드 호출)       | `UserLookupApi`(사용자), `BoardArticleQueryApi`(게시글), `QestnrInfoQueryApi`(설문지), `CmmnCodeQueryApi` |
| 이벤트     | 다른 모듈의 데이터를 변경하거나 후속 처리를 요청   | `BoardEvent`, `RoleMetadataChangedEvent`, `QestnrInfoDeletingEvent`                        |

- 조회 API 는 `XxxQueryApi` 인터페이스와 `XxxSummary` 같은 record DTO 로만 노출한다. 엔티티는 모듈 밖으로 나가지 않는다.
- 다른 모듈의 테이블은 직접 조회·수정하지 않는다. 예를 들어 게시글 작성자명 검색은 `login` 모듈의 `UserLookupApi` 로 사용자 고유ID 를 받아 조건으로 사용한다.

### 2.3 이벤트 처리 방식

이벤트 구독은 처리 성격에 따라 두 가지 방식을 쓴다.

| 구분      | 비동기 (커밋 후)                                       | 동기 (같은 트랜잭션)                                         |
|:----------|:-------------------------------------------------------|:-------------------------------------------------------------|
| 선언      | `@ApplicationModuleListener`                           | `@EventListener` + `@Transactional(propagation = MANDATORY)` |
| 실행 시점 | 발행 트랜잭션 **커밋 후**, 별도 스레드·별도 트랜잭션    | 발행 시점에 **발행 트랜잭션 안에서** 즉시                     |
| 실패 영향 | 발행 측은 이미 커밋됨. 실패는 보정 로직으로 복구 (2.4) | 예외가 발행 측으로 전파되어 **전체 롤백**                     |
| 사용 기준 | 외부 시스템 연동, 지연되어도 되는 후속 처리             | 함께 저장·삭제되어야 하는 데이터 (FK, 정합성)                 |

`@ApplicationModuleListener` 는 아래 애너테이션의 조합이므로 비동기 리스너 소스에서는 `@EventListener` 가 검색되지 않는다.

```
@ApplicationModuleListener
 ├─ @Async                                       … 비동기 실행 (EgovModulithAsyncConfig 의 @EnableAsync 필요)
 ├─ @Transactional(propagation = REQUIRES_NEW)   … 별도 트랜잭션
 └─ @TransactionalEventListener                  … 발행 트랜잭션 커밋 후(AFTER_COMMIT) 실행
      └─ @EventListener
```

동기 리스너의 `MANDATORY` 는 트랜잭션 없이 이벤트가 발행되면 예외를 내어, 하위 데이터만 따로 커밋되는 일을 막는다.

#### 이벤트 목록

| 이벤트                        | 발행 (모듈)                                      | 구독 (모듈)                                                                 | 방식   | 용도                                       |
|:------------------------------|:-------------------------------------------------|:----------------------------------------------------------------------------|:-------|:-------------------------------------------|
| `cop.event.BoardEvent`        | `EgovBoardServiceImpl` (board)                   | `BoardSyncLogRecorder` (search)                                             | 동기   | 검색엔진 연계 대기(P) 로그를 게시글과 함께 기록 |
|                               |                                                  | `BoardEventListener` (search)                                               | 비동기 | OpenSearch 색인 갱신, 로그를 C/F 로 갱신   |
| `sec.event.RoleMetadataChangedEvent` | `EgovRoleInfoAPIController` (author)      | `RoleMetadataChangedEventListener` (login)                                  | 비동기 | 롤-권한 변경 시 URL 인가 메타데이터 재적재 |
| `QustnrTmplatDeletingEvent`   | `EgovQustnrTmplatServiceImpl` (qtm)              | `QustnrTmplatDeletingEventListener` (qmc)                                   | 동기   | 템플릿의 설문지 삭제                        |
| `QestnrInfoDeletingEvent`     | `EgovQestnrInfoServiceImpl`, 위 리스너 (qmc)     | `QestnrInfoDeletingEventListener` (qqm, qrm)                                | 동기   | 설문지의 문항·응답자 삭제                   |
| `QustnrQesitmDeletingEvent`   | `EgovQustnrQesitmServiceImpl`, 위 리스너 (qqm)   | `QustnrQesitmDeletingEventListener` (qim, qri)                              | 동기   | 문항의 항목·응답결과 삭제                   |
| `QustnrRspnsSubmittedEvent`   | `EgovQustnrRspnsResultServiceImpl` (qri)         | `QustnrRspnsSubmittedEventListener` (qrm)                                   | 동기   | 응답 제출 시 응답자 등록                    |

설문 이벤트는 `uss.olp.{qtm,qmc,qqm,qri}.event` 패키지에 있다. 모든 이벤트 패키지는 `@NamedInterface("event")` 로 공개된다.

#### 예 1) 게시글 등록 → 검색 색인 (동기 + 비동기)

```
EgovBoardServiceImpl (board) ── 트랜잭션 ──────────────────────────────┐
  게시글 저장                                                          │
  publishEvent(BoardEvent)                                             │
    └─ BoardSyncLogRecorder (search, 동기) : COMTNBBSSYNCLOG 에 P 기록 │
커밋 ──────────────────────────────────────────────────────────────────┘
  └─ BoardEventListener (search, 비동기) : OpenSearch 색인 → C(완료) / F(실패)
       └─ 실패·유실분은 EgovBbsSyncRetryScheduler 가 재처리
```

게시글과 대기 로그가 같은 트랜잭션에 저장되므로, 게시글은 저장되었는데 재처리 대상 로그가 없는 경우가 생기지 않는다.

#### 예 2) 설문 템플릿 삭제 (동기 연쇄)

FK(NO ACTION) 때문에 하위 데이터부터 삭제해야 한다. 각 하위 데이터는 소유 모듈이 직접 삭제한다.

```
qtm 템플릿 삭제
 └─ QustnrTmplatDeletingEvent → qmc : 설문지마다
      └─ QestnrInfoDeletingEvent → qrm : 응답자 삭제
                                 → qqm : 문항마다
           └─ QustnrQesitmDeletingEvent → qim : 항목 삭제
                                        → qri : 응답결과 삭제
```

중간에 하나라도 실패하면 템플릿 삭제 전체가 롤백된다.

### 2.4 비동기 이벤트 유실 대응

Event Publication Registry (`spring-modulith-starter-jdbc/jpa`)를 사용하지 않으므로, 비동기 이벤트는 메모리 (비동기 작업 큐)에만 존재한다.
아래 상황에서 이벤트가 유실될 수 있어 보정 로직을 두었다. 동기 이벤트는 트랜잭션과 함께 처리되므로 해당하지 않는다.

- 리스너 처리 중 예외 발생
- 처리 대기 중 애플리케이션 재시작·비정상 종료 (`kill -9`, OOM)
- 비동기 작업 큐 초과 (`spring.task.execution.pool.queue-capacity`)

#### 인가 메타데이터 재적재 (중요)

롤-권한 매핑 변경 이벤트가 유실되면 **회수한 권한으로 계속 접근이 허용되는** 보안 문제가 발생한다.

| 조치        | 내용                                                                             |
|:------------|:---------------------------------------------------------------------------------|
| 즉시 재시도 | 재적재 실패 시 1초, 2초 간격으로 최대 3회 시도                                   |
| 주기 재적재 | 이벤트와 무관하게 `egov.security.metadata.reload.interval`(기본 10분)마다 재적재 |

- 이벤트가 유실되어도 **최대 재적재 주기 이내에** 변경된 권한이 반영된다. 권한 회수가 즉시 반영되어야 하는 환경이면 주기를 줄인다.
- 다중 인스턴스 환경에서는 이벤트가 발행한 인스턴스에서만 처리되므로, 다른 인스턴스는 주기 재적재로 반영된다.
- 3회 실패 시 `Security metadata reload failed after 3 attempts` ERROR 로그가 남으므로 모니터링 대상에 포함한다.

#### 검색 색인 동기화

`BoardEventListener` 는 색인 결과에 따라 동기화 로그를 C (완료) 또는 F (실패)로 갱신한다. OpenSearch 통신 오류, 임베딩 오류 등 모든 `RuntimeException` 을 F 로 기록한다.
`EgovBbsSyncRetryScheduler` 는 주기적으로 아래 로그를 재처리한다.

- `pending-grace`(기본 10분)가 지나도 P 인 로그 (이벤트 유실분)
- F 로그
- 단, 등록 후 `retention`(기본 1일)이 지난 로그는 자동 재처리에서 제외한다 (무한 재시도 방지).

`retention` 이 지난 로그나 장기 장애 후 누락분은 관리자 API 로 수동 재처리한다. (로그인 세션과 CSRF 토큰 필요)

```bash
curl -X POST http://localhost:9000/ext/ops/reprocess/F
```

```bash
curl -X POST http://localhost:9000/ext/ops/reprocess/P
```

전체 게시글을 다시 색인하는 일괄 적재 API(`/ext/ops/insertTextData`, `/ext/ops/insertVectorData`)는 `total`, `indexed`, `failed`, `failedIds` 를 응답하며, 실패가 있으면 `status` 가 `error` 이다.

### 2.5 운영 설정

`application.yml`

```yaml
spring:
  task:
    execution: # @ApplicationModuleListener 비동기 실행
      pool:
        core-size: 4
        max-size: 16
        queue-capacity: 500     # 초과 시 이벤트 처리 거부
      shutdown:
        await-termination: true
        await-termination-period: 30s  # 종료 시 이 시간 내 처리 못한 이벤트는 유실 (P 로 남아 자동 재처리)

egov:
  security:
    metadata:
      reload:
        initial-delay: PT10M
        interval: PT10M         # 인가 메타데이터 주기 재적재 (권한 변경 최대 반영 지연)

opensearch:
  synclog:
    enabled: true               # true 일 때만 이벤트 발행 및 자동 재처리 동작 (컨테이너 이미지 기본값은 false)
    retry:
      interval: PT5M            # 재처리 주기
      pending-grace: PT10M      # 이 시간이 지나도 P 인 로그만 재처리
      retention: P1D            # 자동 재처리 대상 기간 (등록일시 기준)
```

#### 운영 시 참고 사항

- **모니터링**: 아래 로그를 알림 대상으로 등록한다.
    - `Security metadata reload failed` / `Periodic security metadata reload failed` (인가 메타데이터)
    - `Failed to process board event` / `Board sync log retry failed` (검색 색인)
    - `Indexing into ... finished with failures` (일괄 적재)
- **동기화 상태 점검**: F 또는 오래된 P 건수가 계속 늘어나면 OpenSearch 연결 상태를 점검한다.

  ```sql
  SELECT SYNC_STTUS_CODE, COUNT(*) FROM COMTNBBSSYNCLOG GROUP BY SYNC_STTUS_CODE;
  ```

- **다중 인스턴스**: 재처리 스케줄러가 인스턴스마다 실행되어 같은 로그를 중복 처리할 수 있다. 색인은 조회 후 갱신·추가 방식이라 결과는 같으나 OpenSearch 부하가 늘어난다.
- **배포·종료**: 정상 종료 (SIGTERM)로 비동기 큐를 비운 뒤 종료되도록 한다. 강제 종료 시 유실분은 검색 색인은 자동 재처리, 인가 메타데이터는 기동 시 적재로 복구된다.
- **알려진 제약**
    - 리스너 트랜잭션이 DB 오류로 롤백되면 F 기록도 롤백되어 P 로 남는다. `pending-grace` 이후 자동 재처리된다.
    - 권한 리스너 재시도 대기 (최대 3초) 동안 이벤트 처리 스레드 1개가 점유된다.
    - 일괄 적재는 오프셋 페이징이므로 적재 중 게시글이 삭제되면 일부 게시글이 건너뛰어질 수 있다. 적재 후 `indexed` 와 게시글 수를 비교한다.

## 3. 인증·인가 / 권한 / 소유권

요청은 아래 순서로 검사한다. 앞 단계를 통과해야 다음 단계로 간다.

```
요청 ─▶ ① 인증 (로그인 세션)
       ─▶ ② URL 인가 (사용자 권한 ↔ URL 롤, DB 관리)
       ─▶ ③ 기능 권한 (관리자 전용 기능)
       ─▶ ④ 소유권 (등록자 본인만 수정·삭제)
```

| 단계       | 판단 기준                       | 담당                                                   | 거부 시                                   |
|:-----------|:--------------------------------|:-------------------------------------------------------|:------------------------------------------|
| ① 인증    | 로그인 여부                      | Spring Security 필터체인 (`egovframe-boot-starter-security`) | 로그인 화면으로 이동                     |
| ② URL 인가 | 사용자 권한에 URL 롤이 매핑됐는지 | `EgovReloadableFilterInvocationSecurityMetadataSource` | `/uat/uia/accessDenied`                   |
| ③ 기능 권한 | `ROLE_ADMIN` 보유 여부           | 서비스 (`LoginUserContextResolver` 의 `isAdmin`)        | 오류 메시지                               |
| ④ 소유권  | 리소스 등록자 = 로그인 사용자     | `@OwnerCheck` 메서드 인가 + 서비스 재확인              | 화면: 권한 없음 화면 / API: 403 + 안내메시지 |

### 3.1 인증

`application.yml` 의 `org.egovframe.security` 로 설정한다.

| 항목             | 내용                                                                                          |
|:-----------------|:----------------------------------------------------------------------------------------------|
| 방식             | 세션 기반 폼 로그인. 화면 `/uat/uia/loginView`, 처리 `/uat/uia/actionLogin`(필터체인), 로그아웃 `/uat/uia/logout` |
| 사용자 조회      | `MSATNUSERINFO`. 로그인 화면은 username 에 **사용자구분(`USER_SE`) + 아이디**를 보낸다 (예: `USR` + `webmaster`) |
| 비밀번호         | BCrypt (`hash: bcrypt`, `$2a$` 해시)                                                           |
| 동시 세션        | 사용자당 1개 (`concurrent-max-sessons: 1`). 새로 로그인하면 기존 세션이 만료된다                |
| CSRF             | 활성화. 화면은 `X-CSRF-TOKEN` 헤더로 토큰을 보낸다. 거부 시 `/uat/uia/csrfAccessDenied`         |
| 인증 없이 허용   | `permit-all-list` (메인, 로그인, 정적 리소스, `/actuator/health/**`)                           |
| 로그인 사용자 정보 | 컨트롤러는 `LoginUserContextResolver` 로 `userId`, `userName`, `uniqId`(고유ID), `isAdmin` 을 얻는다. 인증 정보가 없으면 401 |

공통 필터 (`EgovModulithFilterConfig`)

- `EgovSecurityHeaderFilter` : CSP, `X-Frame-Options: DENY` 등 보안 헤더를 모든 응답에 추가
- `EgovCsrfTokenEagerLoadFilter` : 뷰 렌더링 전에 CSRF 토큰과 세션을 미리 생성
- `EgovHtmlTagFilter` : 요청 파라미터의 HTML 태그를 이스케이프 (XSS 방지)

### 3.2 인가와 권한

URL 접근 권한은 코드가 아닌 **DB 테이블**로 관리하며, 권한관리 화면(`/sec/**`)에서 바꿀 수 있다.

```
사용자 ──(MSATNEMPLYRSCRTYESTBS)──▶ 권한 ──(MSATNAUTHORROLERELATE)──▶ 롤 (MSATNROLEINFO : URL 정규식)
                                     │
                                     └─ 권한 계층 (MSATNROLES_HIERARCHY)
```

| 테이블                  | 내용                                                                 |
|:------------------------|:---------------------------------------------------------------------|
| `MSATNAUTHORINFO`       | 권한 (`ROLE_ADMIN`, `ROLE_USER`, `ROLE_ANONYMOUS`, ...)                |
| `MSATNEMPLYRSCRTYESTBS` | 사용자(고유ID)별 권한                                                 |
| `MSATNROLEINFO`         | 롤. `ROLE_TY = 'url'` 이고 `ROLE_PTTRN` 은 정규식 (`\A/cop/brd/.*\Z`) |
| `MSATNAUTHORROLERELATE` | 권한-롤 매핑                                                          |
| `MSATNROLES_HIERARCHY`  | 권한 계층. 상위 권한은 하위 권한의 롤을 모두 가진다                    |

권한 계층 : `ROLE_ADMIN` > `ROLE_USER` > `IS_AUTHENTICATED_FULLY` > ... > `ROLE_ANONYMOUS`

기본 데이터 (`DATABASE/hsql/com_DML_hsql.sql`)의 URL 롤 매핑

| 권한             | URL                                                                                                   |
|:-----------------|:------------------------------------------------------------------------------------------------------|
| `ROLE_ANONYMOUS` | `/uat/uia/**` (로그인)                                                                                 |
| `ROLE_USER`      | `/cop/bls/**`, `/cop/bbs/**`, `/cop/brd/**`, `/cop/cmy/**` (게시판), `/uss/olp/qri/**` (설문 응답), `/ext/ops/**` (검색엔진) |
| `ROLE_ADMIN`     | 위 전체 + `/uat/uap/**` (로그인정책), `/sec/**` (권한), `/sym/ccm/**` (공통코드), `/uss/olp/{qmc,qtm,qqm,qim,qrm}/**` (설문 관리) |

> `/ext/ops/**` 에는 색인 삭제·일괄 적재 같은 관리 기능이 있으나 기본 데이터는 `ROLE_USER` 에 매핑되어 있다. 운영 환경에서는 관리자 권한으로 바꾼다.

- **변경 반영**: 롤-권한 매핑을 바꾸면 `RoleMetadataChangedEvent` 로 인가 메타데이터를 재적재한다. 이벤트가 유실되어도 주기 재적재로 반영된다 (2.4).
- **기능 권한**: URL 인가만으로 부족한 기능은 서비스에서 한 번 더 확인한다. 예를 들어 로그인정책은 `isAdmin = Y` 인 사용자만 조회·등록·수정·삭제할 수 있다.

### 3.3 소유권

URL 인가를 통과해도 **수정 화면·수정·삭제는 리소스를 등록한 사용자 본인만** 할 수 있다. 관리자도 다른 사용자가 등록한 리소스는 수정·삭제할 수 없다.

#### 구성

| 구성 요소                             | 위치 (모듈)                    | 역할                                                                                     |
|:--------------------------------------|:-------------------------------|:-----------------------------------------------------------------------------------------|
| `@OwnerCheck("리소스")`               | 각 컨트롤러 메서드              | 소유권 확인 대상 표시                                                                     |
| `EgovOwnershipSecurityConfig`         | common                         | `@OwnerCheck` 메서드 실행 전에 `OwnershipAuthorizationManager` 를 실행하는 메서드 인가 Advisor |
| `OwnershipAuthorizationManager`       | common                         | 메서드 인자 VO 의 값 필드(`bbsId`, `nttId` 등)를 키로 모아 확인 요청                         |
| `OwnershipVerifier`                   | common                         | 로그인 사용자의 고유ID 와 등록자 ID 를 비교하고, 잠금 상태를 확인                             |
| `OwnershipResolver` 구현              | 리소스를 소유한 각 모듈         | 키로 등록자 ID(`FRST_REGISTER_ID`)와 잠금 사유를 조회                                       |
| `EgovOwnershipCheckController`        | common                         | 화면이 수정·삭제 버튼을 누를 때 미리 확인하는 API                                           |
| `EgovModulithExceptionHandler`        | common                         | 소유권 거부를 화면은 권한 없음 화면, API 는 403 으로 응답                                   |

공통 모듈은 등록자를 조회하는 방법을 모르고, 각 모듈이 `OwnershipResolver` 빈을 등록한다. 다른 모듈의 테이블에 접근하지 않으므로 모듈 경계가 유지된다.

#### 처리 흐름

```
POST /cop/brd/boardUpdate  (BbsVO: bbsId, nttId, ...)
 └─ @OwnerCheck("board")
     └─ OwnershipAuthorizationManager : VO 값 → keys {bbsId, nttId, ...}
         └─ OwnershipVerifier
             ├─ 로그인 사용자 고유ID  ← UserLookupApi (login)
             ├─ 등록자 ID            ← BoardOwnershipResolver (board)
             ├─ 다르면 거부 : fail.ownership.msg
             └─ 같아도 잠금이면 거부 : findLockedMessageCode (예: 시작된 설문의 문항)
     통과 → 컨트롤러 실행
     거부 → AuthorizationDeniedException → 403 {"status":"forbidden","message":"..."}
```

#### 리소스

| 리소스                | 모듈              | 대상                       | 비고                                         |
|:----------------------|:------------------|:---------------------------|:---------------------------------------------|
| `bbsMaster`           | board (bbs, bls, cmy) | 게시판                  |                                              |
| `board`               | board (brd)       | 게시글                     | 익명 게시글은 등록자를 확인할 수 없어 거부    |
| `blog`                | board (bls)       | 블로그                     |                                              |
| `community`           | board (cmy)       | 커뮤니티                   |                                              |
| `qustnrTmplat`        | questionnaire (qtm) | 설문 템플릿              |                                              |
| `qestnrInfo`          | questionnaire (qmc) | 설문지                   |                                              |
| `qustnrQesitm`        | questionnaire (qqm) | 설문 문항                | 설문이 시작되면 등록자도 수정·삭제 불가       |
| `qustnrIem`           | questionnaire (qim) | 설문 항목                | 설문이 시작되면 등록자도 수정·삭제 불가       |
| `qustnrRespondInfo`   | questionnaire (qrm) | 설문 응답자              |                                              |

#### 화면에서 미리 확인

수정·삭제 버튼을 누르면 화면은 `static/js/egovframework/ownership.js` 의 `egovOwnershipCheck(resource, keys)` 로 현재 모듈 경로의 확인 API 를 호출하여, 권한이 없으면 화면 이동 전에 안내메시지를 보여준다.
API 는 각 모듈 경로 하위에 있으므로 그 모듈의 URL 인가를 그대로 적용받는다.

```
POST /cop/brd/ownershipCheck
{"resource": "board", "bbsId": "BBSMSTR_000000000001", "nttId": 1}

→ {"owner": false, "message": "등록자만 수정·삭제할 수 있습니다."}
```

#### 서비스 재확인과 설정

- 설문 모듈 서비스는 수정·삭제 직전에 `assertOwner` 로 등록자를 한 번 더 확인한다. `@OwnerCheck` 가 빠진 경로로 호출되어도 등록자가 아니면 처리하지 않는다.
- 상세 조회는 로그인 사용자 누구나 할 수 있다. 소유권은 수정 화면·수정·삭제에만 적용한다.
- 소유권 확인 대상은 `egov.security.ownership.pointcut` 으로 바꿀 수 있다. 기본값은 `@annotation(egovframework.com.cmm.security.ownership.OwnerCheck)` 이다.
