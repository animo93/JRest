package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.animo93.jrest.api.JRest;
import io.github.animo93.jrest.api.APIResponse;
import org.apache.commons.codec.binary.Base64;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class AuthenticationTest {

    private static WireMockServer wireMockServer;
    private static String baseUrl;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = EchoWireMockSupport.start();
        baseUrl = wireMockServer.baseUrl();
    }

    @AfterAll
    static void stopWireMock() {
        EchoWireMockSupport.stop(wireMockServer);
    }

    @Test
    public void testUsernamePasswordAuthentication() throws Exception {
        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .addUsernameAndPassword("username", "password")
                .build(TestPostmanEchoAPIInterface.class);
        APIResponse<Map<String, Object>> response = testInterface.getCall();

        final String encodedCredentials = Base64.encodeBase64String("username:password".getBytes());
        Assertions.assertEquals("Basic "+encodedCredentials,((Map<String, String>)response.response().get("headers")).get("authorization"));
    }
}
