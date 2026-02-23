package com.example.demo.domain.board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

public class BoardDtos {

    public record BoardStatusItemRes(
            String statusCode,
            String label,
            Integer sortOrder,
            Boolean isFilterable,
            Boolean isDefault
    ) {}

    public record BoardStatusesRes(
            String boardCode,
            List<BoardStatusItemRes> statuses
    ) {}

    public record PopularTagItemRes(
            Long tagId,
            String name,
            String tagKey,
            Long count
    ) {}

    public record PopularTagsRes(
            String boardCode,
            LocalDate weekStart,
            LocalDate weekEnd,
            List<PopularTagItemRes> tags
    ) {}

    public record PostCreateReq(
            @NotBlank String title,
            @NotBlank String content,
            List<String> tags,
            List<Long> attachmentIds,
            String statusCode // optional (보통 null -> default)
    ) {}

    public record PostUpdateReq(
            @NotBlank String title,
            @NotBlank String content,
            List<String> tags,
            List<Long> attachmentIds
    ) {}

    public record PostStatusUpdateReq(
            @NotBlank String statusCode
    ) {}

    public record PostListItemRes(
            Long postId,
            String title,
            Long authorId,
            String authorNickname,
            String statusCode,
            LocalDateTime createdAt,
            Integer viewCount,
            Integer likeCount,
            Integer commentCount,
            Integer answerCount
    ) {}

    public record TagRes(
            Long tagId,
            String name,
            String tagKey
    ) {}

    public record AttachmentRes(
            Long attachmentId,
            String originalName,
            String fileUrl,
            Boolean isImage,
            Integer sortOrder,
            String contentType
    ) {}

    public record PostDetailRes(
            Long postId,
            String boardCode,
            String statusCode,
            Long authorId,
            String authorNickname,
            String title,
            String content,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer viewCount,
            Integer likeCount,
            Integer commentCount,
            Integer answerCount,
            Long acceptedCommentId,
            List<TagRes> tags,
            List<AttachmentRes> attachments
    ) {}

    public record CommentCreateReq(
            @NotBlank String content,
            Long parentCommentId,
            Boolean isAnswer // QNA에서만 의미
    ) {}

    public record CommentUpdateReq(
            @NotBlank String content
    ) {}

    public record CommentItemRes(
            Long commentId,
            Long authorId,
            String authorNickname,
            Long parentCommentId,
            String content,
            Boolean isAnswer,
            LocalDateTime createdAt,
            LocalDateTime deletedAt
    ) {}
}