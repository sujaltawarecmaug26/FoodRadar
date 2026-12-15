package com.cdac.service;

import com.cdac.dto.RegisterRequest;

public interface AccountService {
	// Register a new FoodRadar user.
	void register(RegisterRequest request);
}
