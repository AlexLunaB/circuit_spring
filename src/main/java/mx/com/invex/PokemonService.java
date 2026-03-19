
package mx.com.invex;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

// El configKey nos servirá para enlazar la URL base en el properties
@RegisterRestClient(configKey = "pokemon-api")
@Path("/api/v2")
public interface PokemonService {

    @GET
    @Path("/pokemon/{id}")
    String getPokemonById(@PathParam("id") String id);
}