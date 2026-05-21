package com.rag.server.service;

import com.rag.server.model.entity.User;

public interface UserService {
    User register(String username, String password, String email);
    User getCurrentUser();
    void changePassword(String oldPassword, String newPassword);
}
