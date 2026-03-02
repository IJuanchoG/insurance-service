package com.davi.insurance.insurance_service.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.servlet.http.HttpServletRequest;

class GlobalExceptionHandlerTest {

        private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

        private HttpServletRequest request;

        @BeforeEach
        void setup() {
                request = mock(HttpServletRequest.class);
                when(request.getRequestURI()).thenReturn("/test-uri");
        }

        // ================= BusinessException =================

        @Test
        void deberiaManejarBusinessException() {

                BusinessException ex = new BusinessException("Error negocio");

                ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex, request);

                assertThat(response.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST);

                assertThat(response.getBody().message())
                                .isEqualTo("Error negocio");

                assertThat(response.getBody().path())
                                .isEqualTo("/test-uri");
        }

        // ================= ResourceNotFound =================

        @Test
        void deberiaManejarNotFound() {

                ResourceNotFoundException ex = new ResourceNotFoundException("No existe");

                ResponseEntity<ErrorResponse> response = handler.handleNotFound(ex, request);

                assertThat(response.getStatusCode())
                                .isEqualTo(HttpStatus.NOT_FOUND);

                assertThat(response.getBody().message())
                                .isEqualTo("No existe");
        }

        // ================= Catch-all =================

        @Test
        void deberiaManejarExcepcionGeneral() {

                Exception ex = new Exception("Error interno");

                ResponseEntity<ErrorResponse> response = handler.handleGeneral(ex, request);

                assertThat(response.getStatusCode())
                                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

                assertThat(response.getBody().message())
                                .isEqualTo("Error interno");
        }

        @Test
        void deberiaManejarErroresDeValidacion() {

                BindingResult bindingResult = mock(BindingResult.class);
                FieldError fieldError = new FieldError("obj", "nombre", "es obligatorio");

                when(bindingResult.getFieldErrors())
                                .thenReturn(List.of(fieldError));

                MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

                ResponseEntity<ErrorResponse> response = handler.handleValidation(ex, request);

                assertThat(response.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST);

                assertThat(response.getBody().message())
                                .contains("nombre: es obligatorio");
        }
}