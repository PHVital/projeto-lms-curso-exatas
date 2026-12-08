package br.edu.ifsp.lms.curadoria.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "cur_simulados")
public class SimuladoCuradoriaEntity {

    @Id
    @Column(name = "simulado_id", nullable = false)
    private UUID id;

    @Column(name = "disciplina_id", nullable = false)
    private UUID disciplinaId;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "nota_maxima", nullable = false, precision = 6, scale = 2)
    private BigDecimal notaMaxima;

    @Column(name = "nota_corte", nullable = false, precision = 6, scale = 2)
    private BigDecimal notaCorte;

    @Column(name = "janela_inicio")
    private Instant janelaInicio;

    @Column(name = "janela_fim")
    private Instant janelaFim;

    @OneToMany(mappedBy = "simulado", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<QuestaoCuradoriaEntity> questoes = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(UUID disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public BigDecimal getNotaMaxima() {
        return notaMaxima;
    }

    public void setNotaMaxima(BigDecimal notaMaxima) {
        this.notaMaxima = notaMaxima;
    }

    public BigDecimal getNotaCorte() {
        return notaCorte;
    }

    public void setNotaCorte(BigDecimal notaCorte) {
        this.notaCorte = notaCorte;
    }

    public Instant getJanelaInicio() {
        return janelaInicio;
    }

    public void setJanelaInicio(Instant janelaInicio) {
        this.janelaInicio = janelaInicio;
    }

    public Instant getJanelaFim() {
        return janelaFim;
    }

    public void setJanelaFim(Instant janelaFim) {
        this.janelaFim = janelaFim;
    }

    public List<QuestaoCuradoriaEntity> getQuestoes() {
        return questoes;
    }

    public void adicionarQuestao(QuestaoCuradoriaEntity questao) {
        questao.setSimulado(this);
        this.questoes.add(questao);
    }
}
