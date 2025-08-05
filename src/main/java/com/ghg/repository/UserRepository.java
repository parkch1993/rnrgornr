// 빠른 중복 검사
package com.ghg.repository;

import com.ghg.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUserId(String userId);
    boolean existsByNickname(String nickname);
    Optional<User> findByUserId(String userId);
    Optional<User> findByNickname(String nickname);
}
