package com.resolveit.resolveitapp.service;

import com.resolveit.resolveitapp.dto.*;
import com.resolveit.resolveitapp.enm.Role;

import java.util.List;

public interface UserService {

    UserResponse registerUser(UserRequest userRequest);

    LoginResponse loginUser(LoginRequest loginRequest);

    UserResponse updateUserRole(Long userId, RoleUpdateRequest request);

    List<UserResponse> getUsers(Role role);

    UserResponse getMe();
    UserResponse updateProfile(AccountDtos.ProfileUpdateRequest request);
    void changePassword(AccountDtos.PasswordChangeRequest request);
    UserResponse setAvailability(boolean available);
    UserResponse setEnabled(Long id, boolean enabled);
}
