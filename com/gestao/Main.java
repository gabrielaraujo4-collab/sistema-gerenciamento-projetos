package com.gestao;

import com.gestao.model.*;
import com.gestao.service.GerenciadorProjetosService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Scanner scanner = new Scanner(System.in);
    private static final GerenciadorProjetosService service = new GerenciadorProjetosService();

    public static void main(String[] args) {
        carregarDadosExemplo();
        int opcao = -1;

        while (opcao != 0) {
            exibirMenu();
            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
                processarOpcao(opcao);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número.");
            } catch (IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n=== SISTEMA DE GERENCIAMENTO DE PROJETOS ===");
        System.out.println("1. Cadastrar equipe e membros");
        System.out.println("2. Cadastrar projeto");
        System.out.println("3. Cadastrar tarefa em projeto");
        System.out.println("4. Atualizar status de tarefa");
        System.out.println("5. Gerar relatório de progresso");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void processarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarEquipeEMembros();
            case 2 -> cadastrarProjeto();
            case 3 -> cadastrarTarefa();
            case 4 -> atualizarStatusTarefa();
            case 5 -> exibirRelatorio();
            case 0 -> System.out.println("Encerrando o sistema...");
            default -> System.out.println("Opção inexistente.");
        }
    }

    private static void cadastrarEquipeEMembros() {
        System.out.print("Nome da equipe: ");
        Equipe equipe = service.cadastrarEquipe(scanner.nextLine().trim());
        System.out.println("Equipe criada: " + equipe);

        while (true) {
            System.out.print("Adicionar membro? (s/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("s")) break;

            System.out.print("Nome do membro: ");
            String nome = scanner.nextLine().trim();
            System.out.print("Cargo: ");
            String cargo = scanner.nextLine().trim();

            Membro m = service.adicionarMembro(equipe.getId(), nome, cargo);
            System.out.println("Membro adicionado: " + m);
        }
    }

    private static void cadastrarProjeto() {
        service.listarEquipes().forEach(System.out::println);
        System.out.print("ID da equipe responsável: ");
        int equipeId = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Nome do projeto: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine().trim();
        System.out.print("Data prevista de entrega (dd/MM/yyyy): ");
        LocalDate entrega = LocalDate.parse(scanner.nextLine().trim(), FORMATTER);

        Projeto p = service.cadastrarProjeto(nome, descricao, entrega, equipeId);
        System.out.println("Projeto cadastrado com ID " + p.getId());
    }

    private static void cadastrarTarefa() {
        listarProjetosResumo();
        System.out.print("ID do projeto: ");
        int projetoId = Integer.parseInt(scanner.nextLine().trim());

        Projeto projeto = service.buscarProjeto(projetoId);
        System.out.println("Membros da equipe " + projeto.getEquipe().getNome() + ":");
        projeto.getEquipe().getMembros().forEach(System.out::println);

        System.out.print("ID do responsável: ");
        int membroId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Título da tarefa: ");
        String titulo = scanner.nextLine().trim();
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine().trim();
        System.out.print("Prazo (dd/MM/yyyy): ");
        LocalDate prazo = LocalDate.parse(scanner.nextLine().trim(), FORMATTER);

        Tarefa t = service.adicionarTarefa(projetoId, titulo, descricao, prazo, membroId);
        System.out.println("Tarefa criada com ID " + t.getId());
    }

    private static void atualizarStatusTarefa() {
        listarProjetosResumo();
        System.out.print("ID do projeto: ");
        int projetoId = Integer.parseInt(scanner.nextLine().trim());

        Projeto p = service.buscarProjeto(projetoId);
        p.getTarefas().forEach(t ->
                System.out.printf("  [%d] %s (%s)%n", t.getId(), t.getTitulo(), t.getStatus().getDescricao()));

        System.out.print("ID da tarefa: ");
        int tarefaId = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("Novo status: 1-Pendente | 2-Em Andamento | 3-Concluída");
        int statusOpcao = Integer.parseInt(scanner.nextLine().trim());
        StatusTarefa novoStatus = switch (statusOpcao) {
            case 1 -> StatusTarefa.PENDENTE;
            case 2 -> StatusTarefa.EM_ANDAMENTO;
            case 3 -> StatusTarefa.CONCLUIDA;
            default -> throw new IllegalArgumentException("Status inválido.");
        };

        service.atualizarStatusTarefa(projetoId, tarefaId, novoStatus);
        System.out.println("Status atualizado com sucesso.");
    }

    private static void exibirRelatorio() {
        listarProjetosResumo();
        System.out.print("ID do projeto para relatório: ");
        int projetoId = Integer.parseInt(scanner.nextLine().trim());
        System.out.println(service.gerarRelatorioProgresso(projetoId));
    }

    private static void listarProjetosResumo() {
        System.out.println("Projetos cadastrados:");
        service.listarProjetos().forEach(p ->
                System.out.printf("  [%d] %s (Equipe: %s)%n", p.getId(), p.getNome(), p.getEquipe().getNome()));
    }

    private static void carregarDadosExemplo() {
        Equipe eq = service.cadastrarEquipe("Squad Backend");
        Membro m1 = service.adicionarMembro(eq.getId(), "Ana Silva", "Tech Lead");
        Membro m2 = service.adicionarMembro(eq.getId(), "Carlos Souza", "Dev Java");

        Projeto proj = service.cadastrarProjeto(
                "Portal do Cliente",
                "Migração do módulo de faturamento",
                LocalDate.now().plusDays(30),
                eq.getId()
        );

        Tarefa t1 = service.adicionarTarefa(proj.getId(), "Modelar banco de dados", "Criar DER", LocalDate.now().minusDays(2), m1.getId());
        service.atualizarStatusTarefa(proj.getId(), t1.getId(), StatusTarefa.CONCLUIDA);

        Tarefa t2 = service.adicionarTarefa(proj.getId(), "Implementar API REST", "Endpoints CRUD", LocalDate.now().minusDays(1), m2.getId());
        service.atualizarStatusTarefa(proj.getId(), t2.getId(), StatusTarefa.EM_ANDAMENTO);

        service.adicionarTarefa(proj.getId(), "Testes de integração", "Cobrir regras críticas", LocalDate.now().plusDays(7), m2.getId());
    }
}