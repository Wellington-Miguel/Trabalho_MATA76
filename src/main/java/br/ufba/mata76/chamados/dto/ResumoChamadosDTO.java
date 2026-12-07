package br.ufba.mata76.chamados.dto;

public class ResumoChamadosDTO {

    private long abertos;
    private long emAndamento;
    private long resolvidos;
    private long total;

    public ResumoChamadosDTO() {
    }

    public ResumoChamadosDTO(long abertos, long emAndamento, long resolvidos, long total) {
        this.abertos = abertos;
        this.emAndamento = emAndamento;
        this.resolvidos = resolvidos;
        this.total = total;
    }

    public long getAbertos() {
        return abertos;
    }

    public void setAbertos(long abertos) {
        this.abertos = abertos;
    }

    public long getEmAndamento() {
        return emAndamento;
    }

    public void setEmAndamento(long emAndamento) {
        this.emAndamento = emAndamento;
    }

    public long getResolvidos() {
        return resolvidos;
    }

    public void setResolvidos(long resolvidos) {
        this.resolvidos = resolvidos;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}
