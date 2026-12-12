package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.AccountDtos.*;
import com.resolveit.resolveitapp.dto.UserResponse;
import com.resolveit.resolveitapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** The signed-in user's own account. */
@RestController
public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/resolveit/account/me")
    public UserResponse me() {
        return userService.getMe();
    }

    @PutMapping("/resolveit/account/me")
    public UserResponse updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return userService.updateProfile(request);
    }

    @PatchMapping("/resolveit/account/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(request);
    }

    // agents (and admins) only, matches the /resolveit/agent/** rule
    @PatchMapping("/resolveit/agent/availability")
    public UserResponse availability(@RequestBody AvailabilityRequest request) {
        return userService.setAvailability(request.available());
    }
}
