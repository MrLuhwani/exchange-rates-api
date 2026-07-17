package dev.luhwani.exchangerateapi.dto;

import java.time.Instant;
import java.util.Map;

/**
 * 
 * General shape of all responses from our API
 * @param data for successful API response
 * @param errors for failed api responses
 */
public record ApiResponse<T>(
        boolean success,
        Instant timeStamp,
        T data,
        Map<String, Object> errors) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(true, Instant.now(), data, null);
    }

    public static ApiResponse<Void> failure(Map<String, Object> errors) {
        return new ApiResponse<>(false, Instant.now(), null, errors);
    }

    public static ApiResponse<Void> failure(int statusCode, String message, String path) {
        return failure(Map.of(
                "statusCode", statusCode,
                "message", message,
                "path", path));
    }

}
