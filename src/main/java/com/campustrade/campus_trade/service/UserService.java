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


    /* =========================================================
       REGISTER USER
    ========================================================== */

    public User register(UserRegistrationDto dto) {

        String name =
                dto.getName() == null
                        ? ""
                        : dto.getName().trim();

        String email =
                dto.getEmail() == null
                        ? ""
                        : dto.getEmail().trim().toLowerCase();

        String password =
                dto.getPassword();


        /*
         * Check duplicate email.
         */
        if (userRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }


        /*
         * Create user.
         */
        User user = new User();

        user.setName(name);

        user.setEmail(email);

        /*
         * Always BCrypt encode newly
         * registered passwords.
         */
        user.setPassword(
                passwordEncoder.encode(password)
        );


        return userRepository.save(user);
    }


    /* =========================================================
       AUTHENTICATE USER
    ========================================================== */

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


        /*
         * Find user.
         */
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


        boolean matches;


        /*
         * BCrypt password.
         */
        if (storedPassword != null &&
                isBcryptPassword(storedPassword)) {

            matches =
                    passwordEncoder.matches(
                            password,
                            storedPassword
                    );

        }

        /*
         * Legacy plain-text password.
         *
         * This allows existing users from an older
         * version of the project to continue logging in.
         *
         * Once they successfully log in, their password
         * is automatically converted to BCrypt.
         */
        else {

            matches =
                    password.equals(storedPassword);

            if (matches) {

                user.setPassword(
                        passwordEncoder.encode(password)
                );

                userRepository.save(user);
            }
        }


        /*
         * Password didn't match.
         */
        if (!matches) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }


        return user;
    }


    /* =========================================================
       UPDATE PROFILE
    ========================================================== */

    public User updateProfile(
            Long userId,
            UserProfileUpdateDto dto) {

        /*
         * Find current user.
         */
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


        /*
         * Check whether email was changed.
         */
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


        /*
         * Update name and email.
         */
        user.setName(name);

        user.setEmail(email);


        /*
         * Password is optional while editing
         * the profile.
         *
         * Blank password = keep old password.
         */
        if (dto.getPassword() != null &&
                !dto.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(
                            dto.getPassword()
                    )
            );
        }


        return userRepository.save(user);
    }


    /* =========================================================
       FIND USER BY ID
    ========================================================== */

    public User findById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found."
                        )
                );
    }


    /* =========================================================
       CHECK BCrypt PASSWORD
    ========================================================== */

    private boolean isBcryptPassword(
            String password) {

        /*
         * BCrypt hashes normally begin with:
         *
         * $2a$
         * $2b$
         * $2y$
         */

        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}