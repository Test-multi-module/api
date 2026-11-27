package net.testproj.auth.controllers.advice;

import net.testproj.auth.exceptions.AccountAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(basePackages = "net.testproj.auth.controllers")
public class AuthAccountConflictExceptionHandler {

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleAccountAlreadyExists(AccountAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "code", AccountAlreadyExistsException.CODE,
                "nextAction", exception.getNextAction(),
                "message", exception.getMessage()));
    }
}
