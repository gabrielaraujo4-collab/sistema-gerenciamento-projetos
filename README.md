# Sistema de Gerenciamento de Projetos

## Estrutura do Projeto

```text
gestao-projetos/
└── src/
    └── com/gestao/
        ├── Main.java
        ├── model/
        │   ├── StatusTarefa.java
        │   ├── Membro.java
        │   ├── Equipe.java
        │   ├── Tarefa.java
        │   └── Projeto.java
        └── service/
            └── GerenciadorProjetosService.java
```

## Diagrama de classes

```mermaid
classDiagram
    class Main {
        -DateTimeFormatter FORMATTER
        -Scanner scanner
        -GerenciadorProjetosService service
        +main(String[] args) void
        -exibirMenu() void
        -processarOpcao(int opcao) void
        -cadastrarEquipeEMembros() void
        -cadastrarProjeto() void
        -cadastrarTarefa() void
        -atualizarStatusTarefa() void
        -exibirRelatorio() void
        -listarProjetosResumo() void
        -carregarDadosExemplo() void
    }

    class GerenciadorProjetosService {
        -List~Equipe~ equipes
        -List~Projeto~ projetos
        -int seqEquipe
        -int seqMembro
        -int seqProjeto
        -int seqTarefa
        -DateTimeFormatter FORMATTER
        +cadastrarEquipe(String nome) Equipe
        +adicionarMembro(int equipeId, String nome, String cargo) Membro
        +cadastrarProjeto(String nome, String descricao, LocalDate dataFimPrevista, int equipeId) Projeto
        +adicionarTarefa(int projetoId, String titulo, String descricao, LocalDate prazo, int membroId) Tarefa
        +atualizarStatusTarefa(int projetoId, int tarefaId, StatusTarefa novoStatus) void
        +gerarRelatorioProgresso(int projetoId) String
        -montarBarraProgresso(double percentual) String
        +buscarEquipe(int equipeId) Equipe
        +buscarProjeto(int projetoId) Projeto
        +listarEquipes() List~Equipe~
        +listarProjetos() List~Projeto~
    }

    class Projeto {
        -int id
        -String nome
        -String descricao
        -LocalDate dataInicio
        -LocalDate dataFimPrevista
        -Equipe equipe
        -List~Tarefa~ tarefas
        +Projeto(int id, String nome, String descricao, LocalDate dataFimPrevista, Equipe equipe)
        +adicionarTarefa(Tarefa tarefa) void
        +buscarTarefaPorId(int tarefaId) Optional~Tarefa~
        +calcularProgressoPercentual() double
        +getId() int
        +getNome() String
        +getDescricao() String
        +getDataInicio() LocalDate
        +getDataFimPrevista() LocalDate
        +getEquipe() Equipe
        +getTarefas() List~Tarefa~
    }

    class Equipe {
        -int id
        -String nome
        -List~Membro~ membros
        +Equipe(int id, String nome)
        +adicionarMembro(Membro membro) void
        +buscarMembroPorId(int membroId) Optional~Membro~
        +getId() int
        +getNome() String
        +getMembros() List~Membro~
        +toString() String
    }

    class Membro {
        -int id
        -String nome
        -String cargo
        +Membro(int id, String nome, String cargo)
        +getId() int
        +getNome() String
        +getCargo() String
        +toString() String
    }

    class Tarefa {
        -int id
        -String titulo
        -String descricao
        -LocalDate prazo
        -StatusTarefa status
        -Membro responsavel
        +Tarefa(int id, String titulo, String descricao, LocalDate prazo, Membro responsavel)
        +estaAtrasada() boolean
        +getDiasAtePrazo() long
        +getId() int
        +getTitulo() String
        +getDescricao() String
        +getPrazo() LocalDate
        +getStatus() StatusTarefa
        +getResponsavel() Membro
        +setStatus(StatusTarefa status) void
        +setPrazo(LocalDate prazo) void
    }

    class StatusTarefa {
        <<enumeration>>
        PENDENTE
        EM_ANDAMENTO
        CONCLUIDA
        -String descricao
        +getDescricao() String
    }

    Main --> GerenciadorProjetosService : utiliza
    GerenciadorProjetosService "1" o-- "*" Projeto : gerencia
    GerenciadorProjetosService "1" o-- "*" Equipe : gerencia
    Projeto "*" --> "1" Equipe : alocada
    Projeto "1" *-- "*" Tarefa : contém
    Equipe "1" o-- "*" Membro : composta por
    Tarefa "*" --> "1" Membro : responsável
    Tarefa "*" --> "1" StatusTarefa : possui
```