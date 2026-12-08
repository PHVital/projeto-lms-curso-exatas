package br.edu.ifsp.lms.gestaoacademica.api;

import java.util.UUID;

public interface GestaoAcademicaPort {

    boolean disciplinaExiste(UUID disciplinaId);

    boolean alunoMatriculado(UUID alunoId, UUID disciplinaId);
}
