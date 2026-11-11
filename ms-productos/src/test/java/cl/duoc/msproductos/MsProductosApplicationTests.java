package cl.duoc.msproductos;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Deshabilitado en tests unitarios locales sin base de datos Docker activa")
class MsProductosApplicationTests {

    @Test
    void contextLoads() {
    }

}
