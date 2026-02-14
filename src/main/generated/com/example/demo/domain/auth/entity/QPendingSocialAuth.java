package com.example.demo.domain.auth.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QPendingSocialAuth is a Querydsl query type for PendingSocialAuth
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QPendingSocialAuth extends EntityPathBase<PendingSocialAuth> {

    private static final long serialVersionUID = 997829271L;

    public static final QPendingSocialAuth pendingSocialAuth = new QPendingSocialAuth("pendingSocialAuth");

    public final com.example.demo.base.entity.QBaseTimeEntity _super = new com.example.demo.base.entity.QBaseTimeEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final DateTimePath<java.time.LocalDateTime> expiresAt = createDateTime("expiresAt", java.time.LocalDateTime.class);

    //inherited
    public final NumberPath<Long> id = _super.id;

    public final StringPath imageUrl = createString("imageUrl");

    public final StringPath name = createString("name");

    public final EnumPath<com.example.demo.base.enums.OAuthProvider> provider = createEnum("provider", com.example.demo.base.enums.OAuthProvider.class);

    public final StringPath providerEmail = createString("providerEmail");

    public final StringPath providerUserId = createString("providerUserId");

    public final StringPath tokenHash = createString("tokenHash");

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final DateTimePath<java.time.LocalDateTime> usedAt = createDateTime("usedAt", java.time.LocalDateTime.class);

    public QPendingSocialAuth(String variable) {
        super(PendingSocialAuth.class, forVariable(variable));
    }

    public QPendingSocialAuth(Path<? extends PendingSocialAuth> path) {
        super(path.getType(), path.getMetadata());
    }

    public QPendingSocialAuth(PathMetadata metadata) {
        super(PendingSocialAuth.class, metadata);
    }

}

