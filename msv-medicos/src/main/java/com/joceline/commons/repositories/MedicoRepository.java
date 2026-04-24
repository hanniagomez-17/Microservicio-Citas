package com.joceline.commons.repositories;

import com.joceline.commons.entities.Medico;
import com.joceline.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {

	List<Medico> findByEstado(EstadoRegistro estado);

    boolean existsByEmailIgnoreCaseAndEstado(String email, EstadoRegistro estado);

    boolean existsByTelefonoAndEstado(String telefono, EstadoRegistro estado);

    boolean existsByCedulaProfesionalAndEstado(String cedulaProfesional, EstadoRegistro estado);

    boolean existsByEmailIgnoreCaseAndIdNotAndEstado(
            String email, Long id, EstadoRegistro estado);

    boolean existsByTelefonoAndIdNotAndEstado(
            String telefono, Long id, EstadoRegistro estado);

    boolean existsByCedulaProfesionalAndIdNotAndEstado(
            String cedulaProfesional, Long id, EstadoRegistro estado);

    Optional<Medico> findByIdAndEstado(Long id, EstadoRegistro estado);

}
