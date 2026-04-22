package com.project.safedrive.service;

import com.project.safedrive.model.User;

import java.util.List;

public interface UserService {

    User getUserById(Long id);

    User getUserByEmail(String email);

    List<User> getAllUsers();

    User updateUser(Long id, User userDetails);

    User updateProfile(Long id, String fullName, String phone, String avatarUrl);

    void changePassword(Long userId, String oldPassword, String newPassword);

    void deleteUser(Long id);

    User updateUserStatus(Long id, User.Status status);

    User updateUserRole(Long id, User.Role role);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}