package com.joceline.commons.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joceline.commons.clients.CitaClient;
import com.joceline.commons.dto.PacienteRequest;
import com.joceline.commons.dto.PacienteResponse;
import com.joceline.commons.entities.Paciente;
import com.joceline.commons.enums.EstadoRegistro;
import com.joceline.commons.exceptions.RecursoNoEncontradoException;
import com.joceline.commons.repositories.PacienteRepository;
import com.joceline.commons.mappers.PacienteMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class PacienteServiceImpl implements PacienteService {

	private final PacienteRepository pacienteRepository;
	private final PacienteMapper pacienteMapper;
	private final CitaClient citaClient;

	@Override
	@Transactional(readOnly = true)
	public List<PacienteResponse> listar() {
		log.info("Listando todos los pacientes activos...");

		return pacienteRepository.findByEstado(EstadoRegistro.ACTIVO).stream()
				.map(pacienteMapper::entidadAResponse).toList();

	}

	@Override
	@Transactional(readOnly = true)
	public PacienteResponse obtenerPacientePorIdSinEstado(Long id) {
		log.info("Obteniendo paciente sin estado con ID: {}", id);
		return pacienteMapper.entidadAResponse(
				pacienteRepository.findById(id).orElseThrow(() ->
				new RecursoNoEncontradoException("Paciente no encontrado con el ID: " + id)));
	}

	@Override
	@Transactional(readOnly = true)
	public PacienteResponse obtenerPorId(Long id) {
		return pacienteMapper.entidadAResponse(obtenerPacienteActivoOException(id));
	}

	@Override
	public PacienteResponse registrar(PacienteRequest request) {
		log.info("Registrando nuevo paciente {}", request.nombre());

		validarEmailUnico(request.email());
		validarTelefonoUnico(request.telefono());

		Paciente paciente = pacienteMapper.requestAEntidad(request);
		
		paciente.setNumExpediente(paciente.generarNumExpediente());
		paciente.setImc(paciente.calcularImc());
		
		pacienteRepository.save(paciente);
		log.info("Paciente registrado con éxito: {}", paciente.getNombre());
		return pacienteMapper.entidadAResponse(paciente);

	}

	@Override
	public PacienteResponse actualizar(PacienteRequest request, Long id) {
		Paciente paciente = obtenerPacienteActivoOException(id);
		
		pacienteTieneCitasAsignadas(id);
		
		log.info("Actualizando paciente: {}", paciente.getNombre());
	
		
		validarCambiosUnicos(request, id);

		paciente.actualizar(
				request.nombre(),
				request.apellidoPaterno(),
				request.apellidoMaterno(),
				request.edad(),
				request.peso(),
				request.estatura(),
				request.email(),
				request.telefono(),
				request.direccion());
		
		paciente.setNumExpediente(paciente.generarNumExpediente());
		paciente.setImc(paciente.calcularImc());
		
		log.info("Paciente actualizado con éxito: {}", paciente.getNombre());
		return pacienteMapper.entidadAResponse(paciente);
	}

	@Override
	public void eliminar(Long id) {
		Paciente paciente = obtenerPacienteActivoOException(id);
		
		pacienteTieneCitasAsignadas(id);
		
		log.info("Eliminando paciente con id: {}", id);
		paciente.setEstado(EstadoRegistro.ELIMINADO);
	
		log.info("Paciente con id: {} ha sido marcado como eliminado", id);
	}

	private Paciente obtenerPacienteActivoOException (Long id) {
		log.info("Buscando paciente activo con id: {}", id);
		return pacienteRepository.findByIdAndEstado(id, EstadoRegistro.ACTIVO)
				.orElseThrow(() -> new RecursoNoEncontradoException("Paciente activo no encontrado con el id: " + id));
	}

	private void validarEmailUnico(String email) {
		if (pacienteRepository.existsByEmailIgnoreCaseAndEstado(email, EstadoRegistro.ACTIVO)) {
			throw new IllegalArgumentException("Ya existe un paciente registrado con el email: " + email);
		}
	}

	private void validarTelefonoUnico(String telefono) {
		if (pacienteRepository.existsByTelefonoAndEstado(telefono, EstadoRegistro.ACTIVO)) {
			throw new IllegalArgumentException("Ya existe un paciente registrado con el teléfono: " + telefono);
		}
	}

	private void validarCambiosUnicos(PacienteRequest request, Long id) {


		if (pacienteRepository.existsByEmailIgnoreCaseAndIdNotAndEstado(
				request.email(), id, EstadoRegistro.ACTIVO)) {
			throw new IllegalArgumentException("Ya existe un paciente registrado con el email: " + request.email());
	
		}
		
		if (pacienteRepository.existsByTelefonoAndIdNotAndEstado(
				request.telefono(), id, EstadoRegistro.ACTIVO)) {
			throw new IllegalArgumentException("Ya existe un paciente registrado con el teléfono: " + request.telefono());
		}
		
	}
	
	private void pacienteTieneCitasAsignadas(Long id) {
    	citaClient.pacienteTieneCitasAsignadas(id);
    }
}