package mx.com.invex;

import io.quarkus.logging.Log;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@RegisterRestClient(baseUri = "http://localhost:8005")
public interface PythonServiceClient {

    @GET
    @Path("/api/flaky-service")
    @Timeout(500) // Si tarda más de 500ms, falla
    @Retry(maxRetries = 3, delay = 200) // Reintenta 3 veces con 200ms de pausa
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 5000)
    // Si 2 de 4 fallan (50%), abre el circuito por 5 segundos
    @Fallback(fallbackMethod = "fallbackResponse") // Plan B si todo falla
    String getFlakyData();

    default String fallbackResponse() {
        Log.error("Fallback activado debido a fallos en el servicio flaky-service");
        return "{\"status\": \"fallback\", \"message\": \"Circuito abierto o fallos superados. Respuesta por defecto.\"}";
    }
}