# egovframe-modulith-common-components — 컨테이너/쿠버네티스 운영 안내

## 사전 요구 사항

| 도구 | 최소 버전 | 용도 |
|------|-----------|------|
| Docker | 24 이상 | 이미지 빌드 및 Compose 실행 |
| kubectl | 1.27 이상 | 쿠버네티스 배포 |
| (선택) minikube / Docker Desktop / kind | — | 로컬 클러스터 |

| 항목 | 값 |
|------|----|
| 리소스명(Deployment/Service/이미지) | `egovframe-modulith-common-components` |
| OpenSearch 리소스명 (선택 구성) | `egovframe-modulith-common-components-opensearch` |
| 컨텍스트 경로 | `/` |
| 컨테이너 포트 | `9000` |
| NodePort | `30090` |
| 헬스체크 | `/actuator/health/liveness`, `/actuator/health/readiness` |

| 파일 | 내용 |
|------|------|
| `deployment.yml`, `service.yml` | 애플리케이션 (내장 HSQLDB, 검색 비활성) |
| `secret.yml` | 암호화 키 (`EGOV_CRYPTO_ALGORITHM_KEY`, `EGOV_CRYPTO_ALGORITHM_KEY_HASH`), 세션 쿠키 Secure 여부 |
| `search/` | 검색 모듈 (OpenSearch 접속 Secret, 개발용 단일 노드 OpenSearch `opensearchproject/opensearch:2.19.1`) |

---

## 1. 이미지 빌드

```bash
# 프로젝트 루트에서 실행
docker build -t egovframe-modulith-common-components:5.1.0 .
```

멀티 스테이지 빌드로 Maven JAR 빌드 → 실행 이미지(Eclipse Temurin JRE 17)를 순서대로 생성합니다.  
빌드 캐시(`/root/.m2`)를 활용하려면 BuildKit을 활성화(`DOCKER_BUILDKIT=1`)하세요.

이미지 기본 환경변수 (`application.yml` 의 값을 덮어씀)

| 환경 변수 | 이미지 기본값 | 설명 |
|-----------|---------------|------|
| `JAVA_OPTS` | `-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError` | JVM 옵션 |
| `FILE_BOARD_UPLOADDIR` / `FILE_CK_UPLOADDIR` | `/upload/board` / `/upload/ckeditor` | 게시판·CKEditor 첨부파일 경로 |
| `APP_SEARCHCONFIGPATH` | (빈 값) | 검색 설정 파일. 비어 있으면 임베딩 모델을 적재하지 않음 |
| `OPENSEARCH_SYNCLOG_ENABLED` | `false` | 게시글 색인 이벤트 발행 및 자동 재처리 |
| `EGOV_LOG_LEVEL` / `JPA_SHOW_SQL` | `info` / `false` | 로그 레벨, SQL 출력 |

---

## 2. Docker Compose로 로컬 실행

```bash
# 실행 (내장 HSQLDB, 검색 비활성)
docker compose up -d --build

# 실행 (검색 : OpenSearch 연동)
docker compose -f docker-compose.yml -f docker-compose.opensearch.yml up -d --build

# 로그 확인
docker compose logs -f

# 중지 및 컨테이너 삭제 (OpenSearch 구성은 -f 옵션 동일하게 지정, 볼륨까지 삭제 시 -v)
docker compose down
```

접속: http://localhost:9000/

| 환경 변수 | 기본값 | 설명 |
|-----------|--------|------|
| `APP_VERSION` | `5.1.0` | 빌드/실행할 이미지 태그 |
| `APP_PORT` | `9000` | 호스트 노출 포트 |
| `JAVA_OPTS` | `-Xms256m -Xmx1g -XX:+ExitOnOutOfMemoryError` | JVM 옵션 |
| `EGOV_CRYPTO_ALGORITHM_KEY` / `EGOV_CRYPTO_ALGORITHM_KEY_HASH` | `application.yml` 기본값 | 암호화 키 (운영 시 반드시 변경) |
| `SESSION_COOKIE_SECURE` | `false` | TLS 종료 프록시 뒤에서 운영 시 `true` |
| `SPRINGDOC_ENABLED` | `true` | Swagger UI (`/swagger-ui/index.html`) |
| `EGOV_LOG_LEVEL` | `info` | `egovframework`, `org.egovframe.rte` 로그 레벨 |
| `EGOV_SEARCH_CONFIG_DIR` | `~/EgovSearch-Config` | 검색 설정 디렉토리 (OpenSearch 구성) |
| `OPENSEARCH_PORT` | `9200` | OpenSearch 호스트 노출 포트 (OpenSearch 구성, 사용 중이면 변경) |

### 검색(OpenSearch) 구성

`EGOV_SEARCH_CONFIG_DIR` 은 아래 구조여야 하며 컨테이너의 `/app/EgovSearch-Config` (HOME=`/app`) 로 읽기 전용 마운트됩니다.

```
EgovSearch-Config/
├── config/searchConfig.json        # "modelPath": "${HOME}/EgovSearch-Config/model/model.onnx" 형식
├── model/model.onnx, tokenizer.json
└── example/stoptags.txt, synonyms.txt, dictionaryRules.txt
```

> - `searchConfig.json` 의 경로는 `${HOME}/EgovSearch-Config/...` 로 작성합니다. 절대경로(`/Users/...`)는 컨테이너에서 찾을 수 없습니다.
> - OpenSearch 는 최초 기동 시 `analysis-nori` 플러그인을 설치하므로 인터넷 연결이 필요하고 기동이 1~2분 걸립니다.
> - 개발용으로 보안 플러그인을 끈 HTTP 단일 노드입니다. 운영 OpenSearch(HTTPS)는 `OPENSEARCH_PROTOCOL=https`, `OPENSEARCH_USERNAME`, `OPENSEARCH_PASSWORD`, `OPENSEARCH_KEYSTORE_PATH` 를 지정합니다.

헬스 확인:
```bash
curl -s http://localhost:9000/actuator/health/readiness
```

---

## 3. 쿠버네티스 배포

### 3-1. 이미지 준비

`k8s/deployment.yml`의 `image` 값을 실제 레지스트리 경로로 변경합니다.

```yaml
# 예시
image: ghcr.io/<org>/egovframe-modulith-common-components:5.1.0
```

로컬 클러스터는 환경에 따라 이미지를 적재합니다.

| 환경 | 이미지 적재 |
|------|-------------|
| minikube | `minikube image load egovframe-modulith-common-components:5.1.0` |
| kind | `kind load docker-image egovframe-modulith-common-components:5.1.0` |
| Docker Desktop | 별도 적재 불필요 (로컬 Docker 이미지 그대로 사용) |

> **참고**
> - 내장 HSQLDB(인메모리)를 사용하므로 Pod 재시작 시 데이터가 초기화되고, Pod 간 데이터가 공유되지 않습니다. 외부 DB 연동 전까지 `replicas: 1`을 유지하세요.
> - 컨테이너는 root 가 아닌 계정(UID/GID 1000), 읽기 전용 루트 파일시스템으로 실행됩니다 (`/upload`, `/tmp` 만 쓰기 가능).
> - 첨부파일 볼륨(`upload`)은 `emptyDir` 이므로 Pod 재생성 시 유실됩니다. 운영은 PVC(레플리카 2개 이상이면 `ReadWriteMany`)로 교체하세요.
> - Swagger UI 는 `SPRINGDOC_ENABLED: "false"` 로 비활성화되어 있습니다.

### 3-2. 매니페스트 적용 (기본 : 검색 비활성)

```bash
# secret.yml 의 암호화 키를 운영 값으로 변경한 뒤 적용
kubectl apply -f k8s/
```

`kubectl apply -f k8s/` 는 하위 디렉토리(`k8s/search/`)를 포함하지 않으므로 검색 구성은 3-3 절차로 별도 적용합니다.

### 3-3. 검색(OpenSearch) 연동 (선택)

`k8s/search/` 를 적용하면 개발용 OpenSearch 가 배포되고, 앱이 `envFrom`(optional)으로 참조하는 검색 접속 Secret(`egovframe-modulith-common-components-search`)이 생성됩니다.  
외부(관리형) OpenSearch 를 사용하면 `search/opensearch.yml` 은 적용하지 않고 `search/secret.yml` 의 접속정보만 수정합니다.

1. 검색 설정 파일(`config/`, `model/`, `example/`)을 담을 PVC 를 만들고 파일을 복사합니다.

    ```bash
    kubectl apply -f - <<'EOF'
    apiVersion: v1
    kind: PersistentVolumeClaim
    metadata:
      name: egovframe-modulith-common-components-search-config
    spec:
      accessModes: ["ReadWriteOnce"]
      resources:
        requests:
          storage: 2Gi
    EOF

    # 임시 Pod 로 파일 복사 (searchConfig.json 경로는 ${HOME}/EgovSearch-Config/... 형식)
    kubectl run search-config-loader --image=busybox:1.36 --restart=Never \
      --overrides='{"spec":{"containers":[{"name":"loader","image":"busybox:1.36","command":["sleep","3600"],"volumeMounts":[{"name":"c","mountPath":"/data"}]}],"volumes":[{"name":"c","persistentVolumeClaim":{"claimName":"egovframe-modulith-common-components-search-config"}}]}}'
    kubectl wait --for=condition=Ready pod/search-config-loader
    kubectl cp ~/EgovSearch-Config/. search-config-loader:/data/
    kubectl delete pod search-config-loader
    ```

2. `deployment.yml` 의 `search-config` 볼륨을 PVC 로 교체합니다.

    ```yaml
    - name: search-config
      persistentVolumeClaim:
        claimName: egovframe-modulith-common-components-search-config
        readOnly: true
    ```

3. 적용합니다.

    ```bash
    kubectl apply -f k8s/search/
    kubectl rollout status deployment/egovframe-modulith-common-components-opensearch
    kubectl apply -f k8s/

    # 앱이 이미 실행 중이면 재시작하여 검색 접속정보 반영
    kubectl rollout restart deployment/egovframe-modulith-common-components
    ```

> - OpenSearch 는 최초 기동 시 `analysis-nori` 플러그인을 설치하므로 클러스터에서 인터넷 연결이 필요합니다. 폐쇄망은 플러그인을 포함한 이미지를 별도로 빌드하여 사용합니다.
> - OpenSearch 노드에 따라 `vm.max_map_count=262144` 이상이 필요합니다 (`max virtual memory areas` 오류로 기동 실패 시).
> - `search/secret.yml` 의 비밀번호는 예시 값입니다. 운영에서는 SealedSecrets, External Secrets Operator 등으로 교체하세요.
> - 검색 사용 시 ONNX 임베딩 모델 적재로 메모리 사용량이 늘어납니다. OOM 발생 시 `resources.limits.memory` 를 늘립니다.

### 3-4. 배포 상태 확인

```bash
# Pod 상태
kubectl get pods -l app.kubernetes.io/part-of=egovframe-template

# Deployment 롤아웃 완료 대기
kubectl rollout status deployment/egovframe-modulith-common-components

# 검색 활성 여부 확인 (비어 있으면 검색 비활성)
kubectl exec deployment/egovframe-modulith-common-components -- printenv APP_SEARCHCONFIGPATH
```

---

## 4. 접속

### NodePort (service.yml 기준)

service.yml은 `type: NodePort`, `nodePort: 30090`로 설정되어 있습니다.  
클러스터 내부에서는 `egovframe-modulith-common-components:9000`으로 접근할 수 있습니다.

| 환경 | 접속 URL |
|------|----------|
| minikube | `http://<minikube INTERNAL-IP>:30090/` (`kubectl get nodes -o wide` 로 INTERNAL-IP 확인) |
| Docker Desktop / kind | `http://localhost:30090/` |

> Apple Silicon Mac 에서 minikube + docker driver 를 사용하면 NodePort 로 연결되지 않을 수 있습니다.
> 이 경우 `minikube service egovframe-modulith-common-components` 으로 로컬 터널을 구성하거나 아래 포트 포워딩을 사용합니다.
> 같은 클러스터에 30090 을 쓰는 다른 서비스가 있으면 `nodePort` 를 변경합니다.

### 포트 포워딩 (개발/테스트 용)

```bash
kubectl port-forward service/egovframe-modulith-common-components 9000:9000
```

접속: http://localhost:9000/

---

## 5. 헬스체크 확인

```bash
curl -s http://localhost:9000/actuator/health/readiness
```

정상 응답 예시:
```json
{"status":"UP"}
```

k8s Probe 설정 요약:

| Probe | 경로 | 설정 |
|-------|------|------|
| startup | /actuator/health/liveness | 20초 후 5초 간격, 최대 36회 (약 3분) |
| readiness | /actuator/health/readiness | 10초 간격 |
| liveness | /actuator/health/liveness | 20초 간격 |

Pod가 `Running` 상태이고 `READY` 열이 `1/1`이면 정상입니다.  
종료 시 비동기 이벤트 큐 처리(최대 30초)를 위해 `terminationGracePeriodSeconds: 60` 으로 설정되어 있습니다.

---

## 6. 삭제

```bash
kubectl delete -f k8s/search/   # 검색 구성 사용 시 (OpenSearch PVC 포함, 색인 삭제)
kubectl delete -f k8s/
kubectl delete pvc egovframe-modulith-common-components-search-config --ignore-not-found
```
