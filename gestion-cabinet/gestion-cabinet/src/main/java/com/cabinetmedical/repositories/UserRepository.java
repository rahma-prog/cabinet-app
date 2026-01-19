package com.cabinetmedical.repositories;

import com.cabinetmedical.entities.User;
import com.cabinetmedical.enums.Role;
import com.cabinetmedical.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);
    List<User> findByRoleAndStatus(Role role, Status status);
}