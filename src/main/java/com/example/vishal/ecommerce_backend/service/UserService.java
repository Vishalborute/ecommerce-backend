package com.example.vishal.ecommerce_backend.service;

import com.example.vishal.ecommerce_backend.dto.*;
import com.example.vishal.ecommerce_backend.entity.User;
import com.example.vishal.ecommerce_backend.enums.Role;
import com.example.vishal.ecommerce_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // <---method to convert User to UserResponse--->
    private UserResponse convert(User user) {

        UserResponse response = new UserResponse();

        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setRole(user.getRole());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }


    // <--- add users --->
    public UserResponse addUser(UserRegistrationRequest userRequest) {
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "email already exists"
            );
        }

        if (userRepository.existsByPhoneNumber(userRequest.getPhoneNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "phone number already in use"
            );
        }

        User user = new User();
        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setPhoneNumber(userRequest.getPhoneNumber());
        user.setRole(Role.Customer);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        return convert(savedUser);
    }

    // <---get user by email --->
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmailAndIsDeletedFalse(email).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "user with not found with email " + email
                )
        );

        return convert(user);
    }


    // <--- get user by id --->
    public UserResponse getUserById(Long id) {
        User user = userRepository.findByUserIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "user not found with id- " + id
                )
        );
        return convert(user);
    }


    // <--- get all the users --->
    public List<UserResponse> fetchAllUser() {
        List<User> userList = userRepository.findAllByIsDeletedFalse();
        List<UserResponse> userResponseList = new ArrayList<>();
        for (User user : userList) {
            userResponseList.add(convert(user));
        }
        return userResponseList;
    }

    // <---update specific field --->
    // if anything fails spring undo the changes and keep the users data as it is without any changes
    @Transactional
    public UserResponse patchUser(UserPatchRequest request, Long id) {

        User user = userRepository.findByUserIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with id: " + id
                )
        );

        // Update name
        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Name cannot be blank"
                );
            }
            user.setName(request.getName().trim());
        }

        // Update email
        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            if (email.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Email cannot be blank"
                );
            }

            if (userRepository.existsByEmailAndUserIdNot(email, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already present"
                );
            }
            user.setEmail(email);
        }

        // Update phone number
        if (request.getPhoneNumber() != null) {
            String phone = request.getPhoneNumber().trim();
            if (phone.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Phone number cannot be blank"
                );
            }

            if (userRepository.existsByPhoneNumberAndUserIdNot(phone, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Phone number already in use"
                );
            }
            user.setPhoneNumber(phone);
        }
        return convert(user);
    }


    @Transactional
    // update user
    public UserResponse updateUser(Long id, UserUpdateRequest registrationRequest) {
        User user = userRepository.findByUserIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "user not found with id " + id
                )
        );
        user.setName(registrationRequest.getName());
        user.setEmail(registrationRequest.getEmail());
        user.setPhoneNumber(registrationRequest.getPhoneNumber());
        return convert(user);
    }

    // update password
    @Transactional
    public void updatePassword(Long id, ChangePasswordRequest request) {
        User user = userRepository.findByUserIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "user not found"
                )
        );

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "password does not match"
            );
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "new password cannot be old password"
            );
        }


        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

    }

    // <== delete user ==>
    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findByUserIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with id: " + id
                ));

        user.setDeleted(true);
        user.setActive(false);
        user.setDeletedAt(LocalDateTime.now());
    }

}
