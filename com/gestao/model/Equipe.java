package com.gestao.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Equipe {
    private final int id;
    private String nome;
    private final List<Membro> membros = new ArrayList<>();

    public Equipe(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public void adicionarMembro(Membro membro) {
        membros.add(membro);
    }

    public Optional<Membro> buscarMembroPorId(int membroId) {
        return membros.stream()
                .filter(m -> m.getId() == membroId)
                .findFirst();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public List<Membro> getMembros() { return Collections.unmodifiableList(membros); }

    @Override
    public String toString() {
        return String.format("[%d] %s (%d membros)", id, nome, membros.size());
    }
}