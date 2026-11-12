package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.repositories.CarritoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarritoCleanupService {

    private final CarritoRepository carritoRepository;

    // No tenía idea de que existía en Spring una notación para programar ejecuciones.
    // Se ejecuta todos los días a las 3:00 a.m.
    @Scheduled(cron = "0 0 3 * * ?", zone = "America/Santiago")
    @Transactional
    public void limpiarCarritosAbandonados() {
        log.info("Iniciando limpieza de carritos abandonados...");

        // Define tu regla de negocio: ¿Carritos inactivos por más de 7 días?
        LocalDateTime limite = LocalDateTime.now().minusDays(7);

        carritoRepository.deleteByFechaActualizacionBefore(limite);

        log.info("Limpieza finalizada.");
    }
}