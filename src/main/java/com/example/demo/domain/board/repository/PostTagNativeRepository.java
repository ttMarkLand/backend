package com.example.demo.domain.board.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class PostTagNativeRepository {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void deleteByPostId(Long postId) {
        em.createNativeQuery("delete from post_tag where post_id = :postId")
                .setParameter("postId", postId)
                .executeUpdate();
    }

    @Transactional
    public void insert(Long postId, Long tagId) {
        em.createNativeQuery("insert into post_tag (post_id, tag_id) values (:postId, :tagId)")
                .setParameter("postId", postId)
                .setParameter("tagId", tagId)
                .executeUpdate();
    }

    @SuppressWarnings("unchecked")
    public List<Long> findTagIdsByPostId(Long postId) {
        return em.createNativeQuery("select tag_id from post_tag where post_id = :postId")
                .setParameter("postId", postId)
                .getResultList();
    }
}