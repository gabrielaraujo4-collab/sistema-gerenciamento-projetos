package com.gestao.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Tarefa {
    private final int id;
    private String titulo;
    private String descricao;
    private LocalDate prazo;
    private StatusTarefa status;
    private Membro responsavel;

    public Tarefa(int id, String titulo, String descricao, LocalDate prazo, Membro responsavel) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prazo = prazo;
        this.responsavel = responsavel;
        this.status = StatusTarefa.PENDENTE;
    }

    public boolean estaAtrasada() {
        return status != StatusTarefa.CONCLUIDA && LocalDate.now().isAfter(prazo);
    }

    public long getDiasAtePrazo() {
        return ChronoUnit.DAYS.between(LocalDate.now(), prazo);
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public LocalDate getPrazo() { return prazo; }
    public StatusTarefa getStatus() { return status; }
    public Membro getResponsavel() { return responsavel; }

    public void setStatus(StatusTarefa status) { this.status = status; }
    public void setPrazo(LocalDate prazo) { this.prazo = prazo; }
}