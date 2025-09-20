package com.nimap.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EndUserDTO {

	private String userId;
	
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    @Size(max = 50, message = "Middle name must not exceed 50 characters")
    private String middleName;

    @NotBlank(message = "Username is required")
    @Size(max = 50, message = "Username must not exceed 50 characters")
    private String username;

    @NotBlank(message = "User type is required")
    @Size(max = 30, message = "User type must not exceed 30 characters")
    @Pattern(
    	    regexp = "^(?i)(ADMIN|CUSTOMER|USER|VENDOR|SELLER|SUPPORT|GUEST|SUPER_ADMIN)$",
    	    message = "User type must be one of: ADMIN, CUSTOMER, USER, VENDOR, SELLER, SUPPORT, GUEST, SUPER_ADMIN"
    	)
    private String userType;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Contact number is required")
    @Pattern(
        regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$",
        message = "Contact must be a valid 10-digit number, with optional country code"
    )
    @Size(min = 10, max = 15, message = "Contact must be between 10 and 15 digits")
    private String contact;

    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,20}$",
        message = "Password must be 8–20 characters long, include uppercase, lowercase, digit, and special character"
    )
    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
    private String password;
    
    @NotNull(message = "Gender should not be null")
    @NotBlank(message = "Gender is required")
    @Pattern(
        regexp = "^(?i)(MALE|FEMALE|OTHER|TRANSGENDER)$",
        message = "Gender must be one of: MALE, FEMALE, TRANSGENDER, OTHER"
    )
    private String gender;

    @NotNull(message = "Profile image URL should not be null")
    @NotBlank(message = "Profile image URL is required")
    @Size(max = 255, message = "Profile image URL must not exceed 255 characters")
    @URL(message = "Profile image must be a valid URL")
    @Pattern(
    	    regexp = "^.*\\.(jpg|jpeg|png|gif)$",
    	    message = "Profile image must be a JPG, JPEG, PNG, or GIF file"
    	)
    private String profileImage;

    @Pattern(
        regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$",
        message = "Alternate contact must be a valid 10-digit number with optional country code"
    )
    @Size(max = 15, message = "Alternate contact must not exceed 15 characters")
    private String alternateContact;

    @Email(message = "Alternate email must be valid")
    @Size(max = 100, message = "Alternate email must not exceed 100 characters")
    private String alternateEmail;

    @Size(max = 50, message = "Nationality must not exceed 50 characters")
    private String nationality;

    @Size(max = 80, message = "Occupation must not exceed 80 characters")
    private String occupation;

    @Size(max = 80, message = "Designation must not exceed 80 characters")
    private String designation;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Valid
    private List<AddressDTO> address;

    @Valid
    private List<UserParameterDetailsDTO> userParameterDetails;
    
    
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
