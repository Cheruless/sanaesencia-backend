package cl.sanaesencia.common.seguridad;

/**
 * Validación del RUT chileno con el algoritmo módulo 11.
 * El RUN se guarda como número y el dígito verificador como un carácter (0-9 o K).
 */
public final class RutUtil {

    private RutUtil() {
    }

    /**
     * Calcula el dígito verificador de un RUN usando módulo 11.
     * Devuelve '0'-'9' o 'K'.
     */
    public static char calcularDv(long runNumero) {
        int multiplicador = 2;
        int suma = 0;
        long resto = runNumero;
        while (resto > 0) {
            int digito = (int) (resto % 10);
            suma += digito * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
            resto /= 10;
        }
        int dv = 11 - (suma % 11);
        if (dv == 11) return '0';
        if (dv == 10) return 'K';
        return (char) ('0' + dv);
    }

    /**
     * Indica si el dígito verificador corresponde al RUN.
     */
    public static boolean validarDv(long runNumero, String runDv) {
        if (runDv == null || runDv.length() != 1) return false;
        char esperado = calcularDv(runNumero);
        char entregado = Character.toUpperCase(runDv.charAt(0));
        return esperado == entregado;
    }
}
