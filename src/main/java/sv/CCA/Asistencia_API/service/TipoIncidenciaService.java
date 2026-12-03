/*
obsoleta
package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroTipoIncidenciaRequest;
import sv.CCA.Asistencia_API.entity.TipoIncidencia;
import sv.CCA.Asistencia_API.repository.TipoIncidenciaRepository;

@Service
public class TipoIncidenciaService {

    private final TipoIncidenciaRepository tipoIncidenciaRepository;

    public TipoIncidenciaService(TipoIncidenciaRepository tipoIncidenciaRepository) {
        this.tipoIncidenciaRepository = tipoIncidenciaRepository;
    }

    @Transactional(readOnly = true)
    public List<TipoIncidencia> listar() {
        return tipoIncidenciaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TipoIncidencia buscarPorId(Long id) {
        return tipoIncidenciaRepository.findById(id).orElse(null);
    }

    @Transactional
    public TipoIncidencia guardar(RegistroTipoIncidenciaRequest solicitud) {
        String nivelGravedad = solicitud.nivelGravedad().trim().toLowerCase(Locale.ROOT);

        if (tipoIncidenciaRepository.existsByNivelGravedad(nivelGravedad)) {
            throw new IllegalArgumentException("El nivel de grabedad ya fue registrado.");
        }

        TipoIncidencia tIncidencia = new TipoIncidencia();
        tIncidencia.setNivelGravedad(solicitud.nivelGravedad() == null || solicitud.nivelGravedad().isBlank() ? null : solicitud.nivelGravedad().trim());
        tIncidencia.setRequiereContactoUrgente(true);
        
        return tipoIncidenciaRepository.save(tIncidencia);
    }
}*/