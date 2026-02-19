package com.example.demo.domain.board.subCon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentCreateReq(
        @NotBlank(message = "댓글 내용을 입력해주세요.")
        @Size(max = 1000, message = "댓글 내용은 1000자를 넘을 수 없습니다.")
        String content,

        // 최상위 댓글일 경우 null, 대댓글일 경우 부모 댓글의 ID를 담습니다.
        Long parentCommentId
) {
}