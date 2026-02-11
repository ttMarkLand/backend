package com.example.demo.domain.board.subCon;

import java.util.Optional;

public interface AuthorLookupPort {
    Optional<String> findDisplayNameById(Long userId);
}
