# 언어 지원 서비스 — 백엔드 현황 및 프론트 연동 가이드

> 프론트엔드 연동·기획 참고용 문서 (백엔드 기준 정리)

---

## 1. 현재 백엔드에서 완료된 부분

### 1.1 서버 메시지 i18n (에러/검증 응답)

- **목적**: API 에러·검증 실패 시, 요청한 언어로 메시지를 내려줌.
- **Locale 결정 순서**
  1. **X-Locale** 헤더 (권장, 예: `ko`, `en`, `ja`, `zh-Hans`, `es`, `fr`, `de`, `pt-BR`)
  2. **Accept-Language**
  3. 없으면 **기본값 `ko`**
- **지원 언어 (8종, 프론트와 동일)**: `ko`, `en`, `ja`, `zh-Hans`, `es`, `fr`, `de`, `pt-BR`

**에러 응답 형식 (모든 4xx/5xx API 공통)**

```json
{
  "code": "VALIDATION_ERROR",
  "messageKey": "VALIDATION_ERROR",
  "message": "요청 값이 올바르지 않습니다.",
  "status": 400,
  "path": "/api/...",
  "timestamp": "2026-02-20T12:00:00+09:00",
  "errors": [
    { "field": "email", "reason": "형식이 올바르지 않습니다." }
  ]
}
```

| 필드 | 설명 |
|------|------|
| `code` | 에러 코드 (고정값, 클라이언트 분기용) |
| `messageKey` | i18n 키 (현재는 code와 동일) |
| `message` | **요청 Locale에 맞춘** 사용자용 메시지 (ko/en/ja/zh-Hans/es/fr/de/pt-BR) |
| `errors` | validation 실패 시 필드별 사유 (있을 때만) |

**현재 메시지가 제공되는 에러 코드 (messageKey = code)**

- 400: `VALIDATION_ERROR`, `BAD_REQUEST`
- 401/403: `UNAUTHORIZED`, `FORBIDDEN`
- 404: `USER_NOT_FOUND`, `COURSE_NOT_FOUND`, `COURSE_REQUEST_NOT_FOUND`, `RESOURCE_NOT_FOUND`, `FILE_NOT_FOUND`, `COUPON_NOT_FOUND`, `COURSE_UNIT_NOT_FOUND`, `LEARNING_PROGRESS_NOT_FOUND`, `REVIEW_NOT_FOUND`
- 409: `CONFLICT`, `EXIST_COUPON`, `COURSE_ALREADY_IN_CART`, `COURSE_ALREADY_OWNED`
- 500: `INTERNAL_ERROR`
- 기타: `SAME_AS_OLD_PASSWORD`
- 번역 API: `TRANSLATE_TOO_LONG`, `TRANSLATE_RATE_LIMIT`, `TRANSLATE_FAILED`

---

### 1.2 기계번역 프록시 API

- **목적**: UGC(글/댓글 등)를 “번역 보기” 시에만 서버에서 번역 API 호출 (API 키 보호).
- **엔드포인트**: `POST /api/translate` (인증 불필요, 레이트 리밋으로 보호)

**Request**

```json
{
  "text": "번역할 원문 텍스트",
  "targetLang": "en",
  "sourceLang": "ko"
}
```

| 필드 | 필수 | 설명 |
|------|------|------|
| `text` | O | 번역할 내용 (최대 10,000자) |
| `targetLang` | O | 목표 언어 (예: `ko`, `en`) |
| `sourceLang` | X | 원문 언어 (없으면 자동 감지) |

**Response (성공 200)**

```json
{
  "translatedText": "Translated text.",
  "cached": false,
  "provider": "gemini"
}
```

**제한 사항**

- 텍스트 길이: 최대 10,000자 (초과 시 `TRANSLATE_TOO_LONG` 400)
- 레이트 리밋: IP당 분당 60회 (초과 시 `TRANSLATE_RATE_LIMIT` 429)
- 실패 시: `TRANSLATE_FAILED` 500 등 → 위와 동일한 에러 응답 형식 + `message`는 Locale에 맞게 내려짐

---

## 2. 프론트엔드에서 해주면 좋은 것 (백엔드 연동 약속)

- **모든 API 요청에 `X-Locale` 헤더 추가**  
  - 예: `X-Locale: ko`, `X-Locale: en`  
  - 현재 사용 중인 UI 언어와 동일하게 보내면, 에러/검증 메시지가 그 언어로 내려옴.
- **번역 보기**  
  - 현재 UI 언어를 `targetLang`으로 두고 `POST /api/translate` 호출.  
  - 예: UI가 영어면 `targetLang: "en"`, 원문이 한국어면 `sourceLang: "ko"` (선택).

---

## 3. 백엔드 추가 진행 완료·규칙

### 3.1 완료된 추가 작업

| 항목 | 내용 |
|------|------|
| **지원 언어 확장** | LocaleConfig에 `ko`, `en`, `ja`, `zh-Hans`, `es`, `fr`, `de`, `pt-BR` 8종 허용. `messages_ja.properties`, `messages_zh_Hans.properties`, `messages_es.properties`, `messages_fr.properties`, `messages_de.properties`, `messages_pt_BR.properties` 추가. |
| **Validation 메시지 키** | 모든 `messages_*.properties`에 공통 키 추가: `validation.required`, `validation.email`, `validation.size.min`, `validation.size.max`, `validation.positive`, `validation.past`, `validation.future`. DTO에서 `message = "{validation.xxx}"` 사용 시 해당 Locale 메시지 적용. |

### 3.2 에러 코드 추가 시 체크리스트 (백엔드 규칙)

새 `ErrorCode`를 추가할 때마다 아래를 수행해야 합니다.

1. `ErrorCode.java`에 enum 상수 추가.
2. **모든** 지원 언어용 `messages_*.properties`에 **동일 키**로 문구 추가:
   - `messages_ko.properties`, `messages_en.properties`, `messages_ja.properties`, `messages_zh_Hans.properties`, `messages_es.properties`, `messages_fr.properties`, `messages_de.properties`, `messages_pt_BR.properties`
3. 누락 시 해당 Locale에서는 기본(fallback) 문구만 노출되므로, 배포 전 체크 권장.

### 3.3 아직 미적용·선택 항목

| 구분 | 내용 |
|------|------|
| **API 응답의 일반 텍스트** | 상태명, 역할명, 라벨 등 “에러가 아닌” 문구는 i18n 미적용. 필요 시 메시지 키 또는 다국어 필드 설계. |
| **이메일/알림 다국어** | 가입 환영, 비밀번호 재설정 등 메일/알림 본문을 사용자 언어로 보내려면 사용자 locale 저장 + 발송 시 해당 언어 템플릿 선택 필요. |

---

## 4. 참고 — 백엔드 파일 위치

| 역할 | 경로 |
|------|------|
| Locale 결정 + MessageSource | `base/config/LocaleConfig.java` |
| 에러·Validation 메시지 리소스 | `resources/messages_ko.properties`, `messages_en.properties`, `messages_ja.properties`, `messages_zh_Hans.properties`, `messages_es.properties`, `messages_fr.properties`, `messages_de.properties`, `messages_pt_BR.properties` |
| 에러 응답 DTO | `base/exception/ErrorResponse.java`, `ErrorCode.java` |
| 예외 처리 시 메시지 조회 | `base/exception/GlobalExceptionHandler.java` |
| 번역 API | `domain/translate/` (Controller, Service, DTO, Entity, Repository) |
| 번역 캐시 테이블 | Flyway `V40__translation_cache.sql` |

---

*문서 버전: 2026-02-20 (2차: 지원 언어 8종 확장, Validation 키 추가, 에러코드 동기화 규칙 반영)*
