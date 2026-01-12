package com.example.userservice.service;

import com.example.userservice.entity.User;
import com.example.userservice.exception.UserAlreadyExistsException;
import com.example.userservice.exception.UserNotFoundException;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        // given
        when(userRepository.existsByEmail("test@mail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(passwordEncoder.encode("password"))
                .thenReturn("hashed-password");

        // when
        User user = userService.registerUser(
                "John",
                "Doe",
                "test@mail.com",
                "password"
        );

        // then
        assertNotNull(user);
        assertEquals("test@mail.com", user.getEmail());
        assertEquals("hashed-password", user.getPassword());

        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // given
        when(userRepository.existsByEmail("test@mail.com"))
                .thenReturn(true);

        // when / then
        assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.registerUser(
                        "John",
                        "Doe",
                        "test@mail.com",
                        "password"
                )
        );

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldReturnUserById() {
        // given
        User user = new User("John", "Doe", "test@mail.com", "password");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // when
        User result = userService.getUserById(1L);

        // then
        assertNotNull(result);
        assertEquals("test@mail.com", result.getEmail());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // given
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // when / then
        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(99L)
        );
    }

    @Test
    void shouldDeactivateUser() {
        // given
        User user = new User("John", "Doe", "test@mail.com", "password");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // when
        userService.deactivateUser(1L);

        // then
        assertFalse(user.isActive());
    }

}
