package com.giftandgo.service;

import com.giftandgo.exception.IpBlockedException;
import com.giftandgo.model.IpApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpValidationServiceTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private IpValidationService ipValidationService;

    @BeforeEach
    void setUp() {
        ipValidationService = new IpValidationService(restClient);
    }

    @Test
    void testValidateIp_NullIp_ThrowsIpBlockedException() {
        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(null);
        });

        assertEquals("IP address is required", exception.getMessage());
    }

    @Test
    void testValidateIp_EmptyIp_ThrowsIpBlockedException() {
        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp("");
        });

        assertEquals("IP address is required", exception.getMessage());
    }

    @Test
    void testValidateIp_WhitespaceIp_ThrowsIpBlockedException() {
        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp("   ");
        });

        assertEquals("IP address is required", exception.getMessage());
    }

    @Test
    void testValidateIp_LoopbackIp_SkipsValidation() {
        // Given
        String loopbackIp = "127.0.0.1";

        // When/Then - should not throw exception and not call REST API
        assertDoesNotThrow(() -> {
            ipValidationService.validateIp(loopbackIp);
        });

        verify(restClient, never()).get();
    }

    @Test
    void testValidateIp_PrivateIp_SkipsValidation() {
        // Given
        String privateIp = "192.168.1.1";

        // When/Then - should not throw exception and not call REST API
        assertDoesNotThrow(() -> {
            ipValidationService.validateIp(privateIp);
        });

        verify(restClient, never()).get();
    }

    @Test
    void testValidateIp_ValidPublicIp_AllowsAccess() {
        // Given
        String publicIp = "8.8.8.8";
        IpApiResponse response = createValidResponse("GB", "AS12345");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When/Then - should not throw exception
        assertDoesNotThrow(() -> {
            ipValidationService.validateIp(publicIp);
        });

        verify(restClient).get();
    }

    @Test
    void testValidateIp_BlockedCountry_ThrowsIpBlockedException() {
        // Given
        String blockedIp = "1.2.3.4";
        IpApiResponse response = createValidResponse("CN", "AS12345"); // China is blocked

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(blockedIp);
        });

        assertTrue(exception.getMessage().contains("Access denied"));
        assertTrue(exception.getMessage().contains("blocked country"));
        verify(restClient).get();
    }

    @Test
    void testValidateIp_BlockedAsnAws_ThrowsIpBlockedException() {
        // Given
        String blockedIp = "1.2.3.4";
        IpApiResponse response = createValidResponse("GB", "AS16509"); // AWS ASN is blocked

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(blockedIp);
        });

        assertTrue(exception.getMessage().contains("Access denied"));
        assertTrue(exception.getMessage().contains("blocked ASN"));
        assertTrue(exception.getMessage().contains("AS16509"));
    }

    @Test
    void testValidateIp_AsnWithPrefix_ThrowsIpBlockedException() {
        // Given
        String blockedIp = "1.2.3.4";
        IpApiResponse response = createValidResponse("GB", "AS16509-AMAZON"); // ASN with prefix

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(blockedIp);
        });

        assertTrue(exception.getMessage().contains("Access denied"));
        assertTrue(exception.getMessage().contains("blocked ASN"));
    }

    @Test
    void testValidateIp_NullResponse_ThrowsIpBlockedException() {
        // Given
        String ip = "1.2.3.4";

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(null);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(ip);
        });

        assertEquals("Unable to validate IP address", exception.getMessage());
    }

    @Test
    void testValidateIp_FailedStatus_ThrowsIpBlockedException() {
        // Given
        String ip = "1.2.3.4";
        IpApiResponse response = new IpApiResponse();
        response.setStatus("fail");
        response.setMessage("invalid query");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(ip);
        });

        assertTrue(exception.getMessage().contains("IP validation failed"));
        assertTrue(exception.getMessage().contains("invalid query"));
    }

    @Test
    void testValidateIp_RestClientException_ThrowsIpBlockedException() {
        // Given
        String ip = "1.2.3.4";
        RestClientException restException = new RestClientException("Connection failed");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenThrow(restException);

        // When/Then
        IpBlockedException exception = assertThrows(IpBlockedException.class, () -> {
            ipValidationService.validateIp(ip);
        });

        assertTrue(exception.getMessage().contains("Error validating IP address"));
        assertNotNull(exception.getCause());
        assertEquals(restException, exception.getCause());
    }

    @Test
    void testGetIpInfo_NullIp_ReturnsNull() {
        // When
        IpApiResponse result = ipValidationService.getIpInfo(null);

        // Then
        assertNull(result);
        verify(restClient, never()).get();
    }

    @Test
    void testGetIpInfo_EmptyIp_ReturnsNull() {
        // When
        IpApiResponse result = ipValidationService.getIpInfo("");

        // Then
        assertNull(result);
        verify(restClient, never()).get();
    }

    @Test
    void testGetIpInfo_PrivateIp_ReturnsNull() {
        // When
        IpApiResponse result = ipValidationService.getIpInfo("192.168.1.1");

        // Then
        assertNull(result);
        verify(restClient, never()).get();
    }

    @Test
    void testGetIpInfo_ValidPublicIp_ReturnsIpInfo() {
        // Given
        String publicIp = "8.8.8.8";
        IpApiResponse response = createValidResponse("US", "AS15169");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When
        IpApiResponse result = ipValidationService.getIpInfo(publicIp);

        // Then
        assertNotNull(result);
        assertEquals("success", result.getStatus());
        assertEquals("US", result.getCountryCode());
        verify(restClient).get();
    }

    @Test
    void testGetIpInfo_RestClientException_ReturnsNull() {
        // Given
        String ip = "1.2.3.4";
        RestClientException restException = new RestClientException("Connection failed");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenThrow(restException);

        // When
        IpApiResponse result = ipValidationService.getIpInfo(ip);

        // Then
        assertNull(result);
    }

    @Test
    void testGetIpInfo_FailedStatus_ReturnsResponse() {
        // Given
        String ip = "1.2.3.4";
        IpApiResponse response = new IpApiResponse();
        response.setStatus("fail");
        response.setMessage("invalid query");

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(IpApiResponse.class)).thenReturn(response);

        // When
        IpApiResponse result = ipValidationService.getIpInfo(ip);

        // Then
        assertNotNull(result);
        assertEquals("fail", result.getStatus());
    }

    // Helper method to create a valid IP API response
    private IpApiResponse createValidResponse(String countryCode, String asn) {
        IpApiResponse response = new IpApiResponse();
        response.setStatus("success");
        response.setCountryCode(countryCode);
        response.setCountry("Test Country");
        response.setAutonomousSystemNumber(asn);
        response.setIsp("Test ISP");
        response.setOrganization("Test Organization");
        return response;
    }
}

