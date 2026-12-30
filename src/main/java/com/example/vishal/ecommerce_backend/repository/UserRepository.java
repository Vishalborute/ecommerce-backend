package com.example.vishal.ecommerce_backend.repository;

import com.example.vishal.ecommerce_backend.entity.User;
import com.example.vishal.ecommerce_backend.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

//Query Method Derivation. -> derived methods
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {


    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    boolean existsByPhoneNumberAndUserIdNot(String number, Long userId);

    boolean existsByPhoneNumber(String number);

    Optional<User> findByUserIdAndIsDeletedFalse(Long id);

    Optional<User> findByEmailAndIsDeletedFalse(String email);

    Page<User> findAllByIsDeletedFalse(Pageable pageable);

    Page<User> findAllByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);

    Page<User> findAllByRoleAndIsDeletedFalse(Role role, Pageable pageable);

}
