package cl.duoc.msusuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MsUsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsUsuariosApplication.class, args);
    }
    /*TODO: averiguar sobre la generación de passwords en los inicios de microservicios del estilo:
       Using generated security password: ef90522f-e023-4c89-bcc0-7d966e234aaf
       This generated password is for development use only. Your security configuration must be updated before running your application in production.
    * */

}
