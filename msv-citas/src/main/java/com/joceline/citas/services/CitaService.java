package com.joceline.citas.services;

import com.joceline.citas.dto.CitaRequest;
import com.joceline.citas.dto.CitaResponse;
import com.joceline.commons.services.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse>{
	
	void actualizarEstadoCita(Long idCita, Long idEstadoCIta);
	
	void medicoTieneCitasAsignadas(Long idMedico);
	
	void pacienteTieneCitasAsignadas(Long idPaciente);
	
}
