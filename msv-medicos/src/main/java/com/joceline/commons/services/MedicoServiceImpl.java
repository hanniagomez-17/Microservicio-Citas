package com.joceline.commons.services;

import com.joceline.commons.clients.CitaClient;
import com.joceline.commons.dto.MedicoRequest;
import com.joceline.commons.dto.MedicoResponse;
import com.joceline.commons.entities.Medico;
import com.joceline.commons.enums.DisponibilidadMedico;
import com.joceline.commons.enums.EspecialidadMedico;
import com.joceline.commons.enums.EstadoRegistro;
import com.joceline.commons.exceptions.RecursoNoEncontradoException;
import com.joceline.commons.mappers.MedicoMapper;
import com.joceline.commons.repositories.MedicoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j

public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;
    private final CitaClient citaClient;


    @Override
    @Transactional(readOnly = true)
    public List<MedicoResponse> listar() {
        log.info("Listando todos los médicos activos...");

        return medicoRepository.findByEstado(EstadoRegistro.ACTIVO).stream()
                .map(medicoMapper::entidadAResponse).toList();

    }


    @Override
    public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
    	log.info("Obteniendo médico SIN FILTRO de estado con ID: {}", id);
        Medico medico = medicoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Médico no encontrado con id: " + id));

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse obtenerPorId(Long id) {
        return medicoMapper.entidadAResponse(obtenerMedicoActivoOException(id));
    }


    @Override
    public MedicoResponse registrar(MedicoRequest request) {
        log.info("Registrando nuevo médico {}", request.nombre());

        validarEmailUnico(request.email());
        validarTelefonoUnico(request.telefono());
        validarCedulaUnica(request.cedulaProfesional());

        Medico medico = medicoMapper.requestAEntidad(request);

        medico.setEspecialidad(
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad())
        );

        medico.setDisponibilidad(DisponibilidadMedico.DISPONIBLE);

        medicoRepository.save(medico);

        log.info("Médico registrado con éxito: {}", medico.getNombre());
        return medicoMapper.entidadAResponse(medico);

    }

    @Override
    public MedicoResponse actualizar(MedicoRequest request, Long id) {
        log.info("Actualizando médico con id {}", id);
        Medico medico = obtenerMedicoActivoOException(id);
        
        medicoTieneCitasAsignadas(id);
        
        validarCambiosUnicos(request, medico);

        EspecialidadMedico especialidad =
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad());

        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                especialidad
        );

        log.info("México actualizado con éxito {}", id);
        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long IdDisponibilidad) {
    	Medico medico = obtenerMedicoActivoOException(idMedico);
    	
    	DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico.obtenerDisponibilidadPorCodigo(IdDisponibilidad);
    	
    	if(medico.getDisponibilidad() == nuevaDisponibilidad)
    		return;
    	
    	DisponibilidadMedico anteriorDisponibilidad = medico.getDisponibilidad();
    	
    	medico.setDisponibilidad(nuevaDisponibilidad);
    	
    	log.info("Disponibilidad del médico con id {} cambió de {} a {}",
    			idMedico, anteriorDisponibilidad, nuevaDisponibilidad);
    }

    @Override
    public void eliminar(Long id) {
    	Medico medico = obtenerMedicoActivoOException(id);
        log.info("Eliminando médico con ID {}", id);
        
        
       medicoTieneCitasAsignadas(id);
          
      medico.eliminar();
      log.info("Médico con id {} ha sido eliminado", id);

    }


    private Medico obtenerMedicoActivoOException(Long id){
        log.info("Buscando médico con estado {} con id: {}", EstadoRegistro.ACTIVO, id);
        return medicoRepository.findByIdAndEstado(id, EstadoRegistro.ACTIVO).orElseThrow(() ->
        new RecursoNoEncontradoException("Médico no encontrado con el id: " + id));
        
    }

    private void validarEmailUnico(String email) {
        if (medicoRepository.existsByEmailIgnoreCaseAndEstado(
                email, EstadoRegistro.ACTIVO)) {

            throw new IllegalArgumentException(
                "Ya existe un médico registrado con el email: " + email);
        }
    }

    private void validarTelefonoUnico(String telefono){
        if(medicoRepository.existsByTelefonoAndEstado(
                telefono, EstadoRegistro.ACTIVO)) {
            throw new IllegalArgumentException(
                "Ya existe un médico registrado con el teléfono: " + telefono);
        }
    }

    private void validarCedulaUnica(String cedula){
        if(medicoRepository.existsByCedulaProfesionalAndEstado(
                cedula, EstadoRegistro.ACTIVO)) {

            throw new IllegalArgumentException(
                "Ya existe un médico registrado con la cédula: " + cedula);
        }
    }

    private void validarCambiosUnicos(MedicoRequest request, Medico medico) {

        Long id = medico.getId();

        if (!medico.getEmail().equalsIgnoreCase(request.email()) &&
            medicoRepository.existsByEmailIgnoreCaseAndIdNotAndEstado(
                    request.email(), id, EstadoRegistro.ACTIVO)) {
            throw new IllegalArgumentException(
                    "Ya existe un médico registrado con el email: " + request.email());
        }

        if (!medico.getTelefono().equals(request.telefono()) &&
            medicoRepository.existsByTelefonoAndIdNotAndEstado(
                    request.telefono(), id, EstadoRegistro.ACTIVO)) {
            throw new IllegalArgumentException(
                    "Ya existe un médico registrado con el teléfono: " + request.telefono());
        }

        if (!medico.getCedulaProfesional().equalsIgnoreCase(request.cedulaProfesional()) &&
            medicoRepository.existsByCedulaProfesionalAndIdNotAndEstado(
                    request.cedulaProfesional(), id, EstadoRegistro.ACTIVO)) {
            throw new IllegalArgumentException(
                    "Ya existe un médico registrado con la cédula: " + request.cedulaProfesional());
        }
        
        }
    
    private void medicoTieneCitasAsignadas(Long id) {
    	citaClient.medicoTieneCitasAsignadas(id);
    }
}

