package com.example.demo.domain.mentoring.repository;

import com.example.demo.domain.mentoring.entity.MentoringCommunityComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MentoringCommunityCommentRepository extends JpaRepository<MentoringCommunityComment, Long> {

    /**
     * 게시글 댓글 전체 조회 (기본: 오래된 순)
     * - 대댓글까지 포함해서 모두 가져온 뒤 서비스에서 트리 구성하거나,
     * - 프론트에서 parentCommentId로 묶어서 렌더링하면 됨.
     */
    List<MentoringCommunityComment> findByCommunityPostIdOrderByCreatedAtAsc(Long communityPostId);

    /**
     * 대댓글만 필요할 때(선택)
     */
    List<MentoringCommunityComment> findByCommunityPostIdAndParentCommentIdOrderByCreatedAtAsc(
            Long communityPostId,
            Long parentCommentId
    );
}
