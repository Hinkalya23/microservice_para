package com.ecommerce.users.service.impl;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.ecommerce.users.dto.AuthRequest;
import com.ecommerce.users.dto.TokenResponse;
import com.ecommerce.users.dto.UserCreateRequest;
import com.ecommerce.users.dto.UserResponse;
import com.ecommerce.users.dto.UserUpdateRequest;
import com.ecommerce.users.entity.User;
import com.ecommerce.users.exception.DuplicateResourceException;
import com.ecommerce.users.exception.ResourceNotFoundException;
import com.ecommerce.users.exception.UnauthorizedException;
import com.ecommerce.users.repository.UserRepository;
import com.ecommerce.users.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final String jwtSecret;
    private final String jwtIssuer;
    private final long jwtExpirationMinutes;

    public UserServiceImpl(
            UserRepository userRepository,
            @Value("${security.jwt.secret}") String jwtSecret,
            @Value("${security.jwt.issuer:user-service}") String jwtIssuer,
            @Value("${security.jwt.expiration-minutes:120}") long jwtExpirationMinutes) {
        this.userRepository = userRepository;
        this.jwtSecret = jwtSecret;
        this.jwtIssuer = jwtIssuer;
        this.jwtExpirationMinutes = jwtExpirationMinutes;
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        log.info("Creating user with email={}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPassword(request.password());
        user.setCreatedAt(Instant.now());

        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        log.info("Fetching user id={}", id);
        return toResponse(getEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        log.info("Fetching all users");
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        log.info("Updating user id={}", id);
        User user = getEntityById(id);

        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in use by another user");
        }

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        return toResponse(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting user id={}", id);
        User user = getEntityById(id);
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse authenticate(AuthRequest request) {
        log.info("Authenticating user email={}", request.email());

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!user.getPassword().equals(request.password())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(jwtExpirationMinutes * 60);

        String token = JWT.create()
                .withIssuer(jwtIssuer)
                .withSubject(user.getEmail())
                .withClaim("userId", user.getId())
                .withIssuedAt(now)
                .withExpiresAt(expiration)
                .sign(Algorithm.HMAC256(jwtSecret));

        return new TokenResponse(token, "Bearer", jwtExpirationMinutes * 60);
    }

    private User getEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id=" + id + " not found"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getCreatedAt());
    }
}
