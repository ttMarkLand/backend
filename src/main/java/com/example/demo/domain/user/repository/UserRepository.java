package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByNickname(String nickname);

    boolean existsByNickname(String nickname);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(@NotBlank(message = "아이디는 필수입니다.") String email);

    Optional<User> findByProviderAndProviderUserId(String s, String providerUserId);
}
