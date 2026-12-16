package com.example.employees.api;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Maps errors to the response format used by the original FastAPI service:
 * {@code {"detail": "..."}} for 404 and {@code {"detail": [{"loc", "msg", "type"}]}} for 422.
 */
@RestControllerAdvice(assignableTypes = EmployeeController.class)
public class ApiExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(EmployeeNotFoundException ex) {
        return Map.of("detail", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, List<ValidationError>> handleInvalidBody(MethodArgumentNotValidException ex) {
        List<ValidationError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ValidationError(
                        List.of("body", error.getField()),
                        error.getDefaultMessage(),
                        error.getCode()))
                .toList();
        return Map.of("detail", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, List<ValidationError>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof MismatchedInputException mismatch && !mismatch.getPath().isEmpty()) {
            List<String> loc = new ArrayList<>(List.of("body"));
            mismatch.getPath().forEach(ref -> loc.add(
                    ref.getFieldName() != null ? ref.getFieldName() : String.valueOf(ref.getIndex())));
            return Map.of("detail", List.of(new ValidationError(loc, "Invalid value type", "type_mismatch")));
        }
        return Map.of("detail", List.of(
                new ValidationError(List.of("body"), "Invalid or missing JSON body", "json_invalid")));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, List<ValidationError>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return Map.of("detail", List.of(
                new ValidationError(List.of("path", ex.getName()), "Invalid value", "type_mismatch")));
    }

    public record ValidationError(List<String> loc, String msg, String type) {
    }
}
