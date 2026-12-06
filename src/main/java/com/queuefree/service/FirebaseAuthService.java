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
        return userRepository.findByFirebaseUid(token.getUid())
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .firebaseUid(token.getUid())
                            .name(token.getName())
                            .phone((String) token.getClaims().get("phone_number"))
                            .build();
                    return userRepository.save(newUser);
                });
    }
}
