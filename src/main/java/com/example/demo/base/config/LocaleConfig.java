package com.example.demo.base.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 서버 메시지 i18n: Locale 결정 규칙 X-Locale(권장) → Accept-Language → 기본 ko
 * 프론트와 동일하게 ko, en, ja, zh-Hans, es, fr, de, pt-BR 지원.
 */
@Configuration
public class LocaleConfig {

    private static final String HEADER_X_LOCALE = "X-Locale";
    /** 프론트엔드 NEXT_LOCALE과 동일한 코드 (소문자·하이픈 정규화 후 비교) */
    private static final List<String> SUPPORTED = Arrays.asList(
            "ko", "en", "ja", "zh-hans", "es", "fr", "de", "pt-br"
    );
    private static final Locale DEFAULT_LOCALE = Locale.KOREAN;

    @Bean
    public LocaleResolver localeResolver() {
        return new AcceptHeaderLocaleResolver() {
            @Override
            public Locale resolveLocale(HttpServletRequest request) {
                String xLocale = request.getHeader(HEADER_X_LOCALE);
                if (StringUtils.hasText(xLocale)) {
                    String tag = xLocale.split(",")[0].trim().replace("_", "-");
                    String normalized = tag.toLowerCase();
                    if (SUPPORTED.contains(normalized)) {
                        return Locale.forLanguageTag(tag);
                    }
                }
                Locale accept = request.getLocale();
                if (accept != null) {
                    String acceptNorm = accept.getLanguage().toLowerCase();
                    if (SUPPORTED.contains(acceptNorm) || "zh".equals(acceptNorm) || "pt".equals(acceptNorm)) {
                        return accept;
                    }
                }
                return DEFAULT_LOCALE;
            }
        };
    }

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();
        ms.setBasename("classpath:messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setDefaultLocale(DEFAULT_LOCALE);
        ms.setFallbackToSystemLocale(false);
        return ms;
    }
}
