package com.joceline.commons.services;

import com.joceline.commons.dto.PacienteRequest;
import com.joceline.commons.dto.PacienteResponse;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {
	
	PacienteResponse obtenerPacientePorIdSinEstado(Long id);
	
}
