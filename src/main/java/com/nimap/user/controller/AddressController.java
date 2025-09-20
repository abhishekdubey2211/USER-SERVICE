package com.nimap.user.controller;

import com.nimap.user.dto.AddressDTO;
import com.nimap.user.service.AddressService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/addresses")
@RequiredArgsConstructor
@Validated
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<AddressDTO> createAddress(
            @PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId,
            @Valid @RequestBody AddressDTO addressDTO) {
        return ResponseEntity.ok(addressService.createAddress(userId, addressDTO));
    }

    @GetMapping
    public ResponseEntity<List<AddressDTO>> getAllAddresses(
            @PathVariable @Size(max = 36, message = "User ID must not exceed 36 characters") String userId) {
        return ResponseEntity.ok(addressService.getAllAddresses(userId));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressDTO> getAddressById(
            @PathVariable String userId,
            @PathVariable Long addressId) {
        return addressService.getAddressById(userId, addressId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressDTO> updateAddress(
            @PathVariable String userId,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressDTO addressDTO) {
        return ResponseEntity.ok(addressService.updateAddress(userId, addressId, addressDTO));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable String userId,
            @PathVariable  Long addressId) {
        return addressService.deleteAddress(userId, addressId)
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<AddressDTO>> bulkSave(
            @PathVariable String userId,
            @Valid @RequestBody List<@Valid AddressDTO> addressDTOs) {
        return ResponseEntity.ok(addressService.saveAll(userId, addressDTOs));
    }
}
