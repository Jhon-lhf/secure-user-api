package com.jhonatan.secureuserapi.mapper;

import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.model.User;

public class UserMapper {

    private UserMapper() {}

    public static UserResponse toUserResponse(User user) {
        if (user == null) return null;

        return UserResponse
                .builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
