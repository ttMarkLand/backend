package com.example.demo.domain.board.post;

import java.util.Optional;

public interface AuthorLookupPort {
    Optional<String> findDisplayNameById(Long userId);
}
