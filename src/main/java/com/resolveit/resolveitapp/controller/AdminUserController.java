package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.RoleUpdateRequest;
import com.resolveit.resolveitapp.dto.UserResponse;
import com.resolveit.resolveitapp.service.UserService;
import com.resolveit.resolveitapp.dto.AccountDtos.EnabledRequest;
import com.resolveit.resolveitapp.enm.Role;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin endpoints: /resolveit/admin/users */
@RestController
@RequestMapping("/resolveit/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/{id}/enabled")
    public UserResponse setEnabled(@PathVariable Long id, @Valid @RequestBody EnabledRequest request) {
        return userService.setEnabled(id, request.enabled());
    }

    /** GET /resolveit/admin/users or ?role=AGENT */
    @GetMapping
    public List<UserResponse> listUsers(@RequestParam(name = "role", required = false) Role role) {
        return userService.getUsers(role);
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody RoleUpdateRequest request) {
        return userService.updateUserRole(id, request);
    }
}
