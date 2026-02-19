package com.example.demo.domain.board.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Repository
public class PostAttCommandRepository {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void insertTemp(
            Long attachmentId,
            String originalName,
            String storageProvider,
            String s3Key,
            String contentType,
            Long fileSize,
            String checksum,
            LocalDateTime createdAt,
            String fileUrl,
            boolean isImage
    ) {
        em.createNativeQuery("""
            insert into post_attachment
            (attachment_id, original_name, storage_provider, s3_key, content_type, file_size, checksum, created_at,
             post_id, file_url, is_image, sort_order, is_temp)
            values
            (:id, :original, :provider, :s3, :ct, :size, :checksum, :created,
             null, :fileUrl, :isImage, 0, 1)
        """)
                .setParameter("id", attachmentId)
                .setParameter("original", originalName)
                .setParameter("provider", storageProvider)
                .setParameter("s3", s3Key)
                .setParameter("ct", contentType)
                .setParameter("size", fileSize)
                .setParameter("checksum", checksum == null ? "" : checksum)
                .setParameter("created", createdAt)
                .setParameter("fileUrl", fileUrl)
                .setParameter("isImage", isImage ? 1 : 0)
                .executeUpdate();
    }

    @Transactional
    public int finalizeToPost(
            Long attachmentId,
            Long postId,
            String uploadS3Key,
            String checksum,
            boolean isImage,
            int sortOrder
    ) {
        return em.createNativeQuery("""
            update post_attachment
               set post_id   = :postId,
                   s3_key    = :s3,
                   checksum  = :checksum,
                   is_image  = :isImage,
                   sort_order= :sortOrder,
                   is_temp   = 0
             where attachment_id = :id
        """)
                .setParameter("postId", postId)
                .setParameter("s3", uploadS3Key)
                .setParameter("checksum", checksum == null ? "" : checksum)
                .setParameter("isImage", isImage ? 1 : 0)
                .setParameter("sortOrder", sortOrder)
                .setParameter("id", attachmentId)
                .executeUpdate();
    }

    @Transactional
    public void deleteById(Long attachmentId) {
        em.createNativeQuery("delete from post_attachment where attachment_id = :id")
                .setParameter("id", attachmentId)
                .executeUpdate();
    }
}