package com.example.demo.domain.board.subCon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.subCon.dto.BoardRes;
import com.example.demo.domain.board.subCon.dto.MyActivityRes;
import com.example.demo.domain.board.subCon.service.MyActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mypage/activities")
public class MyActivityController {

    private final MyActivityService myActivityService;

    @GetMapping("/boards")
    public ResponseEntity<List<BoardRes>> getAllBoards() {
        return ResponseEntity.ok(myActivityService.getAllActiveBoards());
    }

    @GetMapping("/posts")
    public ResponseEntity<Page<MyActivityRes>> getPosts(
            @RequestParam(required = false) Long boardId,
            @AuthenticationPrincipal CustomUserDetails user,
            Pageable pageable
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return ResponseEntity.ok(myActivityService.getMyPosts(user.getId(), boardId, pageable));
    }

    @GetMapping("/comments")
    public ResponseEntity<Page<MyActivityRes>> getComments(
            @RequestParam(required = false) Long boardId,
            @AuthenticationPrincipal CustomUserDetails user,
            Pageable pageable
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return ResponseEntity.ok(myActivityService.getMyComments(user.getId(), boardId, pageable));
    }
}