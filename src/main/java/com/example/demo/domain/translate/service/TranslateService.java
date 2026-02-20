package com.example.demo.domain.translate.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.translate.dto.TranslateRequest;
import com.example.demo.domain.translate.dto.TranslateResponse;
import com.example.demo.domain.translate.entity.TranslationCache;
import com.example.demo.domain.translate.repository.TranslationCacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranslateService {

    private static final int MAX_TEXT_LENGTH = 10_000;
    private static final int RATE_LIMIT_PER_MINUTE = 60;
    private static final long WINDOW_MS = 60_000L;
    private static final String PROVIDER = "gemini";

    private final ChatModel chatModel;
    private final TranslationCacheRepository cacheRepository;

    @Value("${app.translate.rate-limit-per-minute:60}")
    private int rateLimitPerMinute;

    private final ConcurrentHashMap<String, RateWindow> rateMap = new ConcurrentHashMap<>();

    public TranslateResponse translate(TranslateRequest req, String rateLimitKey) {
        String text = req.getText().trim();
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new BusinessException(ErrorCode.TRANSLATE_TOO_LONG);
        }

        if (!checkRateLimit(rateLimitKey)) {
            throw new BusinessException(ErrorCode.TRANSLATE_RATE_LIMIT);
        }

        String sourceLang = req.getSourceLang() != null && !req.getSourceLang().isBlank()
                ? req.getSourceLang().trim().toLowerCase()
                : "auto";
        String targetLang = req.getTargetLang().trim().toLowerCase();

        String cacheKey = buildCacheKey(text, sourceLang, targetLang);

        return cacheRepository.findById(cacheKey)
                .map(c -> TranslateResponse.builder()
                        .translatedText(c.getTranslatedText())
                        .cached(true)
                        .provider(PROVIDER)
                        .build())
                .orElseGet(() -> callAndCache(text, sourceLang, targetLang, cacheKey));
    }

    private String buildCacheKey(String text, String sourceLang, String targetLang) {
        String hash = DigestUtils.md5DigestAsHex(text.getBytes(StandardCharsets.UTF_8));
        return hash + "|" + targetLang + "|" + sourceLang;
    }

    private boolean checkRateLimit(String key) {
        long now = System.currentTimeMillis();
        RateWindow[] next = new RateWindow[1];
        rateMap.compute(key, (k, v) -> {
            if (v == null || now - v.windowStart > WINDOW_MS) {
                next[0] = new RateWindow(now, 1);
                return next[0];
            }
            if (v.count >= rateLimitPerMinute) {
                next[0] = null; // denied
                return v;
            }
            next[0] = new RateWindow(v.windowStart, v.count + 1);
            return next[0];
        });
        return next[0] != null;
    }

    private TranslateResponse callAndCache(String text, String sourceLang, String targetLang, String cacheKey) {
        String prompt = buildTranslatePrompt(text, sourceLang, targetLang);
        try {
            var response = chatModel.call(new Prompt(new UserMessage(prompt)));
            String translated = response.getResult() != null && response.getResult().getOutput() != null
                    ? response.getResult().getOutput().getText()
                    : "";
            translated = translated.trim();

            cacheRepository.save(TranslationCache.of(cacheKey, translated, sourceLang, targetLang));

            return TranslateResponse.builder()
                    .translatedText(translated)
                    .cached(false)
                    .provider(PROVIDER)
                    .build();
        } catch (Exception e) {
            log.warn("Translation API failed", e);
            throw new BusinessException(ErrorCode.TRANSLATE_FAILED);
        }
    }

    private String buildTranslatePrompt(String text, String sourceLang, String targetLang) {
        String targetName = "en".equals(targetLang) ? "English" : "ko".equals(targetLang) ? "Korean" : targetLang;
        String sourcePart = "auto".equals(sourceLang)
                ? " (detect source language if needed)"
                : " from " + sourceLang;
        return String.format(
                "Translate the following text%s into %s. Output only the translation, no explanation or quotes.%n%n%s",
                sourcePart, targetName, text);
    }

    private static class RateWindow {
        final long windowStart;
        final int count;

        RateWindow(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
