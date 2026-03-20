package com.itau.desafio_itau.controller;

import com.itau.desafio_itau.model.Estatisticas;
import com.itau.desafio_itau.model.Transacao;
import com.itau.desafio_itau.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@RestController
@RequestMapping
public class TransacaoController {

    private static final Logger log = LoggerFactory.getLogger(TransacaoController.class);
    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @Operation(summary = "Recebe uma nova transação", description = "Valida e armazena transações para cálculo estatístico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transação aceita"),
            @ApiResponse(responseCode = "422", description = "Valor inválido ou data futura"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "204", description = "Campos obrigatórios ausentes")
    })
    @PostMapping("/transacao")
    public ResponseEntity<Void> receberTransacao(@RequestBody Transacao transacao) {

        if (transacao == null || transacao.getValor() == null || transacao.getDataHora() == null) {
            log.warn("Tentativa de registro com campos nulos.");
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        if (transacao.getValor() < 0) {
            log.warn("Transação rejeitada: valor negativo ({}).", transacao.getValor());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).build();
        }

        if (transacao.getDataHora().isAfter(OffsetDateTime.now())) {
            log.warn("Transação rejeitada: data no futuro.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).build();
        }

        // Normalização para UTC antes de salvar
        transacao.setDataHora(transacao.getDataHora().withOffsetSameInstant(ZoneOffset.UTC));

        transacaoService.adicionarTransacao(transacao);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Limpa o histórico", description = "Remove todas as transações da memória")
    @DeleteMapping("/transacao")
    public ResponseEntity<Void> deletarTransacoes() {
        transacaoService.limparTransacoes();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Obtém estatísticas", description = "Retorna o resumo das transações dos últimos 60 segundos")
    @GetMapping("/estatistica")
    public ResponseEntity<Estatisticas> obterEstatisticas() {
        return ResponseEntity.ok(transacaoService.calcularEstatisticas());
    }
}