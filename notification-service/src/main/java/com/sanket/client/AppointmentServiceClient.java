package com.sanket.client;

import com.sanket.dto.AppointmentDTO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import java.util.List;

@Path("/appointments")
@RegisterRestClient(configKey = "appointment-service")
@Produces(MediaType.APPLICATION_JSON)
public interface AppointmentServiceClient {

    @GET
    @Path("/upcoming-tomorrow")
    List<AppointmentDTO> getUpcomingTomorrowAppointments();
}
