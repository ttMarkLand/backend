-- 기계번역 캐시: 키 = hash(text) + targetLang + sourceLang (Redis 없을 때 DB 사용)
CREATE TABLE translation_cache (
    cache_key VARCHAR(128) NOT NULL PRIMARY KEY COMMENT 'hash(text)+targetLang+sourceLang',
    translated_text TEXT NOT NULL,
    source_lang VARCHAR(10) NULL,
    target_lang VARCHAR(10) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE INDEX idx_translation_cache_created_at ON translation_cache (created_at);
