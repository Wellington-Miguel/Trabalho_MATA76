package br.ufba.mata76.chamados.dto;

import br.ufba.mata76.chamados.model.Prioridade;
import br.ufba.mata76.chamados.model.Status;

public class ChamadoRequestDTO {

    private String titulo;
    private String solicitante;
    private String setor;
    private Prioridade prioridade;
    private Status status;

    public ChamadoRequestDTO() {
    }

    public ChamadoRequestDTO(String titulo, String solicitante, String setor, Prioridade prioridade, Status status) {
        this.titulo = titulo;
        this.solicitante = solicitante;
        this.setor = setor;
        this.prioridade = prioridade;
        this.status = status;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
