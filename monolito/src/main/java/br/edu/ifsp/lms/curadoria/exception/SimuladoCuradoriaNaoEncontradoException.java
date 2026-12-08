package br.edu.ifsp.lms.curadoria.exception;

import java.util.UUID;

public class SimuladoCuradoriaNaoEncontradoException extends RuntimeException {

    public SimuladoCuradoriaNaoEncontradoException(UUID simuladoId) {
        super("Simulado não encontrado na curadoria: " + simuladoId);
    }
}
