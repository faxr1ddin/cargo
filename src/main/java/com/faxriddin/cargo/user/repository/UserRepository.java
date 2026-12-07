package com.faxriddin.cargo.user.repository;

import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    Page<User> findByRole(Role role, Pageable pageable);

    @Query("""
                select count(w) > 0 from User u join u.warehouses w where u.id = :userId and w.id = :warehouseId
            """)
    boolean isManagerOfWarehouse(@Param("userId") Long userId, @Param("warehouseId") Long warehouseId);
}