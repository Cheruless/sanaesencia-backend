package cl.sanaesencia.common.error;

/**
 * Excepción base con código de negocio para las respuestas de error.
 */
public class ApiException extends RuntimeException {

    private final String codigo;
    private final int estadoHttp;

    public ApiException(String codigo, String mensaje, int estadoHttp) {
        super(mensaje);
        this.codigo = codigo;
        this.estadoHttp = estadoHttp;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }
}
