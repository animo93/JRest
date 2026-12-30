package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.animo93.jrest.api.APIResponse;
import io.github.animo93.jrest.api.JRest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class RequestBodyTest {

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
    public void testRequestBodyAsObject() throws Exception {

        TestRequestBody testRequestBody = new TestRequestBody();
        testRequestBody.setBody("foo");
        testRequestBody.setMessage("bar");

        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);

        final APIResponse<Map<String, Object>> response = testInterface.requestBodyObjectCall(testRequestBody);
        assertTrue(((Map<String, String>) response.response().get("data")).containsKey("message"));

    }

    @Test
    public void testRequestBodyAsNull() throws Exception {

        TestRequestBody testRequestBody = null;

        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);

        assertThrows(NullPointerException.class, () -> testInterface.requestBodyObjectCall(testRequestBody));

    }

    @Test
    public void testRequestBodyAsMap() throws Exception {

        Map<String ,Object> requestMap = new HashMap<>();
        requestMap.put("foo","bar");

        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);

        final APIResponse<Map<String, Object>> response = testInterface.requestBodyMapCall(requestMap);
        assertTrue(((Map<String, String>) response.response().get("data")).containsKey("foo"));

    }
}
