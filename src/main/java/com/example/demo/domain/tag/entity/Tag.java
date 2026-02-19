package com.example.demo.domain.tag.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString
@Entity
@Table(
        name = "tag",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_tag_tag_key", columnNames = {"tag_key"})
        }
)
/* 게시글 태그 */
@AttributeOverride(name = "id", column = @Column(name = "tag_id"))
public class Tag {
//    변수명	        내용	                                 규격	            제약조건
//    tag_id	    태그ID	                             BIGINT	            PK, AUTO_INCREMENT
//    name	        사용자가 볼 태그명                      VARCHAR(50)	    NOT NULL
//                  ex) MySQL
//    tag_key	    서버가 정규화한 검색/중복 방지용 키워드     VARCHAR(60)	    NOT NULL UNIQUE
//                  ex) mysql
//    created_at	생성일	                             DATETIME	        NOT NULL DEFAULT  CURRENT_TIMESTAMP

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long tagId;

    // name VARCHAR(50) NOT NULL
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    // tag_key VARCHAR(60) NOT NULL UNIQUE
    // unique=true는 @Table의 uniqueConstraints로 대체되었으므로 여기선 생략 가능
    @Column(name = "tag_key", nullable = false, length = 60)
    private String tagKey;

    // created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    @CreationTimestamp // INSERT 시 Hibernate가 시간 자동 주입
    @Column(name = "created_at", nullable = false, updatable = false)
    @ColumnDefault("CURRENT_TIMESTAMP") // DDL 생성 시 DEFAULT 문구 추가
    private LocalDateTime createdAt;

    public static Tag create(String name, String tagKey) {
        Tag t = new Tag();     // ✅ 클래스 내부라 protected 접근 가능
        t.setName(name);
        t.setTagKey(tagKey);
        return t;
    }

}
