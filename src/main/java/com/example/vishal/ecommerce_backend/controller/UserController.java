package com.example.vishal.ecommerce_backend.controller;

import com.example.vishal.ecommerce_backend.dto.*;
import com.example.vishal.ecommerce_backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.fetchAllUser());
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
//         build() create actual responseEntity body
//        noContent() is a static method of the ResponseEntity class
//        in Spring that sets the HTTP status code to 204 No Content.
//        It indicates that the request was successfully processed,
//        but there is no data to return in the response body.
    }


}
