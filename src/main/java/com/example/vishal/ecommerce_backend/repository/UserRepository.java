package com.example.vishal.ecommerce_backend.repository;

import com.example.vishal.ecommerce_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

//Query Method Derivation. -> derived methods
public interface UserRepository extends JpaRepository<User, Long> { // JpaRepository<User, Long> first use entity, and then it's id datatype

    // this is used to check weather email is already present or not
    boolean existsByEmail(String email);

    // this is used to get the user if exists by email
    // Optional<>, you should pass the type of object that your repository method returns.
    // here the method returns User
    // we can also pass Integer, String depending upon the use case
    Optional<User> findByEmail(String email);

    //it checks whether an email already exists in the database for a user other than the given ID.
    boolean existsByEmailAndUserIdNot(String email, Long userId);

    boolean existsByPhoneNumberAndUserIdNot(String number, Long userId);

    boolean existsByPhoneNumber(String number);

    Optional<User> findByUserIdAndIsDeletedFalse(Long id);

    List<User> findAllByIsDeletedFalse();

    Optional<User> findByEmailAndIsDeletedFalse(String email);

}
