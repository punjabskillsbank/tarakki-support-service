package com.tarakki.support.client;

import com.tarakki.common.dto.MemberDTO;
import com.tarakki.support.config.RestClientConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MemberClientTest {

    private static final String BASE_URL = "http://localhost:8081/api/members";

    private MockRestServiceServer server;
    private MemberClient memberClient;
    private UUID memberId;

    @BeforeEach
    void setUp() {
        RestClientConfig restClientConfig = new RestClientConfig();
        ReflectionTestUtils.setField(restClientConfig, "connectTimeout", 3000);
        ReflectionTestUtils.setField(restClientConfig, "readTimeout", 5000);

        RestClient.Builder builder = restClientConfig.restClientBuilder();
        server = MockRestServiceServer.bindTo(builder).build();

        RestClient restClient = restClientConfig.memberServiceRestClient(builder, BASE_URL);
        memberClient = new MemberClient(restClient);
        memberId = UUID.randomUUID();
    }

    @Test
    void shouldIncludeInternalServiceHeaderAndReturnMemberOnGetMemberById() {
        String responseJson = """
                {
                  "memberId": "%s",
                  "email": "user@example.com",
                  "firstName": "Test",
                  "lastName": "User"
                }
                """.formatted(memberId);

        server.expect(requestTo(BASE_URL + "/" + memberId))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(RestClientConfig.INTERNAL_SERVICE_HEADER, RestClientConfig.SUPPORT_SERVICE_ID))
                .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        MemberDTO result = memberClient.getMemberById(memberId);

        assertNotNull(result);
        assertEquals(memberId, result.getMemberId());
        assertEquals("user@example.com", result.getEmail());
        server.verify();
    }

    @Test
    void shouldThrowForbiddenExceptionWhenMemberServiceReturns403() {
        server.expect(requestTo(BASE_URL + "/" + memberId))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(RestClientConfig.INTERNAL_SERVICE_HEADER, RestClientConfig.SUPPORT_SERVICE_ID))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThrows(HttpClientErrorException.Forbidden.class, () -> memberClient.getMemberById(memberId));
        server.verify();
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenMemberServiceReturns401() {
        server.expect(requestTo(BASE_URL + "/" + memberId))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(RestClientConfig.INTERNAL_SERVICE_HEADER, RestClientConfig.SUPPORT_SERVICE_ID))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThrows(HttpClientErrorException.Unauthorized.class, () -> memberClient.getMemberById(memberId));
        server.verify();
    }

    @Test
    void shouldThrowServerErrorExceptionWhenMemberServiceReturns500() {
        server.expect(requestTo(BASE_URL + "/" + memberId))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(RestClientConfig.INTERNAL_SERVICE_HEADER, RestClientConfig.SUPPORT_SERVICE_ID))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(HttpServerErrorException.InternalServerError.class, () -> memberClient.getMemberById(memberId));
        server.verify();
    }
}
