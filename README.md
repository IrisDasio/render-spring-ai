# Lunch Pick · Render Spring AI

Spring Boot 4 + Spring MVC + Thymeleaf 기반 AI 점심 메뉴 추천 웹 애플리케이션입니다. Groq의 OpenAI-compatible Chat Completions API를 Java RestClient로 직접 호출합니다. Spring AI 및 별도 AI SDK는 사용하지 않습니다.

## Stack
- Java 21 / Spring Boot 4.0.0
- Gradle (Groovy DSL)
- Spring MVC / Thymeleaf
- Groq API: openai/gpt-oss-120b
- Docker multi-stage build / Render

## Run locally
JDK 21과 Gradle이 필요합니다. Groq API 키를 환경변수로 설정한 뒤 실행합니다.

```bash
export GROQ_API_KEY=your_groq_api_key
gradle bootRun
```

Open http://localhost:8080.

## API
POST /api/menu/recommend

Request:
```json
{
  "preference": "든든하고 매콤한 음식",
  "category": "한식",
  "exclude": "해산물",
  "budget": "1만원 ~ 1만 5천원",
  "extra": "빨리 먹을 수 있는 메뉴"
}
```

Response:
```json
{ "recommendation": "오늘은 ..." }
```

## Deploy to Render
1. Create a Web Service and connect this repository.
2. Select Docker runtime and set Dockerfile path to ./Dockerfile.
3. In Environment, add GROQ_API_KEY as a secret environment variable.
4. Deploy. Render's PORT is read automatically; local default is 8080.

The API key is read only by the backend and is never sent to the browser.

## Groq API
- Endpoint: https://api.groq.com/openai/v1/chat/completions
- Model: openai/gpt-oss-120b
- Authentication: Authorization: Bearer GROQ_API_KEY

See https://console.groq.com/docs/api-reference.
