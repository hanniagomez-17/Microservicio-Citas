package com.joceline.commons.services;

import com.joceline.commons.dto.MedicoRequest;
import com.joceline.commons.dto.MedicoResponse;


public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {
	
	MedicoResponse obtenerMedicoPorIdSinEstado(Long id);
	
	void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);

  


}
