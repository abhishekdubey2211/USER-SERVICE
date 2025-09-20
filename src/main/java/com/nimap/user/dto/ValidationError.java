package com.nimap.user.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationError {
    private String field;
    private String errorCode;
    private String message;
}
