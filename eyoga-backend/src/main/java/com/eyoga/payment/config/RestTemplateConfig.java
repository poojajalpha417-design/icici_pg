package com.eyoga.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.HttpStatusCode;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class RestTemplateConfig {

    @Value("${eyoga.icici.connect-timeout-ms:10000}")
    private int connectTimeoutMs;

    @Value("${eyoga.icici.read-timeout-ms:30000}")
    private int readTimeoutMs;

    private static final String EYOGA_CERT = ""
        + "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";

    @Bean(name = "iciciRestTemplate")
    public RestTemplate iciciRestTemplate() throws Exception {
        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(null, (chain, authType) -> true)
                .build();

        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(
                    PoolingHttpClientConnectionManagerBuilder.create()
                        .setSSLSocketFactory(
                            SSLConnectionSocketFactoryBuilder.create()
                                .setSslContext(sslContext)
                                .build()
                        )
                        .build()
                )
                .build();

        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory(httpClient);
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setConnectionRequestTimeout(readTimeoutMs);

        RestTemplate restTemplate = new RestTemplate(factory);

        // ICICI sandbox returns Content-Type: "json" (invalid) on error responses.
        // This error handler reads the body as plain text to avoid MediaType parse crash.
        restTemplate.setErrorHandler(new DefaultResponseErrorHandler() {
            @Override
            public void handleError(ClientHttpResponse response) throws IOException {
                byte[] body = response.getBody().readAllBytes();
                String bodyStr = new String(body, StandardCharsets.UTF_8);
                HttpStatusCode status = response.getStatusCode();
                // Include actual body in exception message so it appears in logs
                throw new org.springframework.web.client.HttpClientErrorException(
                        status, bodyStr, body, StandardCharsets.UTF_8);
            }
        });

        return restTemplate;
    }
}
