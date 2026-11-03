package br.ufba.mata76.chamados.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA;

    @JsonCreator
    public static Prioridade fromString(String value) {
        if (value == null) {
            return null;
        }
        for (Prioridade p : Prioridade.values()) {
            if (p.name().equalsIgnoreCase(value.trim())) {
                return p;
            }
        }
        throw new IllegalArgumentException("Prioridade inválida: " + value + ". Valores aceitos: BAIXA, MEDIA, ALTA.");
    }
}

