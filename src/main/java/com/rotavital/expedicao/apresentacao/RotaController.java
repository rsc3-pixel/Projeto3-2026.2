package com.rotavital.expedicao.apresentacao;

import com.rotavital.expedicao.negocio.aplicacao.AtualizarStatusRotaRequest;
import com.rotavital.estoque.negocio.aplicacao.BolsaResponse;
import com.rotavital.expedicao.negocio.aplicacao.EmbarqueBolsaRequest;
import com.rotavital.expedicao.negocio.aplicacao.LeituraTemperaturaRequest;
import com.rotavital.expedicao.negocio.aplicacao.LeituraTemperaturaResponse;
import com.rotavital.roteirizacao.negocio.aplicacao.RotaCalculadaResponse;
import com.rotavital.expedicao.negocio.aplicacao.RotaRequest;
import com.rotavital.expedicao.negocio.aplicacao.RotaResponse;
import com.rotavital.roteirizacao.negocio.aplicacao.RoteiroResponse;
import com.rotavital.expedicao.negocio.dominio.StatusRota;
import com.rotavital.expedicao.negocio.aplicacao.RotaServico;
import com.rotavital.roteirizacao.negocio.aplicacao.RoteirizacaoServico;
import com.rotavital.expedicao.negocio.aplicacao.TemperaturaServico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de rota, conforme a secao 2.5 do docs/contrato_api.md.
 */
@Tag(name = "Rotas")
@RestController
@RequestMapping("/api/v1/rotas")
public class RotaController {

    private final RotaServico rotas;
    private final TemperaturaServico temperaturas;
    private final RoteirizacaoServico roteirizacao;

    public RotaController(RotaServico rotas, TemperaturaServico temperaturas,
                          RoteirizacaoServico roteirizacao) {
        this.rotas = rotas;
        this.temperaturas = temperaturas;
        this.roteirizacao = roteirizacao;
    }

    @GetMapping
    public List<RotaResponse> listar(
            @RequestParam(required = false) StatusRota status,
            @RequestParam(required = false) String hemocentroId,
            @RequestParam(required = false) String hospitalId) {
        return rotas.listar(status, hemocentroId, hospitalId);
    }

    /**
     * Calcula o caminho mais rapido entre duas unidades sem criar rota
     * alguma (HU-05). E a consulta que o tecnico faz antes de confirmar o
     * despacho.
     */
    @Operation(summary = "Calcula o caminho mais rapido entre duas unidades",
            description = "Monta a malha com os hemocentros e hospitais cadastrados e roda o "
                    + "caminho minimo por tempo estimado (Dijkstra). Destino sem trecho na malha "
                    + "devolve 200 com alcancavel=false e a mensagem, nao um erro.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Caminho calculado, ou aviso de que nao ha caminho"),
            @ApiResponse(responseCode = "404", description = "Origem ou destino nao cadastrados")
    })
    @GetMapping("/calcular")
    public RotaCalculadaResponse calcular(
            @Parameter(description = "Id do hemocentro ou hospital de partida")
            @RequestParam String origemId,
            @Parameter(description = "Id do hemocentro ou hospital de chegada")
            @RequestParam String destinoId) {
        return roteirizacao.calcular(origemId, destinoId);
    }

    /**
     * Ordem de visita para entregar em varios destinos numa unica saida
     * (PI3-227). E a roteirizacao por vizinho mais proximo da AED, agora
     * acessivel pela aplicacao e nao so pelos testes.
     */
    @Operation(summary = "Monta o roteiro de entregas por vizinho mais proximo",
            description = "A partir da origem, visita sempre o destino pendente mais proximo "
                    + "em tempo estimado, ate passar por todos. Destino sem trecho na malha vai "
                    + "para inalcancaveis e os outros sao visitados. A heuristica e gulosa: o "
                    + "roteiro e bom, mas nao necessariamente o de menor tempo total.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Roteiro montado, com os destinos que ficaram de fora"),
            @ApiResponse(responseCode = "400", description = "Nenhum destino informado"),
            @ApiResponse(responseCode = "404", description = "Origem ou algum destino nao cadastrados")
    })
    @GetMapping("/roteiro")
    public RoteiroResponse roteiro(
            @Parameter(description = "Id do hemocentro ou hospital de partida")
            @RequestParam String origemId,
            @Parameter(description = "Ids dos destinos, separados por virgula")
            @RequestParam List<String> destinos) {
        return roteirizacao.roteiro(origemId, destinos);
    }

    @GetMapping("/{id}")
    public RotaResponse buscar(@PathVariable String id) {
        return rotas.detalhar(id);
    }

    @PostMapping
    public ResponseEntity<RotaResponse> criar(@Valid @RequestBody RotaRequest dados) {
        RotaResponse criada = rotas.criar(dados);
        return ResponseEntity
                .created(URI.create("/api/v1/rotas/" + criada.id()))
                .body(criada);
    }

    @PatchMapping("/{id}")
    public RotaResponse atualizarStatus(@PathVariable String id,
                                        @Valid @RequestBody AtualizarStatusRotaRequest dados) {
        return rotas.atualizarStatus(id, dados);
    }

    @GetMapping("/{id}/bolsas")
    public List<BolsaResponse> listarBolsas(@PathVariable String id) {
        return rotas.listarBolsas(id);
    }

    @PostMapping("/{id}/bolsas")
    public ResponseEntity<BolsaResponse> embarcar(@PathVariable String id,
                                                  @Valid @RequestBody EmbarqueBolsaRequest dados) {
        BolsaResponse bolsa = rotas.embarcar(id, dados);
        return ResponseEntity
                .created(URI.create("/api/v1/rotas/" + id + "/bolsas/" + bolsa.id()))
                .body(bolsa);
    }

    @DeleteMapping("/{id}/bolsas/{bolsaId}")
    public ResponseEntity<Void> desembarcar(@PathVariable String id,
                                            @PathVariable String bolsaId) {
        rotas.desembarcar(id, bolsaId);
        return ResponseEntity.noContent().build();
    }

    // -----------------------------------------------------------------------
    // Telemetria de temperatura (HU-07)
    //
    // A telemetria e simulada nesta fase do projeto: estes endpoints recebem
    // o que um sensor reportaria, sem integracao com hardware.
    // -----------------------------------------------------------------------

    @PostMapping("/{id}/temperaturas")
    public ResponseEntity<LeituraTemperaturaResponse> registrarTemperatura(
            @PathVariable String id,
            @Valid @RequestBody LeituraTemperaturaRequest dados) {
        LeituraTemperaturaResponse leitura = temperaturas.registrar(id, dados);
        return ResponseEntity
                .created(URI.create("/api/v1/rotas/" + id + "/temperaturas/" + leitura.id()))
                .body(leitura);
    }

    @GetMapping("/{id}/temperaturas")
    public List<LeituraTemperaturaResponse> historicoTemperatura(@PathVariable String id) {
        return temperaturas.historico(id);
    }
}
