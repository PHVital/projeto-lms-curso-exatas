package br.edu.ifsp.lms.curadoria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "cur_questoes")
public class QuestaoCuradoriaEntity {

    @Id
    @Column(name = "questao_id", nullable = false)
    private UUID id;

    @Column(name = "enunciado", nullable = false, columnDefinition = "TEXT")
    private String enunciado;

    @Column(name = "peso", nullable = false, precision = 6, scale = 2)
    private BigDecimal peso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulado_id", nullable = false)
    private SimuladoCuradoriaEntity simulado;

    @ElementCollection
    @CollectionTable(name = "cur_questao_tags", joinColumns = @JoinColumn(name = "questao_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "questao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<AlternativaCuradoriaEntity> alternativas = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public BigDecimal getPeso() {
        return peso;
    }

    public void setPeso(BigDecimal peso) {
        this.peso = peso;
    }

    public SimuladoCuradoriaEntity getSimulado() {
        return simulado;
    }

    public void setSimulado(SimuladoCuradoriaEntity simulado) {
        this.simulado = simulado;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    public List<AlternativaCuradoriaEntity> getAlternativas() {
        return alternativas;
    }

    public void adicionarAlternativa(AlternativaCuradoriaEntity alternativa) {
        alternativa.setQuestao(this);
        this.alternativas.add(alternativa);
    }
}
