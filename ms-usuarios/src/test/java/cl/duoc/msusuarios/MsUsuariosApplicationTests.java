package cl.duoc.msusuarios;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Deshabilitado en tests unitarios locales sin base de datos Docker activa")
class MsUsuariosApplicationTests {

    @Test
    void contextLoads() {
    }

}
