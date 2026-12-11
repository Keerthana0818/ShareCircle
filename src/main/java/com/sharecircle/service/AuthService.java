package com.sharecircle.service;

import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.User;
import com.sharecircle.util.PasswordUtil;
import com.sharecircle.util.ValidationUtil;

/**
 * Handles user registration, authentication, profile updates, and password changes.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public ActionResult<User> register(String fullName, String email, String password, String confirmPassword,
                                       String phone, String location, String community) {
        if (!ValidationUtil.isWithinLength(fullName, 2, 100)) {
            return ActionResult.fail("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return ActionResult.fail("Please enter a valid email address.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return ActionResult.fail("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            return ActionResult.fail("Password and confirmation password do not match.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return ActionResult.fail("Please enter a valid phone number (7 to 15 digits).");
        }
        if (!ValidationUtil.isWithinLength(location, 2, 120)) {
            return ActionResult.fail("Location must be between 2 and 120 characters.");
        }
        if (!ValidationUtil.isWithinLength(community, 2, 120)) {
            return ActionResult.fail("Community or locality must be between 2 and 120 characters.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.emailExists(normalizedEmail)) {
            return ActionResult.fail("An account with this email address already exists.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setPhone(phone.trim());
        user.setLocation(location.trim());
        user.setCommunity(community.trim());
        user.setRole("USER");
        user.setStatus("ACTIVE");

        userDAO.createUser(user);
        return ActionResult.ok("Registration successful! You can now log in to ShareCircle.", user);
    }

    public ActionResult<User> authenticate(String email, String password, boolean adminOnly) {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            return ActionResult.fail("Email and password are required.");
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            return ActionResult.fail("Invalid email or password.");
        }
        if (!user.isActive()) {
            return ActionResult.fail("Your account has been suspended by an administrator.");
        }
        if (adminOnly && !user.isAdmin()) {
            return ActionResult.fail("This login option is reserved for ShareCircle administrators.");
        }
        return ActionResult.ok("Welcome back, " + user.getFullName() + "!", user);
    }

    public ActionResult<User> updateProfile(User currentUser, String fullName, String phone,
                                            String location, String community) {
        if (!ValidationUtil.isWithinLength(fullName, 2, 100)) {
            return ActionResult.fail("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return ActionResult.fail("Please enter a valid phone number.");
        }
        if (!ValidationUtil.isWithinLength(location, 2, 120)) {
            return ActionResult.fail("Location must be between 2 and 120 characters.");
        }
        if (!ValidationUtil.isWithinLength(community, 2, 120)) {
            return ActionResult.fail("Community/locality must be between 2 and 120 characters.");
        }

        currentUser.setFullName(fullName.trim());
        currentUser.setPhone(phone.trim());
        currentUser.setLocation(location.trim());
        currentUser.setCommunity(community.trim());
        userDAO.updateProfile(currentUser);
        return ActionResult.ok("Profile updated successfully.", userDAO.findById(currentUser.getUserId()));
    }

    public ActionResult<Void> changePassword(User currentUser, String currentPassword,
                                             String newPassword, String confirmPassword) {
        if (ValidationUtil.isBlank(currentPassword) || !PasswordUtil.verifyPassword(currentPassword, currentUser.getPasswordHash())) {
            return ActionResult.fail("Current password is incorrect.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            return ActionResult.fail("New password must be at least 6 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            return ActionResult.fail("New password and confirmation do not match.");
        }
        userDAO.updatePasswordHash(currentUser.getUserId(), PasswordUtil.hashPassword(newPassword));
        return ActionResult.ok("Password updated successfully.");
    }
}
