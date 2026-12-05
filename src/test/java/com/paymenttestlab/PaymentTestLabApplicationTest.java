package com.paymenttestlab;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba basica de preparacion: comprueba que el contexto Spring puede iniciar.
 * NO sustituye las pruebas funcionales A/B/C que se agregaran despues.
 */
@SpringBootTest
class PaymentTestLabApplicationTest {
    @Test
    void contextoSpringSeIniciaSinErrores() {
        // La comprobacion es que @SpringBootTest carga sin lanzar excepciones.
    }
}
