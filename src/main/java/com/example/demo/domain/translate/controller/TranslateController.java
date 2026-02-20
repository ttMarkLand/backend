package com.example.demo.domain.translate.controller;

import com.example.demo.domain.translate.dto.TranslateRequest;
import com.example.demo.domain.translate.dto.TranslateResponse;
import com.example.demo.domain.translate.service.TranslateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/translate")
@RequiredArgsConstructor
public class TranslateController {

    private final TranslateService translateService;

    /**
     * 기계번역 프록시: 번역 API는 서버에서만 호출(키 보호).
     * 캐시 키 = hash(text) + targetLang + sourceLang (Redis 없으면 DB).
     * 레이트리밋: IP(또는 로그인 시 사용자) 기준 분당 N회.
     */
    @PostMapping
    public TranslateResponse translate(
            @Valid @RequestBody TranslateRequest request,
            HttpServletRequest httpRequest
    ) {
        String rateLimitKey = resolveRateLimitKey(httpRequest);
        return translateService.translate(request, rateLimitKey);
    }

    private String resolveRateLimitKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
