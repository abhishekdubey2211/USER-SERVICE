package com.nimap.user.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StandardResponse<T> {

    private int status;
    private String statusdescription;
    private String message;
    private String timestamp;
    private String path;
    private List<T> data;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor with all fields
    public StandardResponse(int status, String message, List<T> data, String path) {
        this.status = status;
        this.statusdescription = getStatusDescription(status);
        this.message = message;
        this.timestamp = FORMATTER.format(LocalDateTime.now());
        this.data = data;
        this.path = path;
    }

    // Minimal constructor
    public StandardResponse(int status, List<T> data) {
        this.status = status;
        this.statusdescription = getStatusDescription(status);
        this.timestamp = FORMATTER.format(LocalDateTime.now());
        this.data = data;
    }
    
    private String getStatusDescription(int status) {
        switch (status) {
            case 200: return "SUCCESS";
            case 201: return "CREATED";
            case 202: return "ACCEPTED";
            case 204: return "NO CONTENT"; 
            case 400: return "BAD REQUEST";
            case 401: return "UNAUTHORIZED";
            case 403: return "FORBIDDEN";
            case 404: return "NOT FOUND"; 
            case 405: return "METHOD NOT ALLOWED";
            case 409: return "CONFLICT";
            case 415: return "UNSUPPORTED MEDIA TYPE";
            case 419: return "PAGE EXPIRED"; 
            case 422: return "UNPROCESSABLE ENTITY";
            case 429: return "TOO MANY REQUESTS";
            case 500: return "INTERNAL SERVER ERROR";
            case 502: return "BAD GATEWAY";
            case 503: return "SERVICE UNAVAILABLE";
            case 504: return "GATEWAY TIMEOUT";
            default: return "FAIL";
        }
    }

}
