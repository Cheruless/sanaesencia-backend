package cl.sanaesencia.common.error;

/**
 * 404: el recurso pedido no existe.
 */
public class RecursoNoEncontradoException extends ApiException {

    public RecursoNoEncontradoException(String mensaje) {
        super("RECURSO_NO_ENCONTRADO", mensaje, 404);
    }
}
