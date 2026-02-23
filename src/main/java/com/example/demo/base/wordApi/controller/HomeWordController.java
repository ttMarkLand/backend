package com.example.demo.base.wordApi.controller;

import com.example.demo.base.wordApi.dto.WordPackRes;
import com.example.demo.base.wordApi.service.HomeWordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeWordController {

    private final HomeWordService homeWordService;

    @GetMapping("/word-pack")
    public WordPackRes wordPack(@RequestParam(defaultValue = "2") int perLang) {
        return homeWordService.getWordPack(perLang);
    }
}
