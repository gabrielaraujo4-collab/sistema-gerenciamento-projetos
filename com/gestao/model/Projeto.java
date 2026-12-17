package com.gestao.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Projeto {
    private final int id;
    private String nome;
    private String descricao;
    private final LocalDate dataInicio;
    private LocalDate dataFimPrevista;
    private Equipe equipe;
    private final List<Tarefa> tarefas = new ArrayList<>();

    public Projeto(int id, String nome, String descricao, LocalDate dataFimPrevista, Equipe equipe) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = LocalDate.now();
        this.dataFimPrevista = dataFimPrevista;
        this.equipe = equipe;
    }

    public void adicionarTarefa(Tarefa tarefa) {
        tarefas.add(tarefa);
    }

    public Optional<Tarefa> buscarTarefaPorId(int tarefaId) {
        return tarefas.stream()
                .filter(t -> t.getId() == tarefaId)
                .findFirst();
    }

    public double calcularProgressoPercentual() {
        if (tarefas.isEmpty()) {
            return 0.0;
        }
        long concluidas = tarefas.stream()
                .filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA)
                .count();
        return (concluidas * 100.0) / tarefas.size();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public Equipe getEquipe() { return equipe; }
    public List<Tarefa> getTarefas() { return Collections.unmodifiableList(tarefas); }
}