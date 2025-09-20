package com.nimap.user.controller;

import com.nimap.user.dto.UserParameterDetailsDTO;
import com.nimap.user.service.UserParameterDetailsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/parameters")
@RequiredArgsConstructor
@Validated
public class UserParameterDetailsController {

    private final UserParameterDetailsService parameterService;

    @PostMapping
    public ResponseEntity<UserParameterDetailsDTO> create(
            @PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @Valid @RequestBody UserParameterDetailsDTO dto) {
        return ResponseEntity.ok(parameterService.create(userId, dto));
    }

    @GetMapping
    public ResponseEntity<List<UserParameterDetailsDTO>> getAll(
            @PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId) {
        return ResponseEntity.ok(parameterService.getAll(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserParameterDetailsDTO> getById(
            @PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @PathVariable Integer id) {
        return parameterService.getById(userId, id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserParameterDetailsDTO> update(
    		@PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @PathVariable Integer id,
            @Valid @RequestBody UserParameterDetailsDTO dto) {
        return ResponseEntity.ok(parameterService.update(userId, id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
    		@PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @PathVariable Integer id) {
        return parameterService.delete(userId, id)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<UserParameterDetailsDTO>> bulkSave(
    		@PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @Valid @RequestBody List<@Valid UserParameterDetailsDTO> dtoList) {
        return ResponseEntity.ok(parameterService.saveAll(userId, dtoList));
    }
}
