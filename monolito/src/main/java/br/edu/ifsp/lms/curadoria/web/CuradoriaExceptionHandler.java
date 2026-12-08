package br.edu.ifsp.lms.curadoria.web;

import br.edu.ifsp.lms.curadoria.exception.*;
import br.edu.ifsp.lms.curadoria.web.dto.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class CuradoriaExceptionHandler {

    @ExceptionHandler(SimuladoCuradoriaNaoEncontradoException.class)
    public ResponseEntity<CuradoriaDummyDtos.CuradoriaErrorResponse> handleNaoEncontrado(
            SimuladoCuradoriaNaoEncontradoException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CuradoriaDummyDtos.CuradoriaErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NAO_ENCONTRADO",
                ex.getMessage(),
                Instant.now()
        ));
    }

    @ExceptionHandler(CuradoriaRegraException.class)
    public ResponseEntity<CuradoriaDummyDtos.CuradoriaErrorResponse> handleRegra(CuradoriaRegraException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new CuradoriaDummyDtos.CuradoriaErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "REGRA_CURADORIA",
                ex.getMessage(),
                Instant.now()
        ));
    }
}
