package com.ecommerce.users.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.users.dto.AuthRequest;
import com.ecommerce.users.dto.UserCreateRequest;
import com.ecommerce.users.dto.UserUpdateRequest;
import com.ecommerce.users.entity.User;
import com.ecommerce.users.exception.DuplicateResourceException;
import com.ecommerce.users.exception.ResourceNotFoundException;
import com.ecommerce.users.exception.UnauthorizedException;
import com.ecommerce.users.repository.UserRepository;
import com.ecommerce.users.service.impl.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, "test-secret-key-1234567890", "user-service", 120);
    }

    @Test
    void shouldCreateUser() {
        UserCreateRequest request = new UserCreateRequest("Ivan Ivanov", "ivan@mail.com", "password");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(Instant.now());
            return user;
        });

        var response = userService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("ivan@mail.com");
    }

    @Test
    void shouldThrowWhenDuplicateEmail() {
        UserCreateRequest request = new UserCreateRequest("Ivan Ivanov", "ivan@mail.com", "password");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void shouldThrowWhenUserNotFoundById() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldUpdateUser() {
        User entity = new User();
        entity.setId(10L);
        entity.setFullName("Old Name");
        entity.setEmail("old@mail.com");
        entity.setPassword("password");
        entity.setCreatedAt(Instant.now());

        UserUpdateRequest request = new UserUpdateRequest("New Name", "new@mail.com");

        when(userRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(userRepository.existsByEmail("new@mail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = userService.update(10L, request);

        assertThat(response.fullName()).isEqualTo("New Name");
        assertThat(response.email()).isEqualTo("new@mail.com");
    }

    @Test
    void shouldAuthenticateAndReturnToken() {
        User entity = new User();
        entity.setId(7L);
        entity.setEmail("user@mail.com");
        entity.setPassword("password");
        entity.setFullName("User Name");
        entity.setCreatedAt(Instant.now());

        when(userRepository.findByEmail("user@mail.com")).thenReturn(Optional.of(entity));

        var token = userService.authenticate(new AuthRequest("user@mail.com", "password"));

        assertThat(token.accessToken()).isNotBlank();
        assertThat(token.tokenType()).isEqualTo("Bearer");
        assertThat(token.expiresInSeconds()).isEqualTo(7200);
    }

    @Test
    void shouldThrowWhenAuthInvalidPassword() {
        User entity = new User();
        entity.setId(7L);
        entity.setEmail("user@mail.com");
        entity.setPassword("password");

        when(userRepository.findByEmail("user@mail.com")).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> userService.authenticate(new AuthRequest("user@mail.com", "wrong")))
                .isInstanceOf(UnauthorizedException.class);
    }
}
