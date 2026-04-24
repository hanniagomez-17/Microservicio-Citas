package com.joceline.commons.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.joceline.commons.dto.PacienteRequest;
import com.joceline.commons.dto.PacienteResponse;
import com.joceline.commons.services.PacienteService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping
public class PacienteController extends CommonController<PacienteRequest, PacienteResponse, PacienteService> {
	

	public PacienteController(PacienteService service) {
		super(service);
	}
	
	@GetMapping("/id-pacientes/{id}")
    public ResponseEntity<PacienteResponse> obtenerPacientePorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id){
        return ResponseEntity.ok(service.obtenerPacientePorIdSinEstado(id));
    }
	
}
