package com.queuefree.service;

import com.queuefree.dto.request.UpdateUserRequest;
import com.queuefree.dto.response.UserResponse;
import com.queuefree.exception.BookingNotFoundException;
import com.queuefree.model.User;
import com.queuefree.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getProfile(User user) {
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(User user, UpdateUserRequest request) {
        if (request.name() != null) {
            user.setName(request.name().trim());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone().trim());
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateUserRole(UUID userId, User.Role role) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BookingNotFoundException("User not found: " + userId));
        target.setRole(role);
        return UserResponse.from(userRepository.save(target));
    }
}