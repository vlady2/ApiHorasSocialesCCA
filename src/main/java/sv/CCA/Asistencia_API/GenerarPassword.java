/*package sv.CCA.Asistencia_API;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarPassword {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

        String password = "12345";

        String passwordHash = encoder.encode(password);

        System.out.println("Contraseña: " + password);
        System.out.println("Hash generado: " + passwordHash);

        System.out.println(
            "¿Coincide?: " +
            encoder.matches(password, passwordHash)
        );
    }
}*/