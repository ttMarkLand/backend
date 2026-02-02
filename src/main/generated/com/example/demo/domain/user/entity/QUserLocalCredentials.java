package com.example.demo.domain.user.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QUserLocalCredentials is a Querydsl query type for UserLocalCredentials
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QUserLocalCredentials extends EntityPathBase<UserLocalCredentials> {

    private static final long serialVersionUID = 796236116L;

    public static final QUserLocalCredentials userLocalCredentials = new QUserLocalCredentials("userLocalCredentials");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final StringPath email = createString("email");

    public final DateTimePath<java.time.LocalDateTime> email_verified_at = createDateTime("email_verified_at", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath password = createString("password");

    public final DateTimePath<java.time.LocalDateTime> password_updated_at = createDateTime("password_updated_at", java.time.LocalDateTime.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final NumberPath<Long> user_id = createNumber("user_id", Long.class);

    public QUserLocalCredentials(String variable) {
        super(UserLocalCredentials.class, forVariable(variable));
    }

    public QUserLocalCredentials(Path<? extends UserLocalCredentials> path) {
        super(path.getType(), path.getMetadata());
    }

    public QUserLocalCredentials(PathMetadata metadata) {
        super(UserLocalCredentials.class, metadata);
    }

}

