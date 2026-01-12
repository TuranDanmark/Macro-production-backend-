package com.example.userservice.mapper;

import com.example.userservice.dto.UserResponse;
import com.example.userservice.entity.User;

public class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
