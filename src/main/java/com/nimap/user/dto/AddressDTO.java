package com.nimap.user.dto;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.nimap.user.model.AddressType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressDTO {

    private Long addressId;

    @NotBlank(message = "Address Line 1 is required")
    @Size(max = 100, message = "Address Line 1 must not exceed 100 characters")
    private String addressLine1;

    @Size(max = 100, message = "Address Line 2 must not exceed 100 characters")
    private String addressLine2;

    @Size(max = 100, message = "Landmark must not exceed 100 characters")
    private String landmark;

    @Size(max = 50, message = "Village must not exceed 50 characters")
    private String village;

    @NotBlank(message = "City is required")
    @Size(max = 50, message = "City must not exceed 50 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 50, message = "State must not exceed 50 characters")
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 50, message = "Country must not exceed 50 characters")
    private String country;

    @NotBlank(message = "Postal code is required")
    @Size(max = 15, message = "Postal code must not exceed 15 characters")
    private String postalCode;

    @Pattern(
    	    regexp = "^(?i)(HOME|WORK|BILLING|SHIPPING|TEMPORARY|PERMANENT|OFFICE|OTHER)$",
    	    message = "Address type must be one of: HOME, WORK, BILLING, SHIPPING, TEMPORARY, PERMANENT, OFFICE, OTHER"
    	)
    	@NotBlank(message = "Address type is required")
    	private String addressType;

    private boolean isPrimary;
    

    private static final Validator validator;

    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    public static List<ValidationError> validate(EndUserDTO dto) {
        Set<ConstraintViolation<EndUserDTO>> violations = validator.validate(dto);

        return violations.stream().map(violation -> {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            return new ValidationError(field, "VALIDATION_ERROR", message);
        }).collect(Collectors.toList());
    }
}
