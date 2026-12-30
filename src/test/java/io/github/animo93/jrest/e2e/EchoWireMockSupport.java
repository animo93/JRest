package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.extension.ResponseDefinitionTransformerV2;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.http.HttpHeader;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import com.github.tomakehurst.wiremock.standalone.MappingsSource;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import com.github.tomakehurst.wiremock.stubbing.StubMappings;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/**
 * Starts a local WireMock server that mirrors the postman-echo responses used by the e2e tests
 * so the suite runs offline without depending on a third-party service.
 */
final class EchoWireMockSupport {
    private static final String ECHO_TRANSFORMER = "echo-response-transformer";
    private static final Gson GSON = new Gson();
    private static final MappingsSource NO_OP_MAPPINGS_SOURCE = new MappingsSource() {
        @Override
        public void save(List<StubMapping> stubMappings) {}

        @Override
        public void save(StubMapping stubMapping) {}

        @Override
        public void remove(StubMapping stubMapping) {}

        @Override
        public void removeAll() {}

        @Override
        public void loadMappingsInto(StubMappings stubMappings) {}
    };

    private EchoWireMockSupport() {
    }

    static WireMockServer start() {
        WireMockServer server = new WireMockServer(
                options()
                        .dynamicPort()
                        .templatingEnabled(false)
                        .mappingSource(NO_OP_MAPPINGS_SOURCE)
                        .extensions(new EchoResponseTransformer())
        );
        server.start();
        server.stubFor(get(urlPathEqualTo("/get"))
                .willReturn(aResponse().withTransformers(ECHO_TRANSFORMER)));
        server.stubFor(post(urlPathEqualTo("/post"))
                .willReturn(aResponse().withTransformers(ECHO_TRANSFORMER)));
        server.stubFor(get(urlPathEqualTo("/fail"))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
        return server;
    }

    static void stop(WireMockServer server) {
        if (server != null) {
            server.stop();
        }
    }

    private static final class EchoResponseTransformer implements ResponseDefinitionTransformerV2 {
        @Override
        public String getName() {
            return ECHO_TRANSFORMER;
        }

        @Override
        public boolean applyGlobally() {
            return false;
        }

        @Override
        public ResponseDefinition transform(ServeEvent serveEvent) {
            var request = serveEvent.getRequest();
            Map<String, Object> payload = new LinkedHashMap<>();
            Map<String, String> headers = new LinkedHashMap<>();
            for (HttpHeader header : request.getHeaders().all()) {
                if (!header.values().isEmpty()) {
                    headers.put(header.key().toLowerCase(Locale.ROOT), header.firstValue());
                }
            }
            payload.put("headers", headers);

            String url = request.getUrl();
            int queryStart = url.indexOf('?');
            if (queryStart >= 0 && queryStart + 1 < url.length()) {
                payload.put("args", parseQuery(url.substring(queryStart + 1)));
            } else {
                payload.put("args", Map.of());
            }

            String body = request.getBodyAsString();
            if (body != null && !body.isBlank()) {
                JsonElement parsed = JsonParser.parseString(body);
                payload.put("data", parsed);
            }

            return WireMock.okJson(GSON.toJson(payload)).build();
        }

        private static Map<String, String> parseQuery(String rawQuery) {
            Map<String, String> args = new LinkedHashMap<>();
            for (String pair : rawQuery.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int eq = pair.indexOf('=');
                String rawKey = eq >= 0 ? pair.substring(0, eq) : pair;
                String rawVal = eq >= 0 ? pair.substring(eq + 1) : "";
                String key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
                String val = URLDecoder.decode(rawVal, StandardCharsets.UTF_8);
                args.put(key, val);
            }
            return args;
        }
    }
}
