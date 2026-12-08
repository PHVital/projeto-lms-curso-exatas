package br.edu.ifsp.lms.curadoria.repository;

import br.edu.ifsp.lms.curadoria.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SimuladoCuradoriaRepository extends JpaRepository<SimuladoCuradoriaEntity, UUID> {
}
