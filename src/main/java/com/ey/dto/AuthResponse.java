package com.ey.dto;

import com.ey.enums.Role;

public class AuthResponse {
	private Long id;
	private String email;
	private Role role;
	private String token;

	public AuthResponse(Long id, String email, Role role, String token) {
		this.id = id;
		this.email = email;
		this.role = role;
		this.token = token;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
}
