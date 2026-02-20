package com.example.demo.domain.translate.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QTranslationCache is a Querydsl query type for TranslationCache
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QTranslationCache extends EntityPathBase<TranslationCache> {

    private static final long serialVersionUID = 122648652L;

    public static final QTranslationCache translationCache = new QTranslationCache("translationCache");

    public final StringPath cacheKey = createString("cacheKey");

    public final DateTimePath<java.time.Instant> createdAt = createDateTime("createdAt", java.time.Instant.class);

    public final StringPath sourceLang = createString("sourceLang");

    public final StringPath targetLang = createString("targetLang");

    public final StringPath translatedText = createString("translatedText");

    public QTranslationCache(String variable) {
        super(TranslationCache.class, forVariable(variable));
    }

    public QTranslationCache(Path<? extends TranslationCache> path) {
        super(path.getType(), path.getMetadata());
    }

    public QTranslationCache(PathMetadata metadata) {
        super(TranslationCache.class, metadata);
    }

}

