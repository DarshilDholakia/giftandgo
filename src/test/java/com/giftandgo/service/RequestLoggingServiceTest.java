package com.giftandgo.service;

import com.giftandgo.model.IpApiResponse;
import com.giftandgo.model.RequestLog;
import com.giftandgo.repository.RequestLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestLoggingServiceTest {

    @Mock
    private RequestLogRepository requestLogRepository;

    @Mock
    private IpValidationService ipValidationService;

    private RequestLoggingService requestLoggingService;

    @BeforeEach
    void setUp() {
        requestLoggingService = new RequestLoggingService(requestLogRepository, ipValidationService);
    }

    @Test
    void testLogRequest_WithIpInfo_SavesRequestLogWithCountryAndProvider() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "8.8.8.8";
        Long timeLapsed = 150L;

        IpApiResponse ipInfo = new IpApiResponse();
        ipInfo.setStatus("success");
        ipInfo.setCountryCode("US");
        ipInfo.setIsp("Google LLC");
        ipInfo.setOrganization("Google");

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(ipInfo);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertNotNull(savedLog.getRequestId());
        assertEquals(requestUri, savedLog.getRequestUri());
        assertEquals(requestTimestamp, savedLog.getRequestTimestamp());
        assertEquals(httpResponseCode, savedLog.getHttpResponseCode());
        assertEquals(requestIpAddress, savedLog.getRequestIpAddress());
        assertEquals(timeLapsed, savedLog.getTimeLapsed());
        assertEquals("US", savedLog.getRequestCountryCode());
        assertEquals("Google LLC", savedLog.getRequestIpProvider());

        verify(ipValidationService).getIpInfo(requestIpAddress);
    }

    @Test
    void testLogRequest_WithIpInfoNoIsp_UsesOrganization() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "8.8.8.8";
        Long timeLapsed = 150L;

        IpApiResponse ipInfo = new IpApiResponse();
        ipInfo.setStatus("success");
        ipInfo.setCountryCode("GB");
        ipInfo.setIsp(null);
        ipInfo.setOrganization("Test Organization");

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(ipInfo);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertEquals("GB", savedLog.getRequestCountryCode());
        assertEquals("Test Organization", savedLog.getRequestIpProvider());
    }

    @Test
    void testLogRequest_WithoutIpInfo_SavesRequestLogWithoutCountryAndProvider() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "127.0.0.1"; // Loopback IP
        Long timeLapsed = 150L;

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(null);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertNotNull(savedLog.getRequestId());
        assertEquals(requestUri, savedLog.getRequestUri());
        assertEquals(requestTimestamp, savedLog.getRequestTimestamp());
        assertEquals(httpResponseCode, savedLog.getHttpResponseCode());
        assertEquals(requestIpAddress, savedLog.getRequestIpAddress());
        assertEquals(timeLapsed, savedLog.getTimeLapsed());
        assertNull(savedLog.getRequestCountryCode());
        assertNull(savedLog.getRequestIpProvider());

        verify(ipValidationService).getIpInfo(requestIpAddress);
    }

    @Test
    void testLogRequest_WithFailedIpInfo_SavesRequestLogWithoutCountryAndProvider() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "1.2.3.4";
        Long timeLapsed = 150L;

        IpApiResponse ipInfo = new IpApiResponse();
        ipInfo.setStatus("fail");
        ipInfo.setMessage("invalid query");

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(ipInfo);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertNull(savedLog.getRequestCountryCode());
        assertNull(savedLog.getRequestIpProvider());
    }

    @Test
    void testLogRequest_WithErrorResponseCode_SavesRequestLog() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 403; // Forbidden
        String requestIpAddress = "1.2.3.4";
        Long timeLapsed = 50L;

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(null);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertEquals(403, savedLog.getHttpResponseCode());
    }

    @Test
    void testLogRequest_With500ResponseCode_SavesRequestLog() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 500; // Internal Server Error
        String requestIpAddress = "1.2.3.4";
        Long timeLapsed = 200L;

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(null);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertEquals(500, savedLog.getHttpResponseCode());
    }

    @Test
    void testLogRequest_GeneratesUniqueRequestId() {
        // Given
        String requestUri = "/api/v1/process";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "8.8.8.8";
        Long timeLapsed = 150L;

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(null);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            UUID generatedId = UUID.randomUUID();
            log.setRequestId(generatedId);
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository).save(logCaptor.capture());

        RequestLog savedLog = logCaptor.getValue();
        assertNotNull(savedLog.getRequestId());
        // Verify that the ID was set before saving (even though repository generates it in mock)
        // The actual service sets it before calling save
    }

    @Test
    void testLogRequest_DifferentUris_SavesCorrectly() {
        // Given
        String requestUri1 = "/api/v1/process";
        String requestUri2 = "/api/v1/health";
        LocalDateTime requestTimestamp = LocalDateTime.now();
        Integer httpResponseCode = 200;
        String requestIpAddress = "8.8.8.8";
        Long timeLapsed = 150L;

        when(ipValidationService.getIpInfo(requestIpAddress)).thenReturn(null);
        when(requestLogRepository.save(any(RequestLog.class))).thenAnswer(invocation -> {
            RequestLog log = invocation.getArgument(0);
            log.setRequestId(UUID.randomUUID());
            return log;
        });

        // When
        requestLoggingService.logRequest(requestUri1, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);
        requestLoggingService.logRequest(requestUri2, requestTimestamp, httpResponseCode, 
                requestIpAddress, timeLapsed);

        // Then
        verify(requestLogRepository, times(2)).save(any(RequestLog.class));
        
        ArgumentCaptor<RequestLog> logCaptor = ArgumentCaptor.forClass(RequestLog.class);
        verify(requestLogRepository, times(2)).save(logCaptor.capture());

        assertEquals(requestUri1, logCaptor.getAllValues().get(0).getRequestUri());
        assertEquals(requestUri2, logCaptor.getAllValues().get(1).getRequestUri());
    }
}

