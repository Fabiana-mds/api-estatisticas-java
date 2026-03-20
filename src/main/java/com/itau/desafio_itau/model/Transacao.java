package com.itau.desafio_itau.model;

import java.time.OffsetDateTime;

public class Transacao {

    private Double valor; // 'D' maiúsculo permite que seja null
    private OffsetDateTime dataHora;

    // Construtor padrão (O Java precisa disso para transformar JSON em código)
    public Transacao() {
    }

    // Getters e Setters (São as portinhas para ler e escrever os dados)
    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public java.time.OffsetDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(java.time.OffsetDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
