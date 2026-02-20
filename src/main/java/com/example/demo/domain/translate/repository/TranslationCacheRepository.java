package com.example.demo.domain.translate.repository;

import com.example.demo.domain.translate.entity.TranslationCache;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationCacheRepository extends JpaRepository<TranslationCache, String> {
}
