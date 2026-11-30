package cl.sanaesencia.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.sanaesencia.common.seguridad.RutUtil;
import org.junit.jupiter.api.Test;

class RutUtilTest {

    @Test
    void dvDe20781681EsSiete() {
        assertEquals('7', RutUtil.calcularDv(20_781_681));
    }

    @Test
    void validarDvAceptaRutCorrecto() {
        assertTrue(RutUtil.validarDv(20_781_681, "7"));
        assertTrue(RutUtil.validarDv(20_781_681, "7"));
    }

    @Test
    void validarDvRechazaRutIncorrecto() {
        assertFalse(RutUtil.validarDv(20_781_681, "8"));
        assertFalse(RutUtil.validarDv(20_781_681, null));
        assertFalse(RutUtil.validarDv(20_781_681, "77"));
    }

    @Test
    void dvDiezEsK() {
        // 6 es un RUN cuyo dígito verificador resulta 10 → se representa como 'K'.
        assertEquals('K', RutUtil.calcularDv(6));
    }
}
