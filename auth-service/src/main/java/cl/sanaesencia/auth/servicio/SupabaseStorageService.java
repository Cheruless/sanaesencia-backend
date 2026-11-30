package cl.sanaesencia.auth.servicio;

import cl.sanaesencia.common.error.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Cliente mínimo de Supabase Storage para subir y borrar fotos de perfil.
 * Usa WebClient (webflux) porque la API de Supabase es HTTP simple.
 */
@Service
public class SupabaseStorageService {

    private final WebClient webClient;
    private final String url;
    private final String serviceRoleKey;
    private final String bucket;

    public SupabaseStorageService(@Value("${supabase.url:}") String url,
                                  @Value("${supabase.service-role-key:}") String serviceRoleKey,
                                  @Value("${supabase.bucket:fotos-pacientes}") String bucket) {
        String base = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        this.url = base;
        this.webClient = WebClient.builder().baseUrl(base).build();
        this.serviceRoleKey = serviceRoleKey;
        this.bucket = bucket;
    }

    /**
     * Sube el archivo al bucket y devuelve su URL pública.
     * Si Supabase no está configurado lanza error 503.
     */
    public String subir(String nombreArchivo, byte[] contenido, String contentType) {
        verificarConfigurado();
        webClient.post()
                .uri("/storage/v1/object/{bucket}/{nombre}", bucket, nombreArchivo)
                .header("Authorization", "Bearer " + serviceRoleKey)
                .header("Content-Type", contentType)
                .bodyValue(contenido)
                .retrieve()
                .toBodilessEntity()
                .block();
        return url + "/storage/v1/object/public/" + bucket + "/" + nombreArchivo;
    }

    /** Borra el archivo del bucket. */
    public void eliminar(String nombreArchivo) {
        verificarConfigurado();
        webClient.delete()
                .uri("/storage/v1/object/{bucket}/{nombre}", bucket, nombreArchivo)
                .header("Authorization", "Bearer " + serviceRoleKey)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    private void verificarConfigurado() {
        if (url == null || url.isBlank()) {
            throw new ApiException("SUPABASE_NO_CONFIGURADO",
                    "Supabase Storage no está configurado", 503);
        }
    }
}
