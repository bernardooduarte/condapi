package com.example.condapi.api.controller;


import com.example.condapi.api.dto.*;
import com.example.condapi.exception.RegraNegocioException;
import com.example.condapi.model.entity.Condominio;
import com.example.condapi.model.entity.Encomenda;
import com.example.condapi.model.entity.Porteiro;
import com.example.condapi.model.entity.PrestadorServico;
import com.example.condapi.service.CondominioService;
import com.example.condapi.service.EncomendaService;
import com.example.condapi.service.PorteiroService;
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
@Tag(name = "API de Porteiros")
@CrossOrigin
@RequestMapping("/api/v1/porteiros")

public class PorteiroController {
    private final PorteiroService service;
    private final CondominioService condominioService;

    @GetMapping()
    public ResponseEntity get() {
        List<Porteiro> porteiros = service.getPorteiros();
        return ResponseEntity.ok(porteiros.stream().map(PorteiroDTO::create).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter detalhes de um porteiro")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Porteiro encontrado"),
            @ApiResponse(responseCode = "404", description = "Porteiro não encontrado")
    })
    public ResponseEntity get(@PathVariable("id") Long id) {
        Optional<Porteiro> porteiro = service.getPorteiroById(id);
        if (!porteiro.isPresent()) {
            return new ResponseEntity("Porteiro não encontrado", HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(porteiro.map(PorteiroDTO::create));
    }

    @PostMapping()
    public ResponseEntity post(@RequestBody PorteiroDTO dto) {
        try {
            Porteiro porteiro = converter(dto);
            porteiro = service.salvar(porteiro);
            return new ResponseEntity(porteiro, HttpStatus.CREATED);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity atualizar(@PathVariable("id") Long id, @RequestBody PorteiroDTO dto) {
        if (!service.getPorteiroById(id).isPresent()) {
            return new ResponseEntity("Porteiro não encontrado", HttpStatus.NOT_FOUND);
        }
        try {
            Porteiro porteiro = converter(dto);
            porteiro.setId(id);
            service.salvar(porteiro);
            return ResponseEntity.ok(porteiro);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable("id") Long id) {
        Optional<Porteiro> porteiro = service.getPorteiroById(id);
        if (!porteiro.isPresent()) {
            return new ResponseEntity("Porteiro não encontrada", HttpStatus.NOT_FOUND);
        }
        try {
            service.excluir(porteiro.get());
            return new ResponseEntity(HttpStatus.NO_CONTENT);
        } catch (RegraNegocioException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public Porteiro converter(PorteiroDTO dto) {
        ModelMapper modelMapper = new ModelMapper();
        Porteiro porteiro = modelMapper.map(dto, Porteiro.class);
        if (dto.getIdCondominio() != null) {
            Optional<Condominio> condominio = condominioService.getCondominioById(dto.getIdCondominio());
            if (!condominio.isPresent()) {
                porteiro.setCondominio(null);
            } else {
                porteiro.setCondominio(condominio.get());
            }
        }
        return porteiro;
    }

    @GetMapping("/{id}/encomendas")
    public ResponseEntity getEncomendas(@PathVariable("id") Long id) {
        Optional<Porteiro> porteiro = service.getPorteiroById(id);
        if (!porteiro.isPresent()) {
            return new ResponseEntity("Porteiro não encontrado", HttpStatus.NOT_FOUND);
        }
        List<Encomenda> encomendas = porteiro.get().getEncomendas();
        return ResponseEntity.ok(encomendas.stream().map(EncomendaDTO::create).collect(Collectors.toList()));
    }
}
