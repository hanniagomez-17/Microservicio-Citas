package com.joceline.citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.joceline.citas.entities.Cita;
import com.joceline.citas.enums.EstadoCita;
import com.joceline.commons.enums.EstadoRegistro;
import java.util.List;
import java.util.Optional;


@Repository
public interface CitaRepository extends JpaRepository <Cita, Long> {
	
	List<Cita> findByEstadoRegistro(EstadoRegistro estadoRegistro);
	
	Optional <Cita> findByIdAndEstadoRegistro (Long id, EstadoRegistro estadoRegistro);
	
	boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
			Long idMedico, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita);
	
	boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
			Long idPaciente, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita);
	
	boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaInAndIdNot(
			Long idMedico, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita, Long idCita);
	
	boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaInAndIdNot(
			Long idPaciente, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita, Long idCita);
	
	
	
	
	

}
