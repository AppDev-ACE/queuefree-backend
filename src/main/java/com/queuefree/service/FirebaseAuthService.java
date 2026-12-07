package com.queuefree.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.queuefree.model.User;
import com.queuefree.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FirebaseAuthService {

    private final UserRepository userRepository;

    public FirebaseToken verifyToken(String idToken) {
        try {
            return FirebaseAuth.getInstance().verifyIdToken(idToken);
        } catch (Exception e) {
            log.warn("Firebase token verification failed: {}", e.getMessage());
            throw new RuntimeException("Invalid Firebase token", e);
        }
    }

    @Transactional
    public User getOrCreateUser(FirebaseToken token) {
        boolean hasAdminClaim = Boolean.TRUE.equals(token.getClaims().get("admin"));

        return userRepository.findByFirebaseUid(token.getUid())
                .map(existing -> {
                    boolean changed = false;
                    if (existing.getName() == null && token.getName() != null) {
                        existing.setName(token.getName());
                        changed = true;
                    }
                    String phoneClaim = (String) token.getClaims().get("phone_number");
                    if (existing.getPhone() == null && phoneClaim != null) {
                        existing.setPhone(phoneClaim);
                        changed = true;
                    }
                    if (hasAdminClaim && existing.getRole() != User.Role.ADMIN) {
                        existing.setRole(User.Role.ADMIN);
                        changed = true;
                    }
                    return changed ? userRepository.save(existing) : existing;
                })
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .firebaseUid(token.getUid())
                            .name(token.getName())
                            .phone((String) token.getClaims().get("phone_number"))
                            .role(hasAdminClaim ? User.Role.ADMIN : User.Role.USER)
                            .build();
                    return userRepository.save(newUser);
                });
    }
}