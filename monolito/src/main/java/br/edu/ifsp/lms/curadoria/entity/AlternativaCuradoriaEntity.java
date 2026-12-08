package br.edu.ifsp.lms.curadoria.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "cur_alternativas")
public class AlternativaCuradoriaEntity {

    @Id
    @Column(name = "alternativa_id", nullable = false)
    private UUID id;

    @Column(name = "texto", nullable = false, length = 500)
    private String texto;

    @Column(name = "correta", nullable = false)
    private boolean correta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questao_id", nullable = false)
    private QuestaoCuradoriaEntity questao;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public boolean isCorreta() {
        return correta;
    }

    public void setCorreta(boolean correta) {
        this.correta = correta;
    }

    public QuestaoCuradoriaEntity getQuestao() {
        return questao;
    }

    public void setQuestao(QuestaoCuradoriaEntity questao) {
        this.questao = questao;
    }
}
