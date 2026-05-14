package com.shopnest.service;

import com.shopnest.dao.UserDAO;
import com.shopnest.models.User;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public boolean register(User user) {

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (user.getPassword() == null || user.getPassword().length() < 4) {
            throw new IllegalArgumentException("Weak password");
        }

        user.setRole("USER");

        return userDAO.register(user);
    }

    public User login(String email, String password) {
        return userDAO.loginUser(email, password);
    }
}