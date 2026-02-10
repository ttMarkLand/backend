package com.example.demo.domain.user.service;

import com.example.demo.domain.board.post.AuthorLookupPort;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserAuthorAdapter implements AuthorLookupPort {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findDisplayNameById(Long userId) {
        // UserRepository를 통해 사용자를 찾고, 닉네임을 반환합니다.
        return userRepository.findById(userId)
                .map(User::getNickname);
    }
}
