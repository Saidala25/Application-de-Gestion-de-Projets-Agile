package com.agile.projectmanager.mapper;

import com.agile.projectmanager.dto.AuthDto;
import com.agile.projectmanager.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public AuthDto.UserResponse toResponse(User u) {
        return new AuthDto.UserResponse(u.getId(), u.getNom(), u.getEmail());
    }
}
