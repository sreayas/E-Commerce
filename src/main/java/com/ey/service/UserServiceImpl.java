package com.ey.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ey.dto.AuthResponse;
import com.ey.dto.LoginRequest;
import com.ey.dto.RegisterRequest;
import com.ey.dto.UserResponse;
import com.ey.entity.User;
import com.ey.enums.Role;
import com.ey.enums.Status;
import com.ey.exception.UserNotFoundException;
import com.ey.repository.UserRepository;
import com.ey.security.AuthUtil;
import com.ey.security.CustomUserDetails;
import com.ey.security.JwtUtil;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
    private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@Autowired
	private AuthenticationManager authenticationManager;

    @Override
    public UserResponse register(RegisterRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword())); 
        user.setRole(request.getRole());

        if ((request.getRole() == Role.BUYER) || (request.getRole() == Role.ADMIN)) {
            user.setStatus(Status.APPROVED);
        } else {
            user.setStatus(Status.PENDING);
        }

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public AuthResponse login(LoginRequest request) {

    	Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return new AuthResponse(user.getId(), user.getEmail(), user.getRole(), token);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return toResponse(user);
    }
    
    @Override
	public List<UserResponse> getPendingSellers() {
		List<User> pendingSellers = userRepository.findByStatus(Status.PENDING)
				.orElseThrow(() -> new RuntimeException("No pending sellers"));
    	return pendingSellers.stream().map(this::toResponse).collect(Collectors.toList());
	}

	@Override
	public UserResponse approveSeller(Long sellerId) {
		User user = userRepository.findById(sellerId)
	            .orElseThrow(() -> new RuntimeException("Seller not found"));

	    if (user.getRole() != Role.SELLER) {
	        throw new RuntimeException("User is not a seller");
	    }
	    user.setStatus(Status.APPROVED);
	    User updated = userRepository.save(user);
	    return toResponse(updated);
	}
	
	@Override
	public List<UserResponse> getAllUsers() {
		List<User> users = userRepository.findAll();
		return users.stream().map(this::toResponse).collect(Collectors.toList());
	}
	
    private UserResponse toResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        return dto;
    }

	@Override
	public UserResponse getCurrentUser() {
		User currentUser = userRepository.findById(AuthUtil.getCurrentUserId())
				.orElseThrow(() -> new UserNotFoundException("User not found"));
		return toResponse(currentUser);
	}

	

}
