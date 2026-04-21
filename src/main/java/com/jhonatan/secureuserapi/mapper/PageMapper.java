package com.jhonatan.secureuserapi.mapper;

import com.jhonatan.secureuserapi.dto.PageResponse;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.model.User;
import org.springframework.data.domain.Page;

public class PageMapper {

    private PageMapper() {}

    public static PageResponse<UserResponse> toPageResponse(Page<User> usersPage) {
        if (usersPage == null) return null;

        return new PageResponse<>(
                usersPage.getContent().stream().map(UserMapper::toUserResponse).toList(),
                usersPage.getNumber(),
                usersPage.getSize(),
                usersPage.getTotalElements(),
                usersPage.getTotalPages()
        );
    }
}
