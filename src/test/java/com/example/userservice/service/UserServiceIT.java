package com.example.userservice.service;

import com.example.userservice.entity.User;
import com.example.userservice.exception.UserAlreadyExistsException;
import com.example.userservice.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class UserServiceIT {

    @Autowired
    private UserService userService;

    @Test
    void shouldRegisterAndFetchUserFromDatabase() {
        User user = userService.registerUser(
                "John",
                "Doe",
                "service@test.com",
                "password"
        );

        User found = userService.getUserById(user.getId());

        assertThat(found.getEmail()).isEqualTo("service@test.com");
        assertThat(found.isActive()).isTrue();
    }

    @Test
    void shouldFailWhenRegisteringUserWithSameEmail() {
        userService.registerUser(
                "John",
                "Doe",
                "duplicate@test.com",
                "password"
        );

        assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.registerUser(
                        "Jane",
                        "Smith",
                        "duplicate@test.com",
                        "password"
                )
        );
    }

    @Test
    void shouldThrowWhenUserNotFoundInDatabase() {
        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(999L)
        );
    }


}
