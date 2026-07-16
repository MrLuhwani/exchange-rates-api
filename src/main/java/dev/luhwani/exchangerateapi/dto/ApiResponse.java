package dev.luhwani.exchangerateapi.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 
 * General shape of all responses from our API
 * @param success
 * @param timeStamp
 * @param data
 * @param errors
 */
public record ApiResponse<T>(
        boolean success,
        Instant timeStamp,
        T data,
        List<Object> errors) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, Instant.now(), data, null);
    }

    public static ApiResponse<Void> failure(List<Object> errors) {
        return new ApiResponse<>(false, Instant.now(), null, errors);
    }

    public static ApiResponse<Void> failure(int statusCode, String message, String path) {
        return failure(List.of(Map.of(
                "statusCode", statusCode,
                "message", message,
                "path", path)));
    }

}
