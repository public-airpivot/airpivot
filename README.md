# AirPivot

AirPivot은 항공권, 패키지, 호텔, 예약 관리 기능을 포함한 여행 예약 플랫폼 포트폴리오 프로젝트입니다.

본 프로젝트는 화면 렌더링을 담당하는 WAR 프로젝트와 기능별 API를 담당하는 2개의 JAR 프로젝트로 분리하여 구성하였습니다.  
웹 프로젝트는 직접 DB에 접근하지 않고, USER API JAR와 API JAR를 HTTP 통신으로 호출하는 구조입니다.

---

## 1. 프로젝트 구성

```text
airpivot
├─ com.adderwave.airpivot.web   # Thymeleaf 기반 WAR 웹 프로젝트
├─ com.adderwave.airpivot.user  # 회원/회사정보/공지/팝업/예약 관련 USER API JAR
└─ com.adderwave.airpivot.api   # 항공 스케줄/운임/호텔 API 관련 API JAR
```

---

## 2. 모듈별 역할

### com.adderwave.airpivot.web

사용자 화면과 관리자 화면을 담당하는 WAR 프로젝트입니다.

주요 역할은 다음과 같습니다.

- Thymeleaf 기반 사용자/관리자 화면 렌더링
- USER API JAR 호출
- API JAR 호출
- 항공 검색 화면 구성
- 회사정보, 공지사항, 팝업 등 관리자 화면 구성
- 예약 및 결제 화면 구성
- 외부 API 결과를 화면에 맞게 출력

### com.adderwave.airpivot.user

회원, 회사정보, 공지사항, 팝업, 예약 관련 기능을 담당하는 USER API JAR 프로젝트입니다.

주요 역할은 다음과 같습니다.

- 회사정보 관리
- 공지사항 관리
- 팝업 관리
- 패키지 예약 관리
- 파일 업로드 처리
- Oracle DB 연동
- MyBatis 기반 데이터 처리
- Redis 기반 예약 임시 점유 처리

### com.adderwave.airpivot.api

항공 및 외부 API 연동 기능을 담당하는 API JAR 프로젝트입니다.

주요 역할은 다음과 같습니다.

- 항공 스케줄 수집
- KAC / IIAC 공공데이터 API 연동
- 항공 운임 계산
- 항공사 마스터 및 별칭 관리
- 노선별 원가 및 마진 정책 관리
- Hotelbeds API 연동
- MySQL DB 연동
- JPA 기반 데이터 처리

---

## 3. 기술 스택

### Backend

- Java
- Spring Boot
- Spring MVC
- Spring WebFlux WebClient
- Spring Data JPA
- MyBatis
- Gradle

### Database / Cache

- MySQL
- Oracle
- Redis

### Frontend

- Thymeleaf
- HTML
- CSS
- JavaScript
- Ajax / Fetch API

### Infrastructure

- GCP
- Docker
- Tomcat
- Nginx

---

## 4. 실행 구조

AirPivot은 3개의 애플리케이션을 분리하여 실행합니다.

```text
1. Redis 실행
2. Oracle DB / MySQL DB 준비
3. com.adderwave.airpivot.user 실행
4. com.adderwave.airpivot.api 실행
5. com.adderwave.airpivot.web 실행
```

기본 실행 포트는 다음과 같습니다.

```text
WEB      : 8080
USER API : 14579
API JAR  : 14580
Redis    : 6379
```

---

## 5. 환경변수 설정

보안상 실제 DB 접속 정보, API Key, API Secret, 결제 sign-key는 저장소에 포함하지 않았습니다.

각 프로젝트의 `application.properties` 또는 `application.yml`은 환경변수를 통해 민감정보를 주입받도록 구성되어 있습니다.

### WEB 프로젝트 환경변수

`com.adderwave.airpivot.web` 실행 시 필요한 환경변수입니다.

```text
API_USER_URL=http://localhost:14579
API_API_URL=http://localhost:14580
HOTEL_PROXY_KEY=change-me
FILE_UPLOAD_DIR=C:/airpivot/uploads/
CDN_BASE_URL=http://localhost:14579
INICIS_MID=INIpayTest
INICIS_SIGN_KEY=change-me
```

### USER API JAR 프로젝트 환경변수

`com.adderwave.airpivot.user` 실행 시 필요한 환경변수입니다.

```text
ORACLE_DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1
ORACLE_DB_USERNAME=your_oracle_username
ORACLE_DB_PASSWORD=your_oracle_password
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
FILE_UPLOAD_DIR=C:/airpivot/uploads/
CDN_BASE_URL=http://localhost:14579
MASTER_INIT_PW=change-me
API_BASE_URL=http://localhost:14579
```

### API JAR 프로젝트 환경변수

`com.adderwave.airpivot.api` 실행 시 필요한 환경변수입니다.

```text
MYSQL_DB_URL=jdbc:mysql://localhost:3306/airpivot
MYSQL_DB_USERNAME=your_mysql_username
MYSQL_DB_PASSWORD=your_mysql_password
KAC_API_KEY=your_public_data_api_key
HOTELBEDS_CACHE_PATH=C:/airpivot/uploads/hotel-cache
HOTELBEDS_API_KEY=your_hotelbeds_api_key
HOTELBEDS_API_SECRET=your_hotelbeds_api_secret
HOTELBEDS_API_BASE_URL=https://api.test.hotelbeds.com
HOTEL_UPLOAD_PATH=C:/airpivot/uploads/hotel/
HOTEL_PROXY_KEY=change-me
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
```

---

## 6. 보안 처리

본 저장소에는 아래 정보가 포함되지 않습니다.

```text
DB 실제 접속 정보
DB 비밀번호
공공데이터포털 인증키
Hotelbeds API Key
Hotelbeds API Secret
INICIS sign-key
운영 서버 전용 설정값
```

민감정보는 환경변수 또는 별도 로컬 설정 파일을 통해 관리합니다.

---

## 7. 설정 파일 안내

각 프로젝트의 설정 파일은 민감정보를 직접 작성하지 않고 환경변수를 참조하도록 구성되어 있습니다.

예시는 다음과 같습니다.

```properties
spring.datasource.url=${MYSQL_DB_URL}
spring.datasource.username=${MYSQL_DB_USERNAME}
spring.datasource.password=${MYSQL_DB_PASSWORD}
```

실제 운영용 설정 파일이나 로컬 전용 설정 파일은 GitHub에 업로드하지 않습니다.

GitHub에 업로드하지 않는 설정 파일 예시는 다음과 같습니다.

```text
application-local.properties
application-local.yml
application-prod.properties
application-prod.yml
application-secret.properties
application-secret.yml
.env
```

---

## 8. 주요 구현 내용

- WAR / JAR / JAR 분리 구조 설계
- Thymeleaf 기반 사용자 및 관리자 화면 구현
- REST API 기반 모듈 간 통신
- 항공 스케줄 공공데이터 수집
- 항공 운임 자동 계산 구조 구현
- 항공사 마스터 / 별칭 기반 데이터 표준화
- 노선별 원가 및 마진 정책 관리
- 회사정보, 공지사항, 팝업 관리자 기능 구현
- 파일 업로드 및 이미지 경로 처리
- Redis 기반 예약 임시 점유 구조 적용
- Oracle / MySQL 분리 사용
- GCP 서버 배포 환경 구성

---

## 9. 프로젝트 특징

본 프로젝트는 단일 애플리케이션이 모든 기능을 처리하는 방식이 아니라, 화면을 담당하는 WAR와 기능별 API JAR를 분리하여 구성하였습니다.

이를 통해 화면 계층과 API 계층의 역할을 분리하고, 항공 스케줄 수집, 예약 관리, 회사정보 관리, 파일 업로드 등 기능별 책임을 나누어 구현하였습니다.

또한 항공 데이터는 외부 공공데이터를 수집한 뒤, 항공사명 표준화, 노선별 원가, 마진 정책을 기반으로 사용자에게 판매 가능한 운임 정보를 제공하도록 구성하였습니다.

---

## 10. 실행 시 참고사항

본 저장소는 포트폴리오 공개용 저장소입니다.

실제 운영 서버의 DB 접속 정보, API Key, API Secret 등은 포함되어 있지 않으므로, 실행하려면 각 환경에 맞는 DB와 환경변수 설정이 필요합니다.

로컬 실행 시에는 다음 순서로 확인합니다.

```text
1. MySQL / Oracle DB 연결 정보 설정
2. Redis 실행
3. USER API JAR 실행
4. API JAR 실행
5. WEB WAR 실행
6. 브라우저에서 http://localhost:8080 접속
```
