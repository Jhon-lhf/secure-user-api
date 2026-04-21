package com.jhonatan.secureuserapi.service.impl;

import com.jhonatan.secureuserapi.dto.PageResponse;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.exception.UserNotFoundException;
import com.jhonatan.secureuserapi.mapper.PageMapper;
import com.jhonatan.secureuserapi.mapper.UserMapper;
import com.jhonatan.secureuserapi.model.User;
import com.jhonatan.secureuserapi.repository.UserRepository;
import com.jhonatan.secureuserapi.security.CustomUserDetails;
import com.jhonatan.secureuserapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse getUserById(Long userId) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        // Fix: removed erroneous userRepository.save(user) — read-only operation
        return UserMapper.toUserResponse(user);
    }

    @Override
    public PageResponse<UserResponse> getUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<User> usersPage = userRepository.findAll(pageable);
        return PageMapper.toPageResponse(usersPage);
    }

    @Override
    public UserResponse getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return UserMapper.toUserResponse(userDetails.getUser());
        }
        throw new UserNotFoundException("Authenticated user not found");
    }
}
