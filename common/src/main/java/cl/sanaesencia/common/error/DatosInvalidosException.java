package cl.sanaesencia.common.error;

/**
 * 400: los datos enviados por el cliente no son válidos.
 */
public class DatosInvalidosException extends ApiException {

    public DatosInvalidosException(String codigo, String mensaje) {
        super(codigo, mensaje, 400);
    }

    public DatosInvalidosException(String mensaje) {
        super("DATOS_INVALIDOS", mensaje, 400);
    }
}
