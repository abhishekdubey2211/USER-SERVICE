package com.nimap.user.dto;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
public class UserParameterDetailsDTO {

	@JsonIgnore
    private Integer userParameterId;

    @Min(value = 1, message = "Parameter ID must be a positive number")
    @NotNull(message = "Parameter ID is required")
    private Integer parameterId;

    @Min(value = 1, message = "Serial number must be a positive number")
    @NotNull(message = "Serial number is required")
    private Integer srNo;

    @NotBlank(message = "Value is required")
    @Size(max = 255, message = "Value must not exceed 255 characters")
    private String value;

    @Size(max = 50, message = "Description must not exceed 50 characters")
    private String description;
    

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
