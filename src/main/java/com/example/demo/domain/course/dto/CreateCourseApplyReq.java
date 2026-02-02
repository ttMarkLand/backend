package com.example.demo.domain.course.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonDeserialize(builder = CreateCourseApplyReq.CreateCourseApplyReqBuilder.class)
public class CreateCourseApplyReq {

    @NotNull
    private Long userId;

    @NotNull @Valid
    private Course course;

    @NotNull @Valid
    private Request request;

    @NotNull @Valid
    private Attachments attachments;

    @NotNull @Valid
    private List<Chapter> chapters;

    @JsonPOJOBuilder(withPrefix = "")
    public static class CreateCourseApplyReqBuilder {}

    // ===== nested =====

    @Getter
    @Builder
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @JsonDeserialize(builder = Course.CourseBuilder.class)
    public static class Course {
        @NotBlank private String courseName;
        @NotBlank private String languageCode;
        @NotNull  private Long price;
        @NotBlank private String description;

        @JsonPOJOBuilder(withPrefix = "")
        public static class CourseBuilder {}
    }

    @Getter
    @Builder
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @JsonDeserialize(builder = Request.RequestBuilder.class)
    public static class Request {
        @NotNull  private Long price;
        @NotBlank private String description;

        @JsonPOJOBuilder(withPrefix = "")
        public static class RequestBuilder {}
    }

    @Getter
    @Builder
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @JsonDeserialize(builder = Attachments.AttachmentsBuilder.class)
    public static class Attachments {
        private Long thumbnailStagingId;
        private Long introVideoStagingId;

        // (스크린샷에 존재) 전체 컨텐츠 stagingId 목록
        @NotNull
        private List<Long> contentStagingIds;

        @JsonPOJOBuilder(withPrefix = "")
        public static class AttachmentsBuilder {}
    }

    @Getter
    @Builder
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @JsonDeserialize(builder = Chapter.ChapterBuilder.class)
    public static class Chapter {

        @NotNull
        private Integer order;

        @NotBlank
        private String title;

        // 챕터별 컨텐츠 stagingId 목록
        @NotEmpty
        private List<Long> contentStagingIds;

        @JsonPOJOBuilder(withPrefix = "")
        public static class ChapterBuilder {}
    }
}
