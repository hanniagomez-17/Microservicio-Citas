package com.joceline.commons.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.joceline.commons.entities.Paciente;
import com.joceline.commons.enums.EstadoRegistro;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long>{
	
	
	List <Paciente> findByEstado (EstadoRegistro estado);

    boolean existsByEmailIgnoreCaseAndEstado(String email, EstadoRegistro estado);

    boolean existsByTelefonoAndEstado(String telefono, EstadoRegistro estadoRegistro);

    boolean existsByEmailIgnoreCaseAndIdNotAndEstado(
            String email, Long id, EstadoRegistro estado);

    boolean existsByTelefonoAndIdNotAndEstado(
            String telefono, Long id, EstadoRegistro estado);
    
    Optional <Paciente> findByIdAndEstado(Long id, EstadoRegistro estado);


}
