package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.*;
import com.example.vishal.ecommerce_backend.enums.Role;
import com.example.vishal.ecommerce_backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> addUser(@Valid @RequestBody UserRegistrationRequest registrationRequest) {
        UserResponse response = userService.addUser(registrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {

        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("email")
    public ResponseEntity<UserResponse> getUserByEmail(
            @RequestParam
            @NotBlank
            @Email
            String email) {
        UserResponse response = userService.getUserByEmail(email);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserResponse>> findByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(
                userService.findByName(name, page, size, sortBy, direction)
        );
    }

    @GetMapping("/filter/role")
    public ResponseEntity<Page<UserResponse>> getUserByRole(
            @RequestParam Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(userService.findByRole(role, page, size));
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<UserResponse>> filterUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                userService.filterUsers(
                        name, role, active,
                        page, size, sortBy, direction
                )
        );
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> fetchAllUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                userService.fetchAllUser(page, size, sortBy, direction)
        );
    }

    @PatchMapping("{id}")
    public ResponseEntity<UserResponse> patchUser(@PathVariable Long id, @RequestBody UserPatchRequest patchRequest) {
        UserResponse response = userService.patchUser(patchRequest, id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable Long id,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        userService.updatePassword(id, request);
        return ResponseEntity.noContent().build();

    }

    @PutMapping("{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   @Valid
                                                   @RequestBody UserUpdateRequest registrationRequest) {
        UserResponse response = userService.updateUser(id, registrationRequest);

        return ResponseEntity.ok(response);
    }


    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }


}
