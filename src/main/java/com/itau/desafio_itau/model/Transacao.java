package com.itau.desafio_itau.model;

import java.time.OffsetDateTime;

/**
 * Representa uma transação financeira recebida pela API.
 * Os campos utilizam tipos Wrapper para permitir validações de nulidade.
 */
public class Transacao {

    private Double valor;
    private OffsetDateTime dataHora;

    public Transacao() {
    }

    public Transacao(Double valor, OffsetDateTime dataHora) {
        this.valor = valor;
        this.dataHora = dataHora;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public OffsetDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(OffsetDateTime dataHora) {
        this.dataHora = dataHora;
    }
}