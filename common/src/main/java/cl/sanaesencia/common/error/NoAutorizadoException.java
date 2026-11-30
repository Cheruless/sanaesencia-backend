package cl.sanaesencia.common.error;

/**
 * 401/403: falta autenticación o el paciente no tiene permiso.
 */
public class NoAutorizadoException extends ApiException {

    public NoAutorizadoException(String mensaje) {
        super("NO_AUTORIZADO", mensaje, 401);
    }

    public NoAutorizadoException(String codigo, String mensaje, int estadoHttp) {
        super(codigo, mensaje, estadoHttp);
    }
}
