package com.giftandgo.filter;

import com.giftandgo.exception.IpBlockedException;
import com.giftandgo.service.IpValidationService;
import com.giftandgo.service.RequestLoggingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Filter that validates IP addresses and logs requests.
 */
@Component
public class IpValidationAndLoggingFilter extends OncePerRequestFilter {

    private final IpValidationService ipValidationService;
    private final RequestLoggingService requestLoggingService;

    public IpValidationAndLoggingFilter(IpValidationService ipValidationService,
                                        RequestLoggingService requestLoggingService) {
        this.ipValidationService = ipValidationService;
        this.requestLoggingService = requestLoggingService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String requestUri = request.getRequestURI();
        String ipAddress = getClientIpAddress(request);
        LocalDateTime requestTimestamp = LocalDateTime.now();
        long startTime = System.currentTimeMillis();
        
        int httpResponseCode = HttpServletResponse.SC_OK;
        
        try {
            // Validate IP address before processing
            if (requestUri.startsWith("/api/v1/process")) {
                ipValidationService.validateIp(ipAddress);
            }
            
            // Continue with the request
            filterChain.doFilter(request, response);
            
            // Get the response code after processing
            httpResponseCode = response.getStatus();
            
        } catch (IpBlockedException e) {
            // IP is blocked - return 403
            httpResponseCode = HttpServletResponse.SC_FORBIDDEN;
            response.setStatus(httpResponseCode);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            try {
                response.getWriter().write(
                    String.format("{\"error\":\"Access denied\",\"message\":\"%s\"}", 
                        e.getMessage().replace("\"", "\\\""))
                );
                response.getWriter().flush();
            } catch (IOException ioException) {
                logger.error("Failed to write error response", ioException);
            }
            
        } catch (Exception e) {
            // Other exceptions - log with 500
            httpResponseCode = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            throw e;
            
        } finally {
            // Calculate time lapsed
            long timeLapsed = System.currentTimeMillis() - startTime;
            
            // Log the request asynchronously to avoid blocking
            try {
                requestLoggingService.logRequest(
                    requestUri,
                    requestTimestamp,
                    httpResponseCode,
                    ipAddress,
                    timeLapsed
                );
            } catch (Exception e) {
                // Log error but don't fail the request
                logger.error("Failed to log request", e);
            }
        }
    }

    /**
     * Extracts the client IP address from the request.
     * Handles proxies/load balancers.
     */
    private String getClientIpAddress(HttpServletRequest request) {
        // Provides a list of all IPs in the proxy chain, in the order the request passed through them
        // first IP = the original client
        // The following IPs = proxies/load balancers the request passed through
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("X-Real-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }

        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        
        return ipAddress;
    }
}

