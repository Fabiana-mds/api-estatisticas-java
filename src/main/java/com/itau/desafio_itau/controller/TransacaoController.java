package com.itau.desafio_itau.controller;

import com.itau.desafio_itau.model.Transacao;
import com.itau.desafio_itau.service.TransacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import com.itau.desafio_itau.model.Estatisticas;

@RestController

public class TransacaoController {

    // Aqui estamos "contratando" o serviço
    private final TransacaoService transacaoService;

    // Construtor: O Java liga o Controller ao Service automaticamente
    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping("/transacao")
    public ResponseEntity<Void> receberTransacao(@RequestBody Transacao transacao) {

        // Se o objeto for nulo ou os campos internos forem nulos -> 204
        if (transacao == null || transacao.getValor() == null || transacao.getDataHora() == null) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        // Validações de negócio- Regra: Valor não pode ser negativo -> 422
        if (transacao.getValor() < 0) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).build();
        }

        // Regra: Data não pode ser no futuro -> 422
        if (transacao.getDataHora().isAfter(OffsetDateTime.now())) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).build();
        }

        // Ajuste de fuso horário para o cálculo (UTC)
        transacao.setDataHora(transacao.getDataHora().withOffsetSameInstant(java.time.ZoneOffset.UTC));

        // SE CHEGOU AQUI, É VÁLIDA: Mandamos o Service salvar!
        transacaoService.adicionarTransacao(transacao);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/transacao") // Novo Endpoint para limpar os dados!
    public ResponseEntity<Void> deletarTransacoes() {
        transacaoService.limparTransacoes();
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    //Método Get para chamar as Estatisticas do Controller
    @GetMapping("/estatistica") // Isso define o endereço GET /estatistica
    public ResponseEntity<Estatisticas> obterEstatisticas() {

        // Chamamos o serviço para fazer as contas
        Estatisticas stats = transacaoService.calcularEstatisticas();

        // Entregamos o resultado com status 200 OK
        return ResponseEntity.ok(stats);
    }
}