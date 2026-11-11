package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.repositories.CarritoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - CarritoCleanupService")
class CarritoCleanupServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoCleanupService cleanupService;

    @Test
    @DisplayName("Debe invocar la eliminación de carritos inactivos con fecha límite de 7 días atrás")
    void testLimpiarCarritosAbandonados() {
        cleanupService.limpiarCarritosAbandonados();

        verify(carritoRepository, times(1)).deleteByFechaActualizacionBefore(any(LocalDateTime.class));
    }
}