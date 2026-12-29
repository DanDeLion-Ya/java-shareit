package ru.practicum.shareit.exception;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import ru.practicum.shareit.user.UserService;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

public class ErrorHandlerTest {
    private final ErrorHandler errorHandler = new ErrorHandler();

    @Test
    void handleNotFound_shouldReturn404() {
        ResponseEntity<ErrorResponse> response =
                errorHandler.handleNotFound(new NotFoundException("Вещь не найдена"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("NOT_FOUND");
        assertThat(response.getBody().message()).isEqualTo("Вещь не найдена");
    }

    @Test
    void testHandleBadRequest_shouldReturn400() {
        ResponseEntity<ErrorResponse> response =
                errorHandler.handleBadRequest(new BadRequestException("Некорректный запрос"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("BAD_REQUEST");
    }

    @Test
    void testHandleConflict_shouldReturn409() {
        ResponseEntity<ErrorResponse> response =
                errorHandler.handleConflict(new ConflictException("Конфликт состояния ресурса"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("CONFLICT");
    }

    @Test
    void testHandleForbidden_shouldReturn403() {
        ResponseEntity<ErrorResponse> response =
                errorHandler.handleForbidden(new ForbiddenException("Нет доступа"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("FORBIDDEN");
    }

    @Test
    void handleMethodArgumentNotValid_shouldReturn400() throws Exception {
        Method method = UserService.class.getMethod("findById", Long.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                parameter, new BeanPropertyBindingResult(new Object(), "userDto"));

        ResponseEntity<ErrorResponse> response =
                errorHandler.handleMethodArgumentNotValid(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("BAD_REQUEST");
    }
}
