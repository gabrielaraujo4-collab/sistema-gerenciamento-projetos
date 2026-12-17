package com.gestao.service;

import com.gestao.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerenciadorProjetosService {
    private final List<Equipe> equipes = new ArrayList<>();
    private final List<Projeto> projetos = new ArrayList<>();

    private int seqEquipe = 1;
    private int seqMembro = 1;
    private int seqProjeto = 1;
    private int seqTarefa = 1;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Equipe cadastrarEquipe(String nome) {
        Equipe equipe = new Equipe(seqEquipe++, nome);
        equipes.add(equipe);
        return equipe;
    }

    public Membro adicionarMembro(int equipeId, String nome, String cargo) {
        Equipe equipe = buscarEquipe(equipeId);
        Membro membro = new Membro(seqMembro++, nome, cargo);
        equipe.adicionarMembro(membro);
        return membro;
    }

    public Projeto cadastrarProjeto(String nome, String descricao, LocalDate dataFimPrevista, int equipeId) {
        Equipe equipe = buscarEquipe(equipeId);
        Projeto projeto = new Projeto(seqProjeto++, nome, descricao, dataFimPrevista, equipe);
        projetos.add(projeto);
        return projeto;
    }

    public Tarefa adicionarTarefa(int projetoId, String titulo, String descricao, LocalDate prazo, int membroId) {
        Projeto projeto = buscarProjeto(projetoId);
        Membro responsavel = projeto.getEquipe().buscarMembroPorId(membroId)
                .orElseThrow(() -> new IllegalArgumentException("Membro não encontrado na equipe do projeto."));
        Tarefa tarefa = new Tarefa(seqTarefa++, titulo, descricao, prazo, responsavel);
        projeto.adicionarTarefa(tarefa);
        return tarefa;
    }

    public void atualizarStatusTarefa(int projetoId, int tarefaId, StatusTarefa novoStatus) {
        Projeto projeto = buscarProjeto(projetoId);
        Tarefa tarefa = projeto.buscarTarefaPorId(tarefaId)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada no projeto."));
        tarefa.setStatus(novoStatus);
    }

    public String gerarRelatorioProgresso(int projetoId) {
        Projeto p = buscarProjeto(projetoId);
        List<Tarefa> tarefas = p.getTarefas();

        long pendentes = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.PENDENTE).count();
        long emAndamento = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.EM_ANDAMENTO).count();
        long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
        long atrasadas = tarefas.stream().filter(Tarefa::estaAtrasada).count();
        double progresso = p.calcularProgressoPercentual();

        StringBuilder sb = new StringBuilder();
        sb.append("\n==================================================\n");
        sb.append("RELATÓRIO DE PROGRESSO DO PROJETO\n");
        sb.append("==================================================\n");
        sb.append(String.format("Projeto: %s (ID: %d)%n", p.getNome(), p.getId()));
        sb.append(String.format("Descrição: %s%n", p.getDescricao()));
        sb.append(String.format("Equipe: %s%n", p.getEquipe().getNome()));
        sb.append(String.format("Início: %s | Entrega Prevista: %s%n",
                p.getDataInicio().format(FORMATTER),
                p.getDataFimPrevista().format(FORMATTER)));
        sb.append(String.format("Progresso Geral: %.1f%% [%s]%n", progresso, montarBarraProgresso(progresso)));
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("Total: %d | Concluídas: %d | Em Andamento: %d | Pendentes: %d | Atrasadas: %d%n",
                tarefas.size(), concluidas, emAndamento, pendentes, atrasadas));
        sb.append("--------------------------------------------------\n");
        sb.append("DETALHAMENTO DAS TAREFAS:\n");

        if (tarefas.isEmpty()) {
            sb.append("  Nenhuma tarefa cadastrada.\n");
        } else {
            for (Tarefa t : tarefas) {
                String alerta = "";
                if (t.estaAtrasada()) {
                    alerta = String.format(" [ATRASADA há %d dias]", Math.abs(t.getDiasAtePrazo()));
                } else if (t.getStatus() != StatusTarefa.CONCLUIDA) {
                    alerta = String.format(" [Faltam %d dias]", t.getDiasAtePrazo());
                }

                sb.append(String.format("  #%d %-24s | %-12s | Prazo: %s | Resp: %s%s%n",
                        t.getId(),
                        t.getTitulo(),
                        t.getStatus().getDescricao(),
                        t.getPrazo().format(FORMATTER),
                        t.getResponsavel().getNome(),
                        alerta));
            }
        }
        sb.append("==================================================\n");
        return sb.toString();
    }

    private String montarBarraProgresso(double percentual) {
        int blocosPreenchidos = (int) Math.round((percentual / 100.0) * 20);
        return "#".repeat(blocosPreenchidos) + "-".repeat(20 - blocosPreenchidos);
    }

    public Equipe buscarEquipe(int equipeId) {
        return equipes.stream()
                .filter(e -> e.getId() == equipeId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Equipe não encontrada (ID " + equipeId + ")."));
    }

    public Projeto buscarProjeto(int projetoId) {
        return projetos.stream()
                .filter(p -> p.getId() == projetoId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado (ID " + projetoId + ")."));
    }

    public List<Equipe> listarEquipes() { return Collections.unmodifiableList(equipes); }
    public List<Projeto> listarProjetos() { return Collections.unmodifiableList(projetos); }
}