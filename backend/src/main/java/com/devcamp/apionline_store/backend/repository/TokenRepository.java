package com.devcamp.apionline_store.backend.repository;

import com.devcamp.apionline_store.backend.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenAndRevokedFalse(String token);

    boolean existsByTokenAndRevokedFalseAndTokenExpDateAfter(String token, LocalDateTime now);

    @Modifying
    @Query("update Token t set t.revoked = true where t.token = :token")
    int revokeByToken(@Param("token") String token);

    long deleteByTokenExpDateBefore(LocalDateTime time);
}
