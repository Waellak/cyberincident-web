package com.example.cyberincident;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/incidents")
public class IncidentController {
    public record Incident(long id, String title, String severity, String status, String category, String description, String createdAt) {}
    public record Input(String title, String severity, String status, String category, String description) {}
    private final ObjectMapper mapper;
    private final Path file;
    private final List<Incident> incidents;
    private long nextId;

    public IncidentController(ObjectMapper mapper, @Value("${incident.data-file:data/incidents.json}") String path) throws IOException {
        this.mapper = mapper;
        this.file = Path.of(path).toAbsolutePath();
        if (Files.exists(file)) {
            incidents = new ArrayList<>(mapper.readValue(file.toFile(), new TypeReference<List<Incident>>() {}));
        } else {
            incidents = new ArrayList<>(List.of(
                new Incident(1,"Suspicious login attempts","HIGH","INVESTIGATING","Identity","Repeated failed logins detected on a demo account.",Instant.now().toString()),
                new Incident(2,"Phishing email reported","MEDIUM","OPEN","Phishing","A suspicious email was reported by an employee.",Instant.now().toString()),
                new Incident(3,"Endpoint alert reviewed","LOW","RESOLVED","Endpoint","Demo alert investigated and closed.",Instant.now().toString())));
        }
        nextId = incidents.stream().mapToLong(Incident::id).max().orElse(0) + 1;
    }
    @GetMapping public synchronized List<Incident> list() { return List.copyOf(incidents); }
    @GetMapping("/{id}") public synchronized Incident find(@PathVariable long id) {
        return incidents.stream().filter(i -> i.id() == id).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public synchronized Incident create(@RequestBody Input input) throws IOException {
        validate(input);
        Incident item = new Incident(nextId++, input.title().trim(), input.severity(), input.status(), input.category().trim(), description(input), Instant.now().toString());
        var updated = new ArrayList<>(incidents); updated.add(item); save(updated); return item;
    }
    @PutMapping("/{id}") public synchronized Incident update(@PathVariable long id, @RequestBody Input input) throws IOException {
        validate(input); Incident old = find(id);
        Incident item = new Incident(id, input.title().trim(), input.severity(), input.status(), input.category().trim(), description(input), old.createdAt());
        var updated = new ArrayList<>(incidents); updated.set(updated.indexOf(old), item); save(updated); return item;
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@PathVariable long id) throws IOException {
        var updated = new ArrayList<>(incidents); updated.remove(find(id)); save(updated);
    }
    private static String description(Input input) { return input.description() == null ? "" : input.description().trim(); }
    private static void validate(Input input) {
        if (input == null || input.title() == null || input.title().isBlank() || input.title().length() > 120 || input.severity() == null || !Set.of("LOW","MEDIUM","HIGH","CRITICAL").contains(input.severity()) || input.status() == null || !Set.of("OPEN","INVESTIGATING","RESOLVED").contains(input.status()) || input.category() == null || input.category().isBlank() || input.category().length() > 60 || description(input).length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid incident fields");
        }
    }
    private void save(List<Incident> updated) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "incidents-", ".tmp");
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), updated);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            incidents.clear(); incidents.addAll(updated);
        } finally { Files.deleteIfExists(temporary); }
    }
}
