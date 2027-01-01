package com.example.condapi.api.controller;

import com.example.condapi.api.dto.*;
import com.example.condapi.exception.RegraNegocioException;
import com.example.condapi.model.entity.*;
import com.example.condapi.service.MoradorService;
import com.example.condapi.service.MoradorUnidadeService;
import com.example.condapi.service.UnidadeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Tag(name = "API da associação Morador/Unidade")
@CrossOrigin
@RequestMapping("/api/v1/moradoresUnidades")
public class MoradorUnidadeController {

    private final MoradorUnidadeService service;
    private final MoradorService moradorService;
    private final UnidadeService unidadeService;

    @GetMapping()
    public ResponseEntity get() {
        List<MoradorUnidade> moradorUnidades = service.getMoradorUnidades();
        return ResponseEntity.ok(moradorUnidades.stream().map(MoradorUnidadeDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter detalhes de uma associação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Associação encontrada"),
            @ApiResponse(responseCode = "404", description = "Associação não encontrada")
    })
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(moradorUnidade.map(MoradorUnidadeDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody MoradorUnidadeDTO dto) {
        try {
            MoradorUnidade moradorUnidade = converter(dto);
            moradorUnidade = service.salvar(moradorUnidade);
            return new ResponseEntity(MoradorUnidadeDTO.create(moradorUnidade), HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody MoradorUnidadeDTO dto) {
        if (!service.getMoradorUnidadeById(id).isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            MoradorUnidade moradorUnidade = converter(dto);
            moradorUnidade.setId(id);
            moradorUnidade = service.salvar(moradorUnidade);
            return ResponseEntity.ok(MoradorUnidadeDTO.create(moradorUnidade));
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(moradorUnidade.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public MoradorUnidade converter(MoradorUnidadeDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        MoradorUnidade moradorUnidade = modelMapper.map(dto, MoradorUnidade.class);

        if (dto.getIdMorador() != null) {
            Optional<Morador> morador = moradorService.getMoradorById(dto.getIdMorador());
            if (!morador.isPresent()) {
                moradorUnidade.setMorador(null);
            } else {
                moradorUnidade.setMorador(morador.get());
            }
        }

        if (dto.getIdUnidade() != null) {
            Optional<Unidade> unidade = unidadeService.getUnidadeById(dto.getIdUnidade());
            if (!unidade.isPresent()) {
                moradorUnidade.setUnidade(null);
            } else {
                moradorUnidade.setUnidade(unidade.get());
            }
        }

        return moradorUnidade;
    }

    @GetMapping("/{id}/veiculos")
    public ResponseEntity getVeiculos(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        List<Veiculo> veiculos = moradorUnidade.get().getVeiculos();
        return ResponseEntity.ok(veiculos.stream().map(VeiculoDTO::create).collect(Collectors.toList()));
    }
    @GetMapping("/{id}/encomendas")
    public ResponseEntity getEncomendas(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        List<Encomenda> encomendas = moradorUnidade.get().getEncomendas();
        return ResponseEntity.ok(encomendas.stream().map(EncomendaDTO::create).collect(Collectors.toList()));
    }
    @GetMapping("/{id}/reservas")
    public ResponseEntity getReservas(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        List<Reserva> reservas = moradorUnidade.get().getReservas();
        return ResponseEntity.ok(reservas.stream().map(ReservaDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}/requisicoesObras")
    public ResponseEntity getRequisicoesObras(@PathVariable("id") Long id) {
        Optional<MoradorUnidade> moradorUnidade = service.getMoradorUnidadeById(id);
        if (!moradorUnidade.isPresent()) {
            return new ResponseEntity("Associação Morador/Unidade não encontrada", HttpStatus.NOT_FOUND);
        }
        List<RequisicaoObra> requisicoesObras = moradorUnidade.get().getRequisicoesObras();
        return ResponseEntity.ok(requisicoesObras.stream().map(RequisicaoObraDTO::create).collect(Collectors.toList()));
    }
}