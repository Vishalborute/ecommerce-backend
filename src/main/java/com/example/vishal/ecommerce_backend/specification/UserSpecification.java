package com.example.vishal.ecommerce_backend.specification;

import com.example.vishal.ecommerce_backend.entity.User;
import com.example.vishal.ecommerce_backend.enums.Role;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    // Filter by role
    public static Specification<User> hasRole(Role role) {
        return (root, query, cb) -> {

            if (role == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get("role"), role);
        };
    }

    // Filter by name
    public static Specification<User> hasName(String name) {
        return (root, query, cb) -> {

            if (name == null || name.isBlank()) {
                return cb.conjunction();
            }

            return cb.like(
                    cb.lower(root.get("name")),
                    "%" + name.trim().toLowerCase() + "%"
            );
        };
    }

    // Filter by active status
    public static Specification<User> hasActiveStatus(Boolean active) {
        return (root, query, cb) -> {

            if (active == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get("isActive"), active);
        };
    }

    // Exclude soft-deleted users
    public static Specification<User> isNotDeleted() {
        return (root, query, cb) -> {
            return cb.isFalse(root.get("isDeleted"));
        };
    }
}