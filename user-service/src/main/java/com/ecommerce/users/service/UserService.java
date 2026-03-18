package com.ecommerce.users.service;

import java.util.List;

import com.ecommerce.users.dto.AuthRequest;
import com.ecommerce.users.dto.TokenResponse;
import com.ecommerce.users.dto.UserCreateRequest;
import com.ecommerce.users.dto.UserResponse;
import com.ecommerce.users.dto.UserUpdateRequest;

public interface UserService {

    UserResponse create(UserCreateRequest request);

    UserResponse getById(Long id);

    List<UserResponse> getAll();

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);

    TokenResponse authenticate(AuthRequest request);
}
