package com.ims.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * Handles custom exceptions and returns appropriate HTTP responses or redirects to error pages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException - redirect to 404 page.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleResourceNotFound(ResourceNotFoundException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    /**
     * Handle InsufficientStockException - redirect to error page with message.
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ModelAndView handleInsufficientStock(InsufficientStockException ex) {
        ModelAndView mav = new ModelAndView("error/400");
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    /**
     * Handle DuplicateResourceException - redirect to error page with message.
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ModelAndView handleDuplicateResource(DuplicateResourceException ex) {
        ModelAndView mav = new ModelAndView("error/400");
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    /**
     * Handle validation errors.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ModelAndView handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        ModelAndView mav = new ModelAndView("error/400");
        mav.addObject("errorMessage", "Validation failed");
        mav.addObject("validationErrors", errors);
        return mav;
    }

    /**
     * Handle data integrity violations (e.g., duplicate keys).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        ModelAndView mav = new ModelAndView("error/400");
        mav.addObject("errorMessage", "Data integrity violation: " + ex.getMostSpecificCause().getMessage());
        return mav;
    }

    /**
     * Handle access denied - redirect to 403 page.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException ex) {
        ModelAndView mav = new ModelAndView("error/403");
        mav.addObject("errorMessage", "You do not have permission to access this resource");
        return mav;
    }

    /**
     * Handle bad credentials - return to login with error.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ModelAndView handleBadCredentials(BadCredentialsException ex) {
        ModelAndView mav = new ModelAndView("auth/login");
        mav.addObject("errorMessage", "Invalid username or password");
        return mav;
    }

    /**
     * Handle generic exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex) {
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorMessage", "An unexpected error occurred: " + ex.getMessage());
        return mav;
    }
}
