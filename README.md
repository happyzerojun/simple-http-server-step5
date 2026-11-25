<div align="center">
  <img width="160" height="160" alt="서버 캐릭터 5단계" src="images/logo.png" />
  <h1>simple-http-server step5</h1>
  <p><strong>요청·응답 객체와 정적 파일 응답</strong></p>
  <p>요청 파싱과 응답 작성을 `HttpRequest`·`HttpResponse` 객체로 나누고 정적 HTML 파일을 응답하는 HTTP 서버입니다.<br/>
  Java 소켓으로 HTTP 서버를 단계별로 구현하는 수업 과제의 5단계입니다.<br/>
  📅 <b>개발 기간</b> : 2026.10.15</p>
</div>

## 구현 내용

- `HttpRequestImpl`이 요청 줄에서 메서드와 URI를 읽고, 쿼리 문자열은 파라미터로, 헤더는 맵으로 저장합니다. 속성(attribute)도 저장합니다.
- `HttpResponseImpl`이 소켓에 쓰는 `PrintWriter`와 문자 인코딩(기본 utf-8)을 제공합니다.
- `ResponseUtils`가 클래스패스의 리소스 존재 여부를 확인하고, 파일 내용을 읽고, 200·404 응답 헤더를 만듭니다.
- `HttpJob`이 `/index.html` 같은 리소스가 있으면 200으로, 없으면(`/` 포함) `404.html`로 404를 응답합니다.

## 화면

서버를 띄우고 브라우저에서 확인한 결과입니다.

| /index.html 요청 | 없는 주소 요청: 404 |
|---|---|
| <img alt="/index.html 요청" src="images/screen-index-html.png" /> | <img alt="없는 주소 요청: 404" src="images/screen-nothing-html.png" /> |

## Tech Stacks

| 구분 | 기술 스택 |
|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=flat) ![Logback](https://img.shields.io/badge/Logback-1D1D1D?style=flat) |

## 디렉터리 구조

`src/main/java/com/nhnacademy/` 아래입니다.

| 경로 | 내용 |
|---|---|
| `http/channel/` | `RequestChannel`, `HttpJob`, `Executable` |
| `http/request/` | `HttpRequest`, `HttpRequestImpl` |
| `http/response/` | `HttpResponse`, `HttpResponseImpl` |
| `http/util/ResponseUtils.java` | 리소스 읽기, 응답 헤더 생성 |
| `resources/` | `index.html`, `404.html` |

테스트는 `src/test/java`에 있습니다. `HttpRequestImplTest`, `HttpResponseImplTest`, `ResponseUtilsTest`.

## 실행 방법

Java 21과 Maven이 필요합니다.

```bash
mvn test
```

`App` 클래스의 `main`을 실행하면 서버가 8080 포트에서 시작합니다.
