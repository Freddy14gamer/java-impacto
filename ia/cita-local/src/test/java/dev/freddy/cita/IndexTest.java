package dev.freddy.cita;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class IndexTest {
    Index manual() throws Exception { return new Index(Files.readAllLines(Path.of("manual.tsv"))); }

    @Test void citesRelevantPassageDespiteWrongNumber() throws Exception {
        var top = manual().search("préstamo de libros 3 días").getFirst();
        assertEquals("BIB-01",top.id());
        assertEquals(Set.of("3"),top.missingNumbers());
    }

    @Test void negation() throws Exception {
        assertTrue(manual().search("laboratorio acepta reservas los domingos").getFirst().negationChanged());
    }

    @Test void insufficientEvidence() throws Exception {
        assertTrue(manual().search("vuelos internacionales").isEmpty());
        assertTrue(manual().search("7").isEmpty());
    }

    @Test void exactPassage() throws Exception {
        assertFalse(manual().search("prestamo de libros 7 dias").getFirst().review());
    }

    @Test void ambiguousQuantities() {
        var index = new Index(List.of("A\tSalas 3 y equipos 7"));
        assertTrue(index.search("salas 7").getFirst().ambiguousNumber());
    }

    @Test void duplicateId() {
        assertThrows(IllegalArgumentException.class, () -> new Index(List.of("A\tuno","A\tdos")));
    }

    @Test void localApiAndLimits() throws Exception {
        var server = Cita.server(manual(),0);
        try (var client = HttpClient.newHttpClient()) {
            URI url = URI.create("http://127.0.0.1:"+server.getAddress().getPort()+"/evidence");
            var builder = HttpRequest.newBuilder(url);
            var body = HttpResponse.BodyHandlers.ofString();
            assertEquals(405,client.send(builder.GET().build(),body).statusCode());
            var request = builder.POST(HttpRequest.BodyPublishers.ofString("biblioteca libros 10 días")).build();
            assertTrue(client.send(request,body).body().contains("BIB-01"));
            var large = builder.POST(HttpRequest.BodyPublishers.ofString("a".repeat(8193))).build();
            assertEquals(413,client.send(large,body).statusCode());
        } finally { server.stop(0); }
    }
}
