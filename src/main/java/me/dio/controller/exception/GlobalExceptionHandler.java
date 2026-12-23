package me.dio.controller.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger logger  = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBusinessException(IllegalArgumentException businessException) {
        return new ResponseEntity<>(businessException.getMessage(), HttpStatus.UNPROCESSABLE_CONTENT);
    }

    // Ex.: texto longo demais ou número repetido em dois cadastros simultâneos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityException(DataIntegrityViolationException dataException) {
        logger.warn("Data rejected by the database.", dataException);
        return new ResponseEntity<>("Invalid or repeated data.", HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<String> handleBadRequestException(Exception badRequestException) {
        return new ResponseEntity<>("Invalid request: check the JSON and the ID.", HttpStatus.BAD_REQUEST);
    }

    // O segundo caso é o de um usuário excluído por outra requisição ao mesmo tempo
    @ExceptionHandler({NoSuchElementException.class, ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<String> handleNotFoundException(Exception notFoundException) {
        return new ResponseEntity<>("Resource ID not found.", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<String> handleUnexpectedException(Throwable unexpectedException) {
        // Erros do próprio Spring já trazem o código certo (ex.: 404 e 405)
        if (unexpectedException instanceof ErrorResponse errorResponse) {
            if (errorResponse.getStatusCode().is5xxServerError()) {
                logger.error("Server error reported by Spring.", unexpectedException);
            }
            return new ResponseEntity<>(errorResponse.getBody().getTitle(), errorResponse.getHeaders(), errorResponse.getStatusCode());
        }
        var message = "Unexpected server error, see the logs.";
        logger.error(message, unexpectedException);
        return new ResponseEntity<>(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
