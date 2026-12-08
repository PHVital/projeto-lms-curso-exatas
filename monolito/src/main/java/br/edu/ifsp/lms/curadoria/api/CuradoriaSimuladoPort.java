package br.edu.ifsp.lms.curadoria.api;

import java.util.UUID;

public interface CuradoriaSimuladoPort {

    GabaritoSimuladoDto obterGabarito(UUID simuladoId);
}
