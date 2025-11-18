package com.giftandgo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity for logging HTTP requests.
 */
@Entity
@Table(name = "request_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID requestId;

    @Column(nullable = false)
    private String requestUri;

    @Column(nullable = false)
    private LocalDateTime requestTimestamp;

    @Column(nullable = false)
    private Integer httpResponseCode;

    @Column(nullable = false)
    private String requestIpAddress;

    private String requestCountryCode;

    private String requestIpProvider;

    @Column(nullable = false)
    private Long timeLapsed; // in milliseconds
}

