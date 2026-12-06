package pl.edu.zut.llmtrener.exceptions;

import com.google.genai.errors.ClientException;
import com.google.genai.errors.ServerException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (var fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @ExceptionHandler({
            UserNotFoundException.class,
            ExerciseNotFoundException.class,
            HealthStatusNotFoundException.class,
            WorkoutDayNotFoundException.class
    })
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler({
            EmailAlreadyExistsException.class,
            ExerciseAlreadyExistsException.class,
            HealthStatusAlreadyExistsException.class,
            WorkoutDayAlreadyExistsException.class,
            PlanDateConflictException.class
    })
    public ResponseEntity<Map<String, String>> handleConflict(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Niepoprawna składnia JSON.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(WrongCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(WrongCredentialsException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler({
            ExerciseTooAdvancedException.class,
            ExerciseEquipmentNotAllowedException.class,
            InvalidWorkoutExerciseException.class,
            FutureWorkoutStatusException.class
    })
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, String>> handleListValidationErrors(HandlerMethodValidationException ex) {
        List<String> messages = new ArrayList<>();
        for (var validationError : ex.getAllErrors()) {
            messages.add(validationError.getDefaultMessage());
        }
        Map<String, String> error = new HashMap<>();
        error.put("error", String.join(", ", messages));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ServerException.class)
    public ResponseEntity<Map<String, String>> handleAiUnavailable(ServerException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Ten model AI jest chwilowo niedostępny. Spróbuj później.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<Map<String, String>> handleAiClientError(ClientException ex) {
        Map<String, String> error = new HashMap<>();
        if (ex.code() == 429) {
            error.put("error", "Przekroczono limit zapytań do modelu AI. Spróbuj później.");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(error);
        }
        error.put("error", "Wystąpił błąd po stronie dostawcy modelu AI. Spróbuj później.");
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }
}
