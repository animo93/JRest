package io.github.animo93.jrest.e2e;

import com.sun.net.httpserver.HttpServer;
import io.github.animo93.jrest.api.APIResponse;
import io.github.animo93.jrest.api.HTTP_METHOD;
import io.github.animo93.jrest.api.JRest;
import io.github.animo93.jrest.api.annotation.Path;
import io.github.animo93.jrest.api.annotation.Query;
import io.github.animo93.jrest.api.annotation.REQUEST;
import io.github.animo93.jrest.api.annotation.URL;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RuntimeUrlTest {
    public interface Requests {
        @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
        APIResponse<Void> get(@URL String path);

        @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
        APIResponse<Void> search(@Query("q") String query, @URL String path);

        @REQUEST(endpoint = "/items/{id}", type = HTTP_METHOD.GET)
        APIResponse<Void> item(@Path("id") String id);

        @REQUEST(endpoint = "/fixed", type = HTTP_METHOD.GET)
        APIResponse<Void> conflict(@URL String path);

        @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
        APIResponse<Void> duplicate(@URL String first, @URL String second);

        @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
        APIResponse<Void> wrongType(@URL int id);

        @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
        APIResponse<Void> mixed(@URL String path, @Path("id") String id);
    }

    @Test
    public void resolvesEachCallAgainstTheConfiguredBase() throws Exception {
        var target = new AtomicReference<String>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                target.set(exchange.getRequestURI().toString());
                exchange.sendResponseHeaders(204, -1);
            }
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort() + "/api";
            Requests api = new JRest.APIBuilder(base).build(Requests.class);
            api.get("groups/1");
            assertEquals("/api/groups/1", target.get());
            api.search("a b", "/groups/2?tag=x%2Fy");
            assertEquals("/api/groups/2?tag=x%2Fy&q=a+b", target.get());
            api.search("c", "groups?");
            assertEquals("/api/groups?q=c", target.get());
            api.item("3");
            assertEquals("/api/items/3", target.get());

            Requests trailingSlash = new JRest.APIBuilder(base + "/").build(Requests.class);
            trailingSlash.search("test", "/groups");
            assertEquals("/api/groups?q=test", target.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    public void rejectsInvalidOrAmbiguousPathsBeforeSending() {
        Requests api = new JRest.APIBuilder("http://127.0.0.1:1").build(Requests.class);
        assertThrows(IllegalArgumentException.class, () -> api.get(null));
        assertThrows(IllegalArgumentException.class, () -> api.get(" "));
        assertThrows(IllegalArgumentException.class, () -> api.get("http://127.0.0.1:2/other"));
        assertThrows(IllegalArgumentException.class, () -> api.get("//127.0.0.1:2/other"));
        assertThrows(IllegalArgumentException.class, () -> api.get("items#fragment"));
        assertThrows(IllegalArgumentException.class, () -> api.wrongType(2));
        assertThrows(IllegalArgumentException.class, () -> api.mixed("items", "3"));
        assertThrows(IllegalArgumentException.class, () -> api.conflict("items"));
        assertThrows(IllegalArgumentException.class, () -> api.duplicate("items", "groups"));
    }
}
