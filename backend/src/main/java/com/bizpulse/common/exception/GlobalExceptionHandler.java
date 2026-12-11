package com.bizpulse.common.exception;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(EmailAlreadyExistsException.class)
        public ResponseEntity<ProblemDetail> handleEmailAlreadyExists(
                        EmailAlreadyExistsException exception) {

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.CONFLICT,
                                exception.getMessage());

                problem.setTitle("Email already registered");
                problem.setProperty("code", "EMAIL_ALREADY_EXISTS");

                return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ProblemDetail> handleBadCredentials(
                        BadCredentialsException exception) {

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password");

                problem.setTitle("Authentication failed");
                problem.setProperty("code", "INVALID_CREDENTIALS");

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ProblemDetail> handleValidationErrors(
                        MethodArgumentNotValidException exception) {

                Map<String, String> errors = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .collect(Collectors.toMap(
                                                error -> error.getField(),
                                                error -> error.getDefaultMessage(),
                                                (firstError, secondError) -> firstError));

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST,
                                "One or more fields contain invalid values");

                problem.setTitle("Validation failed");
                problem.setProperty("code", "VALIDATION_ERROR");
                problem.setProperty("errors", errors);

                return ResponseEntity.badRequest().body(problem);
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleResourceNotFound(
                        ResourceNotFoundException exception) {

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.NOT_FOUND,
                                exception.getMessage());

                problem.setTitle("Resource not found");
                problem.setProperty("code", "RESOURCE_NOT_FOUND");

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ProblemDetail> handleIllegalArgument(
                        IllegalArgumentException exception) {

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST,
                                exception.getMessage());

                problem.setTitle("Invalid request");
                problem.setProperty("code", "INVALID_REQUEST");

                return ResponseEntity.badRequest().body(problem);
        }

        @ExceptionHandler(MembershipAlreadyExistsException.class)
        public ResponseEntity<ProblemDetail> handleMembershipAlreadyExists(
                        MembershipAlreadyExistsException exception) {

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.CONFLICT,
                                exception.getMessage());

                problem.setTitle("Membership already exists");
                problem.setProperty("code", "MEMBERSHIP_ALREADY_EXISTS");

                return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }
}