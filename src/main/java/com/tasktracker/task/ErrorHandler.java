package com.tasktracker.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns exceptions into short JSON errors like {"error": "No task with id 5"}
// instead of Spring's default error page
@RestControllerAdvice
public class ErrorHandler
{
    @ExceptionHandler(TaskNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(TaskNotFoundException error)
    {
        return Map.of("error", error.getMessage());
    }

    // Thrown when @Valid fails, e.g. a blank title
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalid(MethodArgumentNotValidException error)
    {
        List<String> messages = new ArrayList<>();
        for (FieldError fieldError : error.getBindingResult().getFieldErrors())
        {
            messages.add(fieldError.getDefaultMessage());
        }
        return Map.of("error", String.join(", ", messages));
    }

    // Thrown when the body isn't valid JSON, or a date is in the wrong format
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadJson(HttpMessageNotReadableException error)
    {
        return Map.of("error", "Request body is not valid JSON (dates should look like 2026-01-31)");
    }
}
