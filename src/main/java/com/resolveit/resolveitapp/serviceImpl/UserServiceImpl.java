package com.resolveit.resolveitapp.serviceImpl;

import com.resolveit.resolveitapp.dto.*;
import com.resolveit.resolveitapp.dto.AccountDtos.*;
import com.resolveit.resolveitapp.entity.User;
import com.resolveit.resolveitapp.exception.EmailAlreadyExistsException;
import com.resolveit.resolveitapp.exception.InvalidCredentialsException;
import com.resolveit.resolveitapp.exception.TicketNotFoundException;
import com.resolveit.resolveitapp.mapper.UserMapper;
import com.resolveit.resolveitapp.repository.UserRepository;
import com.resolveit.resolveitapp.security.JwtService;
import com.resolveit.resolveitapp.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.resolveit.resolveitapp.enm.Role;

import java.util.Comparator;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           UserMapper userMapper,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
    }

    @Override
    public UserResponse registerUser(UserRequest userRequest) {

        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = userMapper.toEntity(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        // role defaults to EMPLOYEE in the entity

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public LoginResponse loginUser(LoginRequest loginRequest) {

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!user.isEnabled()
                || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new LoginResponse("Login successful", token);
    }

    private User current() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMe() {
        return userMapper.toDto(current());
    }

    @Override
    @Transactional
    public UserResponse updateProfile(ProfileUpdateRequest r) {
        User u = current();
        u.setFullName(r.fullName().trim());
        u.setPhone(r.phone().trim());
        return userMapper.toDto(userRepository.save(u));
    }

    @Override
    @Transactional
    public void changePassword(PasswordChangeRequest r) {
        User u = current();
        if (!passwordEncoder.matches(r.currentPassword(), u.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (r.currentPassword().equals(r.newPassword())) {
            throw new IllegalArgumentException("New password must be different from the current one");
        }
        u.setPassword(passwordEncoder.encode(r.newPassword()));
        userRepository.save(u);
    }

    @Override
    @Transactional
    public UserResponse setAvailability(boolean available) {
        User u = current();
        u.setAvailable(available);
        return userMapper.toDto(userRepository.save(u));
    }

    @Override
    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException("User not found"));
        if (u.getEmail().equals(current().getEmail())) {
            throw new IllegalArgumentException("You cannot disable your own account");
        }
        u.setEnabled(enabled);
        return userMapper.toDto(userRepository.save(u));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(Role role) {
        List<User> users = (role == null) ? userRepository.findAll() : userRepository.findByRole(role);
        return users.stream()
                .sorted(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER))
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, RoleUpdateRequest request) {

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new TicketNotFoundException("User not found"));

        if (user.getEmail().equals(currentEmail)) {
            throw new IllegalArgumentException("You cannot change your own role");
        }

        user.setRole(request.getRole());
        return userMapper.toDto(userRepository.save(user));
    }
}
