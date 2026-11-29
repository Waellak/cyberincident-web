package com.example.cyberincident;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class IncidentControllerTest {
    @TempDir Path directory;
    @Test void createsUpdatesAndPersistsIncident() throws Exception {
        String path = directory.resolve("incidents.json").toString();
        var controller = new IncidentController(new ObjectMapper(), path);
        var incident = controller.create(new IncidentController.Input("Test alert", "LOW", "OPEN", "Network", "Test"));
        controller.update(incident.id(), new IncidentController.Input("Test alert", "LOW", "RESOLVED", "Network", "Test"));
        var restarted = new IncidentController(new ObjectMapper(), path);
        assertEquals("RESOLVED", restarted.find(incident.id()).status());
        restarted.delete(incident.id());
        assertEquals(3, restarted.list().size());
    }
    @Test void rejectsInvalidSeverity() throws Exception {
        var controller = new IncidentController(new ObjectMapper(), directory.resolve("invalid.json").toString());
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> controller.create(new IncidentController.Input("Alert", "INVALID", "OPEN", "Network", "")));
    }
}
