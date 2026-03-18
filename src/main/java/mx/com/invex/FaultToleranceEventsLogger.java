package mx.com.invex;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;

@ApplicationScoped
public class FaultToleranceEventsLogger {

    private int consecutiveFailures = 0;
    private int consecutiveSuccesses = 0;

    public void logRetry(int attempt) {
        Log.warn("🔄 RETRY - Intento #" + attempt + " - Reintentando llamada...");
    }

    public void logTimeout() {
        Log.error("⏱️ TIMEOUT - La llamada excedió el tiempo límite de 500ms");
    }

    public void logCircuitBreakerOpen() {
        Log.error("🔴 CIRCUIT BREAKER ABIERTO - Bloqueando llamadas por fallas consecutivas");
    }

    public void logSuccess() {
        consecutiveFailures = 0;
        consecutiveSuccesses++;
        if (consecutiveSuccesses == 1) {
            Log.info("🟢 CIRCUIT BREAKER CERRADO - Servicio funcionando normalmente");
        }
    }

    public void logFailure() {
        consecutiveSuccesses = 0;
        consecutiveFailures++;
        Log.warn("⚠️ FALLA #" + consecutiveFailures + " - Acumulando fallas");
    }
}
