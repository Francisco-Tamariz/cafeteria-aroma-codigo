package com.cafeteria.service;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.pattern.singleton.CafeteriaConfig;
import com.cafeteria.repository.ClienteRepository;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Servicio de negocio para administración de clientes y programa de fidelidad.
 */
@ApplicationScoped
@Slf4j
public class ClienteService {

    @Inject
    private ClienteRepository clienteRepository;

    public ClienteService() {
        // Constructor requerido por CDI.
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public List<Cliente> listarActivos() {
        return clienteRepository.findActivos();
    }

    public Cliente buscarPorId(Long id) {
        ValidationUtils.requireNotNull(id, "id");
        return clienteRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado con ID " + id, 404));
    }

    @Transactional
    public Cliente crear(String nombre, String correo, String telefono, TipoMembresia membresia) {
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanCorreo = ValidationUtils.requireEmail(correo);
        String cleanTelefono = ValidationUtils.requirePhone(telefono);

        if (clienteRepository.findByCorreo(cleanCorreo).isPresent()) {
            throw new BusinessException("Ya existe un cliente registrado con el correo " + cleanCorreo, 409);
        }

        Cliente cliente = Cliente.builder()
                .nombre(cleanNombre)
                .correo(cleanCorreo)
                .telefono(cleanTelefono)
                .tipoMembresia(membresia != null ? membresia : TipoMembresia.REGULAR)
                .puntosFidelidad(0)
                .activo(Boolean.TRUE)
                .build();

        Cliente guardado = clienteRepository.save(cliente);
        log.info("Cliente registrado. id={}, correo={}", guardado.getId(), guardado.getCorreo());
        return guardado;
    }

    @Transactional
    public Cliente actualizar(Long id, String nombre, String correo, String telefono,
                              TipoMembresia membresia, Boolean activo) {
        Cliente existente = buscarPorId(id);

        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanCorreo = ValidationUtils.requireEmail(correo);
        String cleanTelefono = ValidationUtils.requirePhone(telefono);

        clienteRepository.findByCorreo(cleanCorreo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe otro cliente con el correo " + cleanCorreo, 409);
                });

        existente.setNombre(cleanNombre);
        existente.setCorreo(cleanCorreo);
        existente.setTelefono(cleanTelefono);
        if (membresia != null) {
            existente.setTipoMembresia(membresia);
        }
        if (activo != null) {
            existente.setActivo(activo);
        }

        return clienteRepository.save(existente);
    }

    /**
     * Acumula puntos de fidelidad y actualiza automáticamente el nivel de membresía
     * según los umbrales definidos en el Singleton {@link CafeteriaConfig}.
     */
    @Transactional
    public Cliente acumularPuntos(Long clienteId, int puntosGanados) {
        if (puntosGanados <= 0) {
            return buscarPorId(clienteId);
        }
        Cliente cliente = buscarPorId(clienteId);
        int totalPuntos = (cliente.getPuntosFidelidad() != null ? cliente.getPuntosFidelidad() : 0) + puntosGanados;
        cliente.setPuntosFidelidad(totalPuntos);

        CafeteriaConfig config = CafeteriaConfig.getInstance();
        if (totalPuntos >= config.getUmbralVip()) {
            cliente.setTipoMembresia(TipoMembresia.VIP);
        } else if (totalPuntos >= config.getUmbralFrecuente()
                && cliente.getTipoMembresia() == TipoMembresia.REGULAR) {
            cliente.setTipoMembresia(TipoMembresia.FRECUENTE);
        }

        return clienteRepository.save(cliente);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscarPorId(id);
        clienteRepository.delete(cliente);
        log.info("Cliente eliminado. id={}", id);
    }
}
