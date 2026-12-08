package br.edu.ifsp.lms.gestaoacademica.service;

import br.edu.ifsp.lms.gestaoacademica.api.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GestaoAcademicaDummyAdapter implements GestaoAcademicaPort {

    @Override
    public boolean disciplinaExiste(UUID disciplinaId) {
        return disciplinaId != null;
    }

    @Override
    public boolean alunoMatriculado(UUID alunoId, UUID disciplinaId) {
        return alunoId != null && disciplinaId != null;
    }
}
