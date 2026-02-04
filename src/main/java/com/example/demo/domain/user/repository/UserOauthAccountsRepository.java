package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserOauthAccounts;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserOauthAccountsRepository extends JpaRepository<UserOauthAccounts,Long> {
    
    Optional<UserOauthAccounts> findByProviderAndProviderUserId(String provider, String providerUserId);

    boolean existsByUserIdAndProvider(Long userId, String provider);

    Optional<UserOauthAccounts> findByProviderEmail(String providerEmail);

}
