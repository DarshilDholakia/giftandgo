package com.giftandgo.service;

import com.giftandgo.model.IpApiResponse;
import com.giftandgo.model.RequestLog;
import com.giftandgo.repository.RequestLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service responsible for logging HTTP requests.
 */
@Service
public class RequestLoggingService {

    private final RequestLogRepository requestLogRepository;
    private final IpValidationService ipValidationService;

    public RequestLoggingService(RequestLogRepository requestLogRepository,
                                 IpValidationService ipValidationService) {
        this.requestLogRepository = requestLogRepository;
        this.ipValidationService = ipValidationService;
    }

    /**
     * Logs a request to the database.
     *
     * @param requestUri The request URI
     * @param requestTimestamp The timestamp when request reached the application
     * @param httpResponseCode The HTTP response code
     * @param requestIpAddress The IP address of the request
     * @param timeLapsed The time taken in milliseconds
     */
    @Transactional
    public void logRequest(String requestUri, LocalDateTime requestTimestamp,
                          Integer httpResponseCode, String requestIpAddress,
                          Long timeLapsed) {
        RequestLog requestLog = new RequestLog();
        requestLog.setRequestId(UUID.randomUUID());
        requestLog.setRequestUri(requestUri);
        requestLog.setRequestTimestamp(requestTimestamp);
        requestLog.setHttpResponseCode(httpResponseCode);
        requestLog.setRequestIpAddress(requestIpAddress);
        requestLog.setTimeLapsed(timeLapsed);

        // Get IP information for logging
        IpApiResponse ipInfo = ipValidationService.getIpInfo(requestIpAddress);
        if (ipInfo != null && "success".equals(ipInfo.getStatus())) {
            requestLog.setRequestCountryCode(ipInfo.getCountryCode());
            requestLog.setRequestIpProvider(ipInfo.getIsp() != null ? ipInfo.getIsp() : ipInfo.getOrganization());
        }

        requestLogRepository.save(requestLog);
    }
}

