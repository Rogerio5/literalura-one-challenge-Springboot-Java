package br.com.literalura.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import br.com.literalura.exception.ErrorResponse;


import br.com.literalura.kafka.EventoKafkaMonitorado;
import br.com.literalura.kafka.KafkaMonitoramentoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Monitoramento", description = "Observabilidade das integracoes e eventos Apache Kafka")
@RestController
@RequestMapping("/monitoramento/kafka")
public class KafkaMonitoramentoController {

    private final KafkaMonitoramentoService monitoramento;

    public KafkaMonitoramentoController(KafkaMonitoramentoService monitoramento) {
        this.monitoramento = monitoramento;
    }

    @Operation(
            summary = "Consultar monitoramento Kafka",
            description = "Retorna as informacoes de monitoramento "
                    + "disponibilizadas pela integracao Apache Kafka."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Informacoes de monitoramento consultadas com sucesso"),
            @ApiResponse(responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public List<EventoKafkaMonitorado> listar() {
        return monitoramento.listar();
    }
}
