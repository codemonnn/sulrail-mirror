# 설레일 포팅 매뉴얼

- - -

## 1. 기술 스택 & 개발 환경

### [사용 도구]

- 이슈 관리: JIRA
- 형상 관리: GitLab
- CI/CD: EC2, Docker, Jenkins


### [개발 환경]

- Android
  - JDK: OpenJDK 17.0.13
  - Gradle: 8.11.1
  - AGP: 8.10.1
  - IDE: Android Studio Narwhal(2025.1.2)


- Back-end
  - JDK: openjdk 21.0.8
  - SpringBoot: 3.5.3
  - Gradle: 8.14.3
  - IDE: JetBrains IntelliJ IDEA Ultimate 2023.3.8


- DB
  - MySQL: 9.4.0
  - Redis: 8.0.3
  - Qdrant: 1.15.3

### [외부 서비스]

- Google Map API
- Firebase API
- OpenAI API

- - -

## 2. 서버 운영 환경 & 설정
운영 환경에서 필요한 설정 파일은 현 폴더의 [하위 디랙토리](./deploy)에 포함되어있습니다.


- JDK: openjdk 21.0.8


- Infra
  - Server:
    - AWS EC2: Ubuntu 22.04.5 LTS
  - Containerization Platform:
    - Docker: 27.5.1
  - CI/CD:
    - Jenkins: 2.516.1-lts
  - Web Server
    - Nginx: 1.28.0


- DB
  - MySQL: Ver 9.4.0 for Linux on x86_64 (MySQL Community Server - GPL)
  - Redis: 8.0.3
  - Qdrant: 1.15.3

### [환경변수]

```
[Back-end]
# Common
# CoolSMS 관련 설정
COOL_SMS_SENDER={CoolSMS 발송 번호}
COOL_SMS_KEY={CoolSMS API 키}
COOL_SMS_SECRET={CoolSMS 시크릿}
COOL_SMS_DOMAIN={CoolSMS 도메인}

# JWT
ACCESS_EXPIRE={JWT 만료 시간}
ACCESS_SECRET={JWT 시크릿}
ACCESS_NAME={JWT 쿠기 키 네임}
REFRESH_EXPIRE={리프레시 토큰 만료 시간}
REFRESH_SECRET={리프레시 토큰 시크릿}
REFRESH_NAME={리프레시 토큰 쿠키 키 네임}

# AI
OPEN_AI_BASE_URL={OpenAI 호출 Base URL}
OPEN_AI_API_KEY={OpenAI API KEY}


# Train
TRAIN_API_KEY={기차 조회 API 키 (https://www.data.go.kr/data/15098552)}

# Cookie Domain
DOMAIN={서버 도메인}

# Firebase Service Key
FIREBASE_SERVICE_KEY={Firebase 서비스 키 (base64 인코딩 키)}

# OCR Service Key
OCR_SERVICE_KEY={Google vision 서비스 키 (base64 인코딩 키)}

# KAKAO REST Key
KAKAO_REST_KEY={카카오 API 키}

# --
# Remote
MYSQL_URL=jdbc:mysql://{도메인}:{포트}/{DB 이름}
MYSQL_USERNAME={DB 아이디}
MYSQL_PASSWORD={DB 패스워드}

REDIS_HOST={Redis 호스트}
REDIS_PORT={Redis 포트}

QDRANT_HOST={Qdrant 호스트}
QDRANT_PORT={Qdrant 포트}
QDRANT_API_KEY={Qdrant api 키}

IMAGE_DIR={이미지 저장 경로}
PROFILE_DIR={프로필 이미지 저장 경로}
REVIEW_DIR={리뷰 이미지 저장 경로}

FULL_PROFILE_DIR=https://{도메인}/{프로필 이미지 저장 경로}
FULL_REVIEW_DIR=https://{도메인}/{리뷰 이미지 저장 경로}
```
- 운영 환경에서는 Jenkins-Credentials 를 통해 환경 변수가 주입됩니다.

### [MySQL config]

```
[{project_root}/infra/mysql/config/ft.cnf]

[mysqld]
innodb_ft_min_token_size=1
ft_min_word_len=1
ft_stopword_file = ""
innodb_ft_enable_stopword = OFF

```

### [Nginx config]

```
[{project_root}/infra/nginx/conf.d/default.conf]

server {
    listen 80;
    client_max_body_size 20M; 

    root /html;
    index index.html;

    listen 443 ssl;
    ssl_certificate /etc/letsencrypt/live/{도메인}/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/{도메인}/privkey.pem;

    location / {
        proxy_pass http://codemon-sulrail-api:8080;
        proxy_set_header   Host              $host;
        proxy_set_header   X-Real-IP         $remote_addr;
        proxy_set_header   X-Forwarded-For   $proxy_add_x_forwarded_for;
        proxy_set_header   X-Forwarded-Proto $scheme;
        proxy_set_header   Upgrade           $http_upgrade;
        proxy_set_header   Connection        "Upgrade";

        proxy_read_timeout 3600s;
        proxy_send_timeout 3600s;
        proxy_buffering off;
    }
}

```

### [인프라 설정용 파일 목록]
```
[{projectRoot}/*]

compose-down.sh
compose-up.sh
docker-compose.base.yml
docker-compose.infra.yml
docker-compose.sulrail.yml
```
- jenkins 컨테이너에서 host의 docker명령을 호출해야 하므로, jenkins 기본 이미지를 사용하지 않습니다. 
- compose-up.sh, compose-down.sh로 compose를 batch로 제어할 수 있습니다.
- compose-up.sh 실행 시 docker 패키지가 포함된 jenkins 이미지가 자동으로 빌드됩니다.

### [인프라 설정용 환경변수]
```
[{projectRoot}/.env]

NGINX_DIRECTORY={Nginx 관리용 디렉토리 루트}

MYSQL_DIRECTORY={MySQL 관리용 디렉토리 루트}
MYSQL_ROOT_PASSWORD={MySQL 루트 비밀번호}
MYSQL_USER={MySQL 기본 계정 아이디}
MYSQL_PASSWORD={MySQL 기본 계정 비밀번호}

REDIS_DIRECTORY={Redis 관리용 디렉토리 루트}

QDRANT_DIRECTORY={Qdrant 관리용 디렉토리 루트}
QDRANT_API_KEY={Qdrant API 키}
```

### [Dockerfile]
```
[{srcRoot}/sulrail-api-server/Dockerfile]

FROM openjdk:21-jdk-slim

ARG JAR_FILE=build/libs/sulrail-0.0.1-SNAPSHOT.jar

COPY ${JAR_FILE} app.jar

ENTRYPOINT ["java", "-jar", "/app.jar"]
```

- - -

## 3. 빌드 및 배포 (Jenkins)

### [Jenkinsfile]
```
[{srcRoot}/sulrail-api-server/Jenkinsfile]

node {
  def IMAGE_NAME = "codemon-sulrail-api"
  def IMAGE_TAG  = "latest"

  stage('Checkout') {
    checkout scm
  }
  
  dir('sulrail-api-server') {

    stage('Clean Up Docker Container And Image') {
      sh 'docker-compose down'
      sh 'docker image rm codemon-sulrail-api || true'
    }

    stage('Generate .env file') {
      withCredentials([file(credentialsId: 'sulrail-env-file', variable: 'ENV_FILE')]) {
        sh '''
          rm -f .env
          cp "$ENV_FILE" .env
        '''
      }
    }
    
    stage('Gradle Build') {
      sh 'chmod +x gradlew'
      sh './gradlew clean build -x test'
    }

    stage('Docker Build') {
      sh """
        docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .
      """
    }

    stage('Deploy API Server') {
      sh """
        docker-compose -f docker-compose.yml down
        docker-compose -f docker-compose.yml up -d
      """
    }

  }

  stage('Clean Up') {
    echo '✅ Scripted pipeline completed.'
  }
}
```
- Jenkins-Credentials 를 통해 환경 변수가 주입됩니다. 따라서 `sulrail-env-file`이라는 Credential로 위 api-sever용 .env를 업로드 해야합니다.

### [api-server 실행용 docker-compose.yml]
```
[{srcRoot}/sulrail-api-server/docker-compose.yml]

services:
  codemon-sulrail-api:
    container_name:   codemon-sulrail-api
    image:            codemon-sulrail-api:latest
    restart: always
    env_file:
      - .env
    networks:
      - codemon-bridge
    volumes:
      - /etc/timezone:/etc/timezone:ro
      - /etc/localtime:/etc/localtime:ro
      - sulrail-upload:/images

volumes:
  sulrail-upload:
    external: true

networks:
  codemon-bridge:
    external: true
```
- 미리 인프라가 구축된 운영 서버의 네트워크 브릿지에 연결됩니다. 
