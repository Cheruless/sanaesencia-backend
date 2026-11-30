package cl.sanaesencia.clinica.servicio;

import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente del auth-service: verifica que el paciente exista antes de operar sus citas.
 * El token JWT recibido se reenvía tal cual en el header Authorization.
 */
@Service
public class AuthCliente {

    private final RestTemplate restTemplate;
    private final String authServiceUrl;

    public AuthCliente(RestTemplate restTemplate,
                       @Value("${auth.service.url:http://localhost:8081}") String authServiceUrl) {
        this.restTemplate = restTemplate;
        this.authServiceUrl = authServiceUrl;
    }

    /** Llama a GET /interno/pacientes/{id} del auth-service. */
    public void verificarPaciente(UUID pacienteId, String tokenAutorizacion) {
        String url = authServiceUrl + "/interno/pacientes/" + pacienteId;
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.set(HttpHeaders.AUTHORIZATION, tokenAutorizacion);
        try {
            restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(cabeceras), Void.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("Paciente no existe");
        } catch (ResourceAccessException ex) {
            throw new DatosInvalidosException(
                    "No se pudo verificar el paciente: el servicio de autenticación no está disponible");
        } catch (RestClientResponseException ex) {
            throw new DatosInvalidosException(
                    "No se pudo verificar el paciente: respuesta inesperada del servicio de autenticación");
        }
    }
}
