package com.example.userservice.service;

import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserDetailsServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserDetailsServiceImpl(userRepository);
    }

    @Test
    void shouldLoadUserByEmail() {
        User user = new User(
                "John",
                "Doe",
                "john@test.com",
                "hashed-password"
        );

        when(userRepository.findByEmail("john@test.com"))
                .thenReturn(Optional.of(user));

        UserDetails result =
                service.loadUserByUsername("john@test.com");

        assertEquals("john@test.com", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
        assertTrue(result.isEnabled());
    }
}
