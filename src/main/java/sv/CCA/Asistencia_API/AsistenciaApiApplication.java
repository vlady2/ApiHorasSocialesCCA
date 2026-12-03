package sv.CCA.Asistencia_API;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AsistenciaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AsistenciaApiApplication.class, args);
    }
}