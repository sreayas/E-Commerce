package com.ey.service;


import java.util.List;

import com.ey.dto.AuthResponse;
import com.ey.dto.LoginRequest;
import com.ey.dto.RegisterRequest;
import com.ey.dto.UserResponse;

public interface UserService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse getUserById(Long userId);
    List<UserResponse> getPendingSellers();
    UserResponse approveSeller(Long sellerId);
	List<UserResponse> getAllUsers();
	UserResponse getCurrentUser();

}
