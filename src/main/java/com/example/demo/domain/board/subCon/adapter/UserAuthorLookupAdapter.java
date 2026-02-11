package com.example.demo.domain.board.subCon.adapter;

import com.example.demo.domain.board.subCon.AuthorLookupPort;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserAuthorLookupAdapter implements AuthorLookupPort {

    private final UserRepository userRepository;

    @Override
    public Optional<String> findDisplayNameById(Long userId) {
        if (userId == null) return Optional.empty();
        return userRepository.findById(userId)
                .filter(u -> u.getDeletedAt() == null)
                .map(User::getNickname);
    }
}
