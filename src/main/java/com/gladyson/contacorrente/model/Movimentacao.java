package com.gladyson.contacorrente.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Movimentacao {
    private Long id;
    private Long contaId;
    private String tipo;
    private BigDecimal valor;
    private Timestamp dataHora;
    private Long contaDestinoId;

    public Movimentacao() {
    }

    public Movimentacao(Long contaId, String tipo, BigDecimal valor, Long contaDestinoId) {
        this.contaId = contaId;
        this.tipo = tipo;
        this.valor = valor;
        this.contaDestinoId = contaDestinoId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getContaId() {
        return contaId;
    }

    public void setContaId(Long contaId) {
        this.contaId = contaId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Timestamp getDataHora() {
        return dataHora;
    }

    public void setDataHora(Timestamp dataHora) {
        this.dataHora = dataHora;
    }

    public Long getContaDestinoId() {
        return contaDestinoId;
    }

    public void setContaDestinoId(Long contaDestinoId) {
        this.contaDestinoId = contaDestinoId;
    }
}
