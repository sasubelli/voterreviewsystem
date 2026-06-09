package com.voterreview.sir.service;

import com.voterreview.sir.config.SirProperties;
import com.voterreview.sir.domain.VoterRecord;
import com.voterreview.sir.dto.DeathRegistryFinding;
import java.net.URI;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class DeathRegistryVerificationEngine {

    private final SirProperties properties;
    private final RestClient restClient;

    public DeathRegistryVerificationEngine(SirProperties properties, RestClient deathRegistryRestClient) {
        this.properties = properties;
        this.restClient = deathRegistryRestClient;
    }

    public @NonNull List<@NonNull DeathRegistryFinding> verify(@NonNull VoterRecord record) {
        ThreadFactory virtualThreads = Thread.ofVirtual().name("death-registry-", 0).factory();
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<DeathRegistryFinding>allSuccessfulOrThrow(),
                config -> config.withName("death-registry-scope").withThreadFactory(virtualThreads))) {
            for (String endpoint : properties.deathRegistry().endpoints()) {
                scope.fork(() -> checkEndpoint(record, endpoint));
            }
            return scope.join().map(StructuredTaskScope.Subtask::get).toList();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Death registry verification interrupted", ex);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Death registry verification failed", ex);
        }
    }

    private @NonNull DeathRegistryFinding checkEndpoint(@NonNull VoterRecord record, @NonNull String endpoint) {
        URI uri = URI.create(endpoint + "?epicNumber=" + record.getEpicNumber());
        Boolean suspected = restClient.get()
                .uri(uri)
                .retrieve()
                .body(Boolean.class);
        return new DeathRegistryFinding(record.getVoterId(), endpoint, Boolean.TRUE.equals(suspected));
    }
}
