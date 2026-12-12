package com.resolveit.resolveitapp.mapper;

import com.resolveit.resolveitapp.dto.UserRequest;
import com.resolveit.resolveitapp.dto.UserResponse;
import com.resolveit.resolveitapp.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // dto -> entity (password is hashed later in the service)
    public User toEntity(UserRequest dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(dto.getPassword());
        return user;
    }

    // entity -> dto
    public UserResponse toDto(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setEnabled(user.isEnabled());
        response.setAvailable(user.isAvailable());
        response.setRole(user.getRole());
        return response;
    }
}
