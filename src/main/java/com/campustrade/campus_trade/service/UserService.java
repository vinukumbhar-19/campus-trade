package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.dto.UserProfileUpdateDto;
import com.campustrade.campus_trade.dto.UserRegistrationDto;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // REGISTER USER
    // =========================================================

    public User register(UserRegistrationDto dto) {

        String name =
                dto.getName() == null
                        ? ""
                        : dto.getName().trim();

        String email =
                dto.getEmail() == null
                        ? ""
                        : dto.getEmail().trim().toLowerCase();

        String password = dto.getPassword();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Name is required."
            );
        }

        if (email.isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);

        // Always store password using BCrypt
        user.setPassword(
                passwordEncoder.encode(password)
        );

        if (user.getRole() == null ||
                user.getRole().isBlank()) {

            user.setRole("USER");
        }

        return userRepository.save(user);
    }

    // =========================================================
    // AUTHENTICATE USER
    // =========================================================

    public User authenticate(
            String email,
            String password) {

        if (email == null ||
                email.isBlank() ||
                password == null ||
                password.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid email or password."
                                )
                        );

        String storedPassword =
                user.getPassword();

        if (storedPassword == null ||
                storedPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        boolean matches;

        // =====================================================
        // BCrypt PASSWORD
        // =====================================================

        if (isBcryptPassword(storedPassword)) {

            matches =
                    passwordEncoder.matches(
                            password,
                            storedPassword
                    );

        }

        // =====================================================
        // OLD PLAIN TEXT PASSWORD
        // =====================================================

        else {

            matches =
                    password.equals(storedPassword);

            /*
             * Automatically convert old passwords
             * to BCrypt after successful login.
             */
            if (matches) {

                user.setPassword(
                        passwordEncoder.encode(password)
                );

                userRepository.save(user);
            }
        }

        if (!matches) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        return user;
    }

    // =========================================================
    // RESET PASSWORD
    // =========================================================

    public void resetPassword(
            String email,
            String newPassword) {

        if (email == null ||
                email.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid email."
            );
        }

        if (newPassword == null ||
                newPassword.length() < 6) {

            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Account not found."
                                )
                        );

        /*
         * IMPORTANT:
         * Password is encoded before saving.
         */
        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);
    }

    // =========================================================
    // UPDATE PROFILE
    // =========================================================

    public User updateProfile(
            Long userId,
            UserProfileUpdateDto dto) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User not found."
                                )
                        );

        String name =
                dto.getName() == null
                        ? ""
                        : dto.getName().trim();

        String email =
                dto.getEmail() == null
                        ? ""
                        : dto.getEmail().trim().toLowerCase();

        if (name.isEmpty()) {

            throw new IllegalArgumentException(
                    "Name is required."
            );
        }

        if (email.isEmpty()) {

            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        // Check email change
        if (!user.getEmail()
                .equalsIgnoreCase(email)) {

            boolean emailAlreadyUsed =
                    userRepository
                            .findByEmail(email)
                            .filter(other ->
                                    !other.getId()
                                            .equals(userId))
                            .isPresent();

            if (emailAlreadyUsed) {

                throw new IllegalArgumentException(
                        "Email is already in use by another account."
                );
            }
        }

        user.setName(name);
        user.setEmail(email);

        /*
         * Password is optional in profile update.
         */
        if (dto.getPassword() != null &&
                !dto.getPassword().isBlank()) {

            if (dto.getPassword().length() < 6) {

                throw new IllegalArgumentException(
                        "Password must contain at least 6 characters."
                );
            }

            user.setPassword(
                    passwordEncoder.encode(
                            dto.getPassword()
                    )
            );
        }

        return userRepository.save(user);
    }

    // =========================================================
    // FIND USER BY ID
    // =========================================================

    public User findById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found."
                        )
                );
    }

    // =========================================================
    // CHECK BCRYPT
    // =========================================================

    private boolean isBcryptPassword(
            String password) {

        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}