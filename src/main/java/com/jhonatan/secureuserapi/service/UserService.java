package com.jhonatan.secureuserapi.service;

import com.jhonatan.secureuserapi.dto.PageResponse;
import com.jhonatan.secureuserapi.dto.UserResponse;

public interface UserService {

    UserResponse getUserById(Long userId);

    PageResponse<UserResponse> getUsers(int page, int size);

    UserResponse getCurrentUser();

}
