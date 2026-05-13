package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUserEmail(String email);
    boolean existsByUserEmail(String email);
    boolean existsByUserPhone(String phone);
    @Query("""
        SELECT u FROM User u
        WHERE (:keyword IS NULL
            OR LOWER(u.userName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.userEmail) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<User> search(String keyword, Pageable pageable);
}
