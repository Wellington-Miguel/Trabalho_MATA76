package br.ufba.mata76.chamados.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Status {
    ABERTO,
    EM_ANDAMENTO,
    RESOLVIDO;

    @JsonCreator
    public static Status fromString(String value) {
        if (value == null) {
            return null;
        }
        for (Status s : Status.values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Status inválido: " + value + ". Valores aceitos: ABERTO, EM_ANDAMENTO, RESOLVIDO.");
    }
}

