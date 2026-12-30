package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.animo93.jrest.api.APIResponse;
import io.github.animo93.jrest.api.JRest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;


public class DynamicInvocationTest {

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
    public void testDynamicInvocation_noHeadersCall() throws Exception {
        DynamicInvocationTestInterface testInterface = new JRest.APIBuilder(baseUrl)
                .buildDynamic(DynamicInvocationTestInterface.class,"noHeadersCall");

        APIResponse<Map<String,Object>> response = (APIResponse<Map<String, Object>>) testInterface.dynamicAPIInvocation();

        assertFalse(((Map<String, String>) response.response().get("headers")).containsKey("x-foo"));
    }


    @Test
    public void testDynamicInvocation_bothQueryAndQueryMapCall() throws Exception {
        DynamicInvocationTestInterface testInterface = new JRest.APIBuilder(baseUrl)
                .buildDynamic(DynamicInvocationTestInterface.class,
                        "bothQueryAndQueryMapCall",Map.class,String.class);

        Map<String,String> queryMap = new HashMap<String,String>();
        queryMap.put("foo", "bar");

        APIResponse<Map<String,Object>> response = (APIResponse<Map<String, Object>>) testInterface.dynamicAPIInvocation(queryMap,"pong");

        assertEquals("bar", ((Map<String,String>) response.response().get("args")).get("foo"));
        assertEquals("pong", ((Map<String,String>) response.response().get("args")).get("ping"));
    }

    @Test
    public void testDynamicInvocationForInvalidMethod() throws Exception {
        Assertions.assertThrows(NoSuchMethodException.class,() -> {
            final DynamicInvocationTestInterface testInterface = new JRest.APIBuilder(baseUrl)
                    .buildDynamic(DynamicInvocationTestInterface.class,"test");

            APIResponse<Map<String,Object>> response = (APIResponse<Map<String, Object>>) testInterface.dynamicAPIInvocation();
        });

    }


    @Test
    public void testDynamicInvocation_bothQueryAndQueryMapCallWithResponse() throws Exception {
        DynamicInvocationTestInterface testInterface = new JRest.APIBuilder(baseUrl)
                .buildDynamic(DynamicInvocationTestInterface.class,
                        "bothQueryAndQueryMapCallWithResponse",Map.class,String.class);

        Map<String,String> queryMap = new HashMap<String,String>();
        queryMap.put("foo", "bar");

        APIResponse<TestAPIResponse> response = (APIResponse<TestAPIResponse>) testInterface.dynamicAPIInvocation(queryMap,"pong");

        assertEquals("bar",
                response.response().getArgs().get("foo"));
        assertEquals("pong",
                response.response().getArgs().get("ping"));
    }
}
