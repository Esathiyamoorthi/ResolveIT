package com.resolveit.resolveitapp.dto;

import com.resolveit.resolveitapp.enm.Role;

public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private boolean enabled;
    private boolean available;
    private Role role;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
