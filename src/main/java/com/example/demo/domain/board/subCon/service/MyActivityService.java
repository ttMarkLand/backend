package com.example.demo.domain.board.subCon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.entity.Comment;
import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.repository.BoardRepository;
import com.example.demo.domain.board.repository.CommentRepository;
import com.example.demo.domain.board.repository.PostRepository;
import com.example.demo.domain.board.subCon.dto.BoardRes;
import com.example.demo.domain.board.subCon.dto.MyActivityRes;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyActivityService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final BoardRepository boardRepository;

    public List<BoardRes> getAllActiveBoards() {
        // BoardRepository에 findByIsActiveTrue() 메서드가 있다고 가정
        return boardRepository.findByIsActiveTrue().stream()
                .map(b -> new BoardRes(
                        b.getId(),
                        b.getBoardCode(),
                        b.getBoardName()
                )).collect(Collectors.toList());
    }


    public Page<MyActivityRes> getMyPosts(Long userId, Long boardId, Pageable pageable) {

        Page<Post> posts = postRepository.findMyPosts(userId, boardId, pageable);

        return posts.map(post -> {
            String boardName = (post.getBoard() != null) ? post.getBoard().getBoardName() : "알 수 없는 게시판";

            return new MyActivityRes(
                    "post_" + post.getId(),
                    "게시글",
                    post.getTitle(),
                    boardName,
                    post.getCreatedAt(),
                    post.getUpdatedAt() != null ? post.getUpdatedAt() : post.getCreatedAt(),
                    "게시",
                    new MyActivityRes.Stats(post.getViewCount(), post.getLikeCount(), post.getCommentCount())
            );
        });
    }

    public Page<MyActivityRes> getMyComments(Long userId, Long boardId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findMyComments(userId, boardId, pageable);

        return comments.map(comment -> {
            // 만약 원본 게시글이 삭제되었다면 방어 로직 적용
            String originalPostTitle = (comment.getPost() != null && comment.getPost().getDeletedAt() == null)
                    ? comment.getPost().getTitle()
                    : "삭제된 게시글입니다.";

            return new MyActivityRes(
                    "comment_" + comment.getCommentId(), // 엔티티 PK명(commentId) 사용
                    "댓글",
                    comment.getContent(),
                    originalPostTitle, // 추출한 원본 게시글 제목 매핑
                    comment.getCreatedAt(),
                    comment.getCreatedAt(), // 댓글은 수정일시가 없으므로 생성일로 대체
                    "게시",
                    new MyActivityRes.Stats(null, null, null) // 댓글은 조회/추천/댓글 통계가 없으므로 null
            );
        });
    }
}
