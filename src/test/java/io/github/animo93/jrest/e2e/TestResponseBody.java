package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.animo93.jrest.api.APIResponse;
import io.github.animo93.jrest.api.JRest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestResponseBody {

    private static WireMockServer wireMockServer;
    private static String baseUrl;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = EchoWireMockSupport.start();
        // GsonConverter deserializes APIResponse<String> with Gson, so stub a JSON string payload.
        wireMockServer.stubFor(get(urlPathEqualTo("/get"))
                .willReturn(okJson("\"hello world\"")));
        baseUrl = wireMockServer.baseUrl();
    }

    @AfterAll
    static void stopWireMock() {
        EchoWireMockSupport.stop(wireMockServer);
    }

    @Test
    public void testResponseBodyAsString() throws Exception {
        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);

        final APIResponse<String> response = testInterface.responseAsString();
        assertNotNull(response.response());
        assertEquals("hello world", response.response());
    }
}
