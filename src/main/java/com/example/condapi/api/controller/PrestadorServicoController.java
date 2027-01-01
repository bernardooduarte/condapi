package com.example.condapi.api.controller;

import com.example.condapi.api.dto.*;
import com.example.condapi.exception.RegraNegocioException;
import com.example.condapi.model.entity.*;
import com.example.condapi.service.CondominioService;
import com.example.condapi.service.PrestadorServicoService;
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
@Tag(name = "API de Prestadores de Serviço")
@CrossOrigin
@RequestMapping("/api/v1/prestadoresServicos")

public class PrestadorServicoController {

    private final PrestadorServicoService service;
    private final CondominioService condominioService;
    private final UnidadeService unidadeService;

    @GetMapping()
    public ResponseEntity get() {
        List<PrestadorServico> prestadoresServico = service.getPrestadoresServico();
        return ResponseEntity.ok(prestadoresServico.stream().map(PrestadorServicoDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter detalhes de um prestador de serviço")
    @ApiResponses({
                @ApiResponse(responseCode = "200", description = "Prestador de serviço encontrado"),
                @ApiResponse(responseCode = "404", description = "Prestador de serviço não encontrado")
    })
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<PrestadorServico> prestadorServico = service.getPrestadorServicoById(id);
        if (!prestadorServico.isPresent()) {
            return new ResponseEntity("Prestador Serviço não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(prestadorServico.map(PrestadorServicoDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody PrestadorServicoDTO dto) {
        try {
            PrestadorServico prestadorServico = converter(dto);
            prestadorServico = service.salvar(prestadorServico);
            // CORRIGIDO: Retorna o DTO após salvar para evitar problemas de serialização
            return new ResponseEntity(PrestadorServicoDTO.create(prestadorServico), HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody PrestadorServicoDTO dto) {
        if (!service.getPrestadorServicoById(id).isPresent()) {
            return new ResponseEntity("Prestador de Serviço não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            PrestadorServico prestadorServico = converter(dto);
            prestadorServico.setId(id);
            service.salvar(prestadorServico);
            return ResponseEntity.ok(prestadorServico);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<PrestadorServico> prestadorServico = service.getPrestadorServicoById(id);
        if (!prestadorServico.isPresent()) {
            return new ResponseEntity("Prestador de Serviço não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(prestadorServico.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public PrestadorServico converter(PrestadorServicoDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        PrestadorServico prestadorServico = modelMapper.map(dto, PrestadorServico.class);
        if (dto.getIdUnidade() != null) {
            Optional<Unidade> unidade = unidadeService.getUnidadeById(dto.getIdUnidade());
            if (!unidade.isPresent()) {
                prestadorServico.setUnidade(null);
            } else {
                prestadorServico.setUnidade(unidade.get());
            }
            Optional<Condominio> condominio = condominioService.getCondominioById(dto.getIdCondominio());
            if (!condominio.isPresent()) {
                prestadorServico.setCondominio(null);
            } else {
                prestadorServico.setCondominio(condominio.get());
            }
        }
        return prestadorServico;
    }

    @GetMapping("/{id}/reservas")
    public ResponseEntity getReservas(@PathVariable("id") Long id) {
        Optional<PrestadorServico> prestadorServico = service.getPrestadorServicoById(id);
        if (!prestadorServico.isPresent()) {
            return new ResponseEntity("Prestador de Serviço não encontrado", HttpStatus.NOT_FOUND);
        }
        List<Reserva> reservas = prestadorServico.get().getReservas();
        return ResponseEntity.ok(reservas.stream().map(ReservaDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}/obras")
    public ResponseEntity getObras(@PathVariable("id") Long id) {
        Optional<PrestadorServico> prestadorServico = service.getPrestadorServicoById(id);
        if (!prestadorServico.isPresent()) {
            return new ResponseEntity("Prestador de Serviço não encontrado", HttpStatus.NOT_FOUND);
        }
        List<Obra> obras = prestadorServico.get().getObras();
        return ResponseEntity.ok(obras.stream().map(ObraDTO::create).collect(Collectors.toList()));
    }
}