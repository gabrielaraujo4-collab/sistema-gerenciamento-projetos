package com.gestao.model;

public class Membro {
    private final int id;
    private String nome;
    private String cargo;

    public Membro(int id, String nome, String cargo) {
        this.id = id;
        this.nome = nome;
        this.cargo = cargo;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCargo() { return cargo; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s)", id, nome, cargo);
    }
}