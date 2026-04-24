package com.joceline.citas.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joceline.citas.dto.CitaRequest;
import com.joceline.citas.dto.CitaResponse;
import com.joceline.citas.entities.Cita;
import com.joceline.citas.enums.EstadoCita;
import com.joceline.citas.mappers.CitaMapper;
import com.joceline.citas.repositories.CitaRepository;
import com.joceline.commons.clients.MedicoClient;
import com.joceline.commons.clients.PacienteClient;
import com.joceline.commons.dto.MedicoResponse;
import com.joceline.commons.dto.PacienteResponse;
import com.joceline.commons.enums.DisponibilidadMedico;
import com.joceline.commons.enums.EstadoRegistro;
import com.joceline.commons.exceptions.EntidadRelacionadaException;
import com.joceline.commons.exceptions.RecursoNoEncontradoException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CitaServiceImpl implements CitaService {
	
	private final CitaRepository citaRepository;
	private final CitaMapper citaMapper;
	private final MedicoClient medicoClient;
	private final PacienteClient pacienteClient;
	private final List<EstadoCita> ESTADOS_INVALIDOS_ASIGNADOS= List.of
			(EstadoCita.CONFIRMADA, EstadoCita.PENDIENTE, EstadoCita.EN_CURSO);
	
	
	@Override
	@Transactional(readOnly = true)
	public List<CitaResponse> listar() {
		log.info("Listando todas las citas solicitadas...");
		return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(cita -> 
					citaMapper.entidadAResponse(
							cita,
							obtenerPacienteSinEstado(cita.getIdPaciente()),
							obtenerMedicoSinEstado(cita.getIdMedico()))
				).toList(); 
		
		/*return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
		 * .map(citaMaper::entidadAResponse).toList();*/
	}
	
	
	@Override
	@Transactional(readOnly = true)
	public CitaResponse obtenerPorId(Long id) {
		Cita cita = obtenerCitaActivaOException(id);
		return citaMapper.entidadAResponse(cita, obtenerPacienteSinEstado(
				cita.getIdPaciente()), obtenerMedicoSinEstado(cita.getIdMedico()));
	}
	
	@Override
	@Transactional(readOnly = true)
	public void medicoTieneCitasAsignadas(Long idMedico) {
		log.info("Buscando citas asignadas en estados {} o {} para el médico con id: {}",
				ESTADOS_INVALIDOS_ASIGNADOS, idMedico);
		
		boolean tieneCitas = citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
				idMedico,
				EstadoRegistro.ACTIVO,
				ESTADOS_INVALIDOS_ASIGNADOS);
		
		if (tieneCitas)
			throw new EntidadRelacionadaException(
					"NO se puede modificar el médico ya que tiene citas con estados: " + ESTADOS_INVALIDOS_ASIGNADOS);
	}


	@Override
	@Transactional(readOnly = true)
	public void pacienteTieneCitasAsignadas(Long idPaciente) {
		log.info("Buscando citas asignadas en estados {} o {} para el paciente con id: {}",
				ESTADOS_INVALIDOS_ASIGNADOS, idPaciente);
		
		boolean tieneCitas = citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
				idPaciente,
				EstadoRegistro.ACTIVO,
				ESTADOS_INVALIDOS_ASIGNADOS);
		
		if (tieneCitas)
			throw new EntidadRelacionadaException(
					"NO se puede modificar el paciente ya que tiene citas con estados: " + ESTADOS_INVALIDOS_ASIGNADOS);
	}
	
	
	@Override
	@Transactional(readOnly = true)
	public CitaResponse registrar(CitaRequest request) {
		log.info("Registrando nueva cita {}", request);
		
		//Esto valida que el ID del médio esté activo en el microservicio de MEDICOS
		MedicoResponse medico = obtenerMedicoActivo(request.idMedico());
		
		validarDisponibilidadMedico(medico);
		
		PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
		
	
		validarPacienteTieneRegistrosAsignados(request.idPaciente());
		validarMedicoTieneRegistrosAsignados(request.idMedico());
		
		
		Cita cita = citaRepository.save(citaMapper.requestAEntidad(request));
		
		actualizarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
	

        log.info("Cita registrada con éxito: {}", cita.getId());
        return citaMapper.entidadAResponse(cita, paciente, medico);

	}
	
	/*@Override
	public CitaResponse actualizar(CitaRequest request, Long id) {

	    Cita cita = obtenerCitaActivaOException(id);
	    log.info("Actualizando datos de cita: {}", cita.getId());
	    
	    MedicoResponse medicoNuevo = null;
	    
	    PacienteResponse pacienteNuevo = null;
	    
	    Long idMedicoAnterior = cita.getIdMedico();
	    
	    if (request.idEstadoCita() != null) {
	    	
	    	EstadoCita nuevoEstado = EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita());
	    	
	    	if (nuevoEstado == EstadoCita.CANCELADA) {
	    		
	    		cita.actualizarEstadoCita(nuevoEstado);
	    		
	    		cambiarDisponibilidadMedico(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo());
	    		
	    		return citaMapper.entidadAResponse(
	    				cita, obtenerPacienteActivo(cita.getIdPaciente()), obtenerMedicoActivo(cita.getIdMedico()));
	    		
			} else if(nuevoEstado == EstadoCita.CONFIRMADA) {
				
				medicoNuevo = cita.getIdMedico().equals(request.idMedico())
			            ? null : obtenerMedicoActivo(request.idMedico());

			    pacienteNuevo = cita.getIdPaciente().equals(request.idPaciente())
			            ? null : obtenerPacienteActivo(request.idPaciente());

			    if(medicoNuevo != null)
			        validarDisponibilidadMedico(medicoNuevo);

			    if(pacienteNuevo != null)
			        validarPacienteTieneRegistrosAsignados(request.idPaciente());
				
				cita.actualizar(
			            request.idPaciente(),
			            request.idMedico(),
			            request.fechaCita(),
			            request.sintomas()
			    );
				
				cita.actualizarEstadoCita(EstadoCita.CONFIRMADA);
			}
		}

	    if(medicoNuevo != null) {
	        cambiarDisponibilidadMedico(idMedicoAnterior, DisponibilidadMedico.DISPONIBLE.getCodigo());
	        actualizarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
	    }

	    medicoNuevo = obtenerMedicoActivo(request.idMedico());
	    pacienteNuevo = obtenerPacienteActivo(request.idPaciente());

	    log.info("Datos de cita actualizados: {}", cita.getId());

	    return citaMapper.entidadAResponse(cita, pacienteNuevo, medicoNuevo);
	}*/
	
	@Override
	public CitaResponse actualizar(CitaRequest request, Long id) {

	    Cita cita = obtenerCitaActivaOException(id);
	    log.info("Actualizando cita: {}", cita.getId());

	    Long idMedicoAnterior = cita.getIdMedico();

	    /*EstadoCita nuevoEstado = null;

	    if (request.idEstadoCita() != null) {
	        nuevoEstado = EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita());
	    }*/
	    
	    EstadoCita nuevoEstado = request.idEstadoCita() != null ?
	    		EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita()) : null;

	    if (nuevoEstado == EstadoCita.CANCELADA) {

	        cita.actualizarEstadoCita(nuevoEstado);

	        cambiarDisponibilidadMedico(
	                cita.getIdMedico(),
	                DisponibilidadMedico.DISPONIBLE.getCodigo()
	        );

	        return citaMapper.entidadAResponse(
	                cita,
	                obtenerPacienteActivo(cita.getIdPaciente()),
	                obtenerMedicoActivo(cita.getIdMedico())
	        );
	    }
	    
	    MedicoResponse medicoNuevo = cita.getIdMedico().equals(request.idMedico())
	            ? null : obtenerMedicoActivo(request.idMedico());

	    PacienteResponse pacienteNuevo = cita.getIdPaciente().equals(request.idPaciente())
	            ? null : obtenerPacienteActivo(request.idPaciente());

	    if (medicoNuevo != null)
	        validarDisponibilidadMedico(medicoNuevo);

	    if (pacienteNuevo != null)
	        validarPacienteTieneRegistrosAsignados(request.idPaciente());

	    cita.actualizar(
	            request.idPaciente(),
	            request.idMedico(),
	            request.fechaCita(),
	            request.sintomas()
	    );

	    if (nuevoEstado == EstadoCita.CONFIRMADA) {
	        cita.actualizarEstadoCita(nuevoEstado);
	    } else {
	    	
	    	throw new IllegalStateException("La cita con estado " + cita.getEstadoCita() + " sólo puede cambiar a "
					+ EstadoCita.CONFIRMADA + " o " +  EstadoCita.CANCELADA);
	    }

	    if (medicoNuevo != null) {
	        cambiarDisponibilidadMedico(
	                idMedicoAnterior,
	                DisponibilidadMedico.DISPONIBLE.getCodigo()
	        );
	    }

	    actualizarDisponibilidadSegunEstadoCita(
	            cita.getIdMedico(),
	            cita.getEstadoCita()
	    );

	    log.info("Cita actualizada: {}", cita.getId());

	    return citaMapper.entidadAResponse(
	            cita,
	            obtenerPacienteActivo(cita.getIdPaciente()),
	            obtenerMedicoActivo(cita.getIdMedico())
	    );
	}
	
	@Override
	public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

	    Cita cita = obtenerCitaActivaOException(idCita);
	    log.info("Actualizando estado de la cita: {}", cita.getId());

	    EstadoCita estadoCita = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);
	    cita.actualizarEstadoCita(estadoCita);
	    
	    actualizarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
	    log.info("Estado de la cita {} actualizado correctamente", cita.getId());
	}
	
	@Override
	public void eliminar(Long id) {

	    Cita cita = obtenerCitaActivaOException(id);
	    log.info("Eliminando cita con id: {}", id);

	    cita.eliminar();
	    
	    cambiarDisponibilidadMedico(
	            cita.getIdMedico(),
	            DisponibilidadMedico.DISPONIBLE.getCodigo()
	    );

	    log.info("Cita con id {} ha sido marcada como eliminada", id);
	}
	
	private Cita obtenerCitaActivaOException(Long id){
        log.info("Buscando cita con id: {}", id);
        return citaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() ->
        new RecursoNoEncontradoException("Cita no encontrada con el id: " + id));
        
    }
	
	private MedicoResponse obtenerMedicoActivo(Long id) {
		log.info("Buscando médico activo con Id: {} en el servicio remoto...", id);
    	return medicoClient.obtenerMedicoPorIdSinEstado(id);
        
    }
	
	private MedicoResponse obtenerMedicoSinEstado(Long id) {
		log.info("Buscando médico activo con Id: {} en el servicio remoto...", id);
    	return medicoClient.obtenerMedicoPorIdSinEstado(id);
        
    }
	
	private PacienteResponse obtenerPacienteActivo(Long id) {
		log.info("Buscando paciente activo con Id: {} en el servicio remoto...", id);
    	return pacienteClient.obtenerPacienteActivoPorId(id);
        
    }
	
	private PacienteResponse obtenerPacienteSinEstado(Long id) {
		log.info("Buscando paciente activo con Id: {} en el servicio remoto...", id);
    	return pacienteClient.obtenerPacientePorIdSinEstado(id);
        
    }
	
	
	
	private void validarPacienteTieneRegistrosAsignados(Long idPaciente) {
		log.info("Validando si el paciente tiene una cita activa con los estados: {} ", ESTADOS_INVALIDOS_ASIGNADOS);
		if(citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
			idPaciente,
			EstadoRegistro.ACTIVO,
			ESTADOS_INVALIDOS_ASIGNADOS))
			
			throw new EntidadRelacionadaException(
					"No se puede registrar la cita, ya que el paciente sólo puede tener citas con estados: " + ESTADOS_INVALIDOS_ASIGNADOS);
	}
	
	
	private void validarMedicoTieneRegistrosAsignados(Long idMedico) {
		log.info("Validando si el médico tiene una cita activa con los estados: {} ", ESTADOS_INVALIDOS_ASIGNADOS);
		if(citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
			idMedico,
			EstadoRegistro.ACTIVO,
			ESTADOS_INVALIDOS_ASIGNADOS))
			
			throw new EntidadRelacionadaException(
					"No se puede registrar la cita, ya que el médico sólo puede tener una cita con estados: "
			+ ESTADOS_INVALIDOS_ASIGNADOS);
	}
	
	private void validarDisponibilidadMedico(MedicoResponse medico) {
		log.info("Validando si el médico se encuentra en estado: {}", DisponibilidadMedico.DISPONIBLE);
		if(!DisponibilidadMedico.DISPONIBLE.getDescripcion().equalsIgnoreCase(medico.disponibilidad()))
			throw new IllegalStateException("El médico no se encuentra en estado " + DisponibilidadMedico.DISPONIBLE);
	}
	
	private void actualizarDisponibilidadSegunEstadoCita(Long idMedico, EstadoCita estadoCita) {
		switch(estadoCita) {
			case PENDIENTE, CONFIRMADA -> 
			cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
			
			case EN_CURSO ->
			cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());
			
			case FINALIZADA, CANCELADA ->
			cambiarDisponibilidadMedico(idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
		}
	}
		
		private void cambiarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {
			log.info("Actualizando disponibilidad del médico con id {} a {}",
					idMedico, DisponibilidadMedico.obtenerDisponibilidadPorCodigo(idDisponibilidad));
		medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);
		}
		
		
	
	
	
	
	
	
}
	

	
	


