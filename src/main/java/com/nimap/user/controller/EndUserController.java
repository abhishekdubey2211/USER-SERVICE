package com.nimap.user.controller;

import com.nimap.user.dto.EndUserDTO;
import com.nimap.user.service.EndUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class EndUserController {

	private final EndUserService endUserService;

	@PostMapping
	public ResponseEntity<EndUserDTO> createUser(@Valid @RequestBody EndUserDTO userDTO) {
		return ResponseEntity.status(HttpStatus.CREATED).body(endUserService.createUser(userDTO));
	}

	@GetMapping
	public ResponseEntity<List<EndUserDTO>> getAllUsers() {
		return ResponseEntity.ok(endUserService.getAllUsers());
	}

	@GetMapping("/{userId}")
	public ResponseEntity<EndUserDTO> getUserById(
			@PathVariable @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$", message = "Invalid UserId format") @Size(max = 36, message = "User ID must not exceed 36 characters") String userId) {
		return ResponseEntity.ok(endUserService.getUserById(userId));
	}

	@PutMapping("/{userId}")
	public ResponseEntity<EndUserDTO> updateUser(
			@PathVariable @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$", message = "Invalid UserId format") @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
			@Valid @RequestBody EndUserDTO userDTO) {
		return ResponseEntity.ok(endUserService.updateUser(userId, userDTO));
	}

	@DeleteMapping("/{userId}")
	public ResponseEntity<Void> deleteUser(
			@PathVariable @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$", message = "Invalid UserId format") @Size(max = 36, message = "User ID must not exceed 36 characters") String userId) {
		return endUserService.deleteUser(userId) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
	}

	@PostMapping("/bulk")
	public ResponseEntity<List<EndUserDTO>> bulkImport(@Valid @RequestBody List<EndUserDTO> userList) {
		return ResponseEntity.ok(endUserService.bulkUserImport(userList));
	}
}
