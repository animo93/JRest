package io.github.animo93.jrest.e2e;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.animo93.jrest.api.APICallBack;
import io.github.animo93.jrest.api.APIResponse;
import io.github.animo93.jrest.api.JRest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.any;

public class AsyncTest {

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
    public void testCallback_shouldInvokeCallBackOnSuccess() throws InterruptedException {
        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);

        CountDownLatch countDownLatch = new CountDownLatch(1);
        APICallBack<Map<String, Object>> callback = Mockito.spy(new APICallBack<Map<String, Object>>() {
            @Override
            public void callBackOnSuccess(APIResponse<Map<String, Object>> result) {
                countDownLatch.countDown();
            }
            @Override
            public void callBackOnFailure(Throwable e) {
            }
        });
        testInterface.testCallback(callback);

        // To wait for the main thread to complete
        countDownLatch.await(4000, java.util.concurrent.TimeUnit.MILLISECONDS);

        Mockito.verify(callback).callBackOnSuccess(any());
        Mockito.verify(callback, Mockito.never()).callBackOnFailure(any());
    }

    @Test
    public void testCallback_shouldInvokeCallBackOnFailure_whenExecutionFails() throws InterruptedException {
        // Use a stopped local WireMock port so the request fails deterministically without external DNS.
        WireMockServer stopped = EchoWireMockSupport.start();
        String unreachableUrl = stopped.baseUrl();
        EchoWireMockSupport.stop(stopped);
        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(unreachableUrl)
                .build(TestPostmanEchoAPIInterface.class);

        CountDownLatch countDownLatch = new CountDownLatch(1);
        APICallBack<Map<String, Object>> callback = Mockito.spy(new APICallBack<Map<String, Object>>() {
            @Override
            public void callBackOnSuccess(APIResponse<Map<String, Object>> result) {

            }
            @Override
            public void callBackOnFailure(Throwable e) {
                countDownLatch.countDown();
            }
        });
        testInterface.testCallback(callback);

        // To wait for the main thread to complete
        countDownLatch.await(4000, java.util.concurrent.TimeUnit.MILLISECONDS);

        Mockito.verify(callback,Mockito.never()).callBackOnSuccess(any());
        Mockito.verify(callback).callBackOnFailure(any());
    }

    @Test
    public void testFuture_shouldReturnFuture() throws Exception {
        final TestPostmanEchoAPIInterface testInterface = new JRest.APIBuilder(baseUrl)
                .build(TestPostmanEchoAPIInterface.class);
        Future<APIResponse<Map<String, Object>>> future = testInterface.testFuture();
        APIResponse<Map<String, Object>> response = future.get();

        assert(response != null);
        assert(response.responseCode() == 200);
    }
}
