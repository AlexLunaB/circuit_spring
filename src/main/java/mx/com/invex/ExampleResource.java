package mx.com.invex;

import io.quarkus.logging.Log;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/api/quarkus")
public class ExampleResource {

    @Inject
    @RestClient
    PythonServiceClient pythonClient;

    @Inject
    FaultToleranceEventsLogger logger;

    private int attemptCounter = 0;

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    public String testResilience() {
        attemptCounter = 0;
        Log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        Log.info("📞 INICIANDO LLAMADA al servicio Python flaky-service");
        Log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        try {
            String response = pythonClient.getFlakyData();
            Log.info("✅ RESPUESTA EXITOSA del servicio Python");
            Log.debug("Contenido de respuesta: " + response);
            logger.logSuccess();
            return response;
        } catch (CircuitBreakerOpenException e) {
            logger.logCircuitBreakerOpen();
            Log.error("❌ CIRCUIT BREAKER ABIERTO - " + e.getMessage());
            throw e;
        } catch (TimeoutException e) {
            logger.logTimeout();
            logger.logFailure();
            Log.error("❌ TIMEOUT - " + e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.logFailure();
            Log.error("❌ ERROR al llamar al servicio Python: " + e.getMessage());
            Log.debug("Stack trace completo:", e);
            throw e;
        }
    }

    @GET
    @Path("/test2")
    @Produces(MediaType.APPLICATION_JSON)
    @RunOnVirtualThread // ¡La magia de Java 21 sucede aquí!
    public String testEndpoint() {
        String threadName = Thread.currentThread().getName();

        // Simulación básica para ver el rendimiento puro del framework
        // Si quieres probar el Circuit Breaker, cambia el return por: return pythonClient.getFlakyData();
        return String.format("{\"status\": \"ok\", \"framework\": \"Quarkus 3.27\", \"thread\": \"%s\"}", threadName);
    }

    @GET
    @Path("/stress")
    @Produces(MediaType.TEXT_PLAIN)
    public String stressTest() {
        double result = 0;
        for (int i = 0; i < 500000; i++) {
            result += Math.sqrt(i);
        }
        return "Quarkus OK: " + result;
    }
    // Inyectamos la interfaz que creamos en el paso 1
    @Inject
    @RestClient
    PokemonService pokemonService;


    @GET
    @Path("/pokemon")
    @Produces(MediaType.APPLICATION_JSON)
    @RunOnVirtualThread
    public String fetchPokemon() {

        return pokemonService.getPokemonById("25"); // Pedimos a Pikachu
    }
}
