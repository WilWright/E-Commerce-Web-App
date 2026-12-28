package com.wilwright.authentication.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.exception.InvalidUserVerificationException;
import com.wilwright.authentication.exception.UserNotFoundException;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.model.AuthToken.RevocationReason;
import com.wilwright.authentication.model.User.Role;
import com.wilwright.authentication.repository.UserRepository;
import com.wilwright.authentication.security.user.AuthUserDetails;
import com.wilwright.authentication.utils.HashUtils;

import jakarta.persistence.EntityExistsException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    public static final String VERIFICATION_CODE_QUERY_NAME  = "code";
    public static final String VERIFICATION_TOKEN_QUERY_NAME = "token";

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    private final AuthTokenService authTokenService;
    private final EmailService emailService;

    private final UserRepository userRepository;

    public User findUserById(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    public UserDetails login(String email, String password) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password);
        Authentication authentication = authenticationManager.authenticate(token);
        return (UserDetails)authentication.getPrincipal();
    }

    public UserDetails register(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new EntityExistsException();
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.USER);
        userRepository.save(user);

        return new AuthUserDetails(user);
    }

    public UserDetails registerOwner(String email, String password, String secretKey) {
        if (userRepository.existsByRole(Role.OWNER)) {
            throw new EntityExistsException();
        }

        if (userRepository.existsByEmail(email)) {
            throw new EntityExistsException();
        }

        if (secretKey != EnvironmentConfig.getRegisterOwnerSecretKey()) {
            throw new RuntimeException("Invalid secret key");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.OWNER);
        userRepository.save(user);

        return new AuthUserDetails(user);
    }
    
    public void sendUserVerification(User user) {
        if (user.isVerified()) {
            emailService.sendEmail(user.getEmail(), "You're already verified!", 
            "You requested email verification, but your account is already verified!");

            return;
        }

        String verificationCode = String.format("%06d", random.nextInt(1000000));
        String verificationToken = authTokenService.getNewToken();

        user.setVerificationCodeHash (HashUtils.hash(verificationCode ));
        user.setVerificationTokenHash(HashUtils.hash(verificationToken));
        user.setVerificationTokenExpiresAt(Instant.now().plusSeconds(EnvironmentConfig.getUserVerificationTokenExpireTime()));
        userRepository.save(user);

        String verificationUri = emailService.getEmailUrl(
            Routes.VERIFY_USER, VERIFICATION_TOKEN_QUERY_NAME, verificationToken);

        emailService.sendEmail(user.getEmail(), "Verify your email", verificationCode + "\n" + verificationUri);
    }

    public void verifyUserByCode(String verificationCode) {
        String codeHash = HashUtils.hash(verificationCode);
        User user = userRepository.findByVerificationCodeHash(codeHash)
            .orElseThrow(() -> new UserNotFoundException("From verification code"));

        if (user.isVerified()) {
            return;
        }

        if (user.getVerificationTokenExpiresAt().isBefore(Instant.now())) {
            throw new InvalidUserVerificationException("Expired");
        }
        
        if (user.getVerificationCodeHash().equals(codeHash) == false) {
            resetUserVerification(user);
            throw new InvalidUserVerificationException("Wrong code");
        }
        
        completeUserVerification(user);
    }

    public void verifyUserByToken(String verificationToken) {
        String tokenHash = HashUtils.hash(verificationToken);
        User user = userRepository.findByVerificationTokenHash(tokenHash)
            .orElseThrow(() -> new UserNotFoundException("From verification token"));

        if (user.isVerified()) {
            return;
        }

        if (user.getVerificationTokenExpiresAt().isBefore(Instant.now())) {
            throw new InvalidUserVerificationException("Expired");
        }
        
        if (user.getVerificationTokenHash().equals(tokenHash) == false) {
            resetUserVerification(user);
            throw new InvalidUserVerificationException("Invalid token");
        }
        
        completeUserVerification(user);
    }

    public void setUserRole(User user, Role role) throws UserNotFoundException {
        user.setRole(role);
        userRepository.save(user);
    }

    public void changeEmail(User user, String newEmail) {
        String oldEmail = user.getEmail();

        user.setEmail(newEmail);
        userRepository.save(user);

        resetUserVerification(user);

        emailService.sendEmail(oldEmail, "Email Changed",
            String.format("Your email was changed from %s to %s", oldEmail, newEmail));

        emailService.sendEmail(newEmail, "Email Changed",
            String.format("Your email was changed from %s to %s", oldEmail, newEmail));
    }

    public void changePassword(User user, String oldPassword, String newPassword) {
        login(user.getEmail(), oldPassword);

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        emailService.sendEmail(user.getEmail(), "Password Changed",
            "Your password was changed");
    }

    public void revokeAllSessions(User user, RevocationReason reason) {
        for (Session session : user.getSessions()) {
            authTokenService.revokeAllBySessionId(session.getId(), reason);
        }
    }

    private void completeUserVerification(User user) {
        user.setVerified(true);
        userRepository.save(user);

        emailService.sendEmail(user.getEmail(), "Email verified!", "Thank you");
    }

    private void resetUserVerification(User user) {
        user.setVerificationCodeHash(null);
        user.setVerificationTokenHash(null);
        user.setVerificationTokenExpiresAt(null);
        user.setVerified(false);
        userRepository.save(user);
    }
}
