package com.giftandgo.controller;

import com.giftandgo.repository.RequestLogRepository;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@AutoConfigureWireMock(port = 0)
@ActiveProfiles("test")
class FileProcessorControllerWireMockTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RequestLogRepository requestLogRepository;

    @BeforeEach
    void setUp() {
        requestLogRepository.deleteAll();
        WireMock.reset();
    }

    @Test
    void processFile_AllowsRequestWhenIpIsWhitelisted() throws Exception {
        // WireMock stub for ip-api.com response
        stubFor(get(urlEqualTo("/json/8.8.8.8"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "status": "success",
                                  "country": "United Kingdom",
                                  "countryCode": "GB",
                                  "isp": "Test ISP",
                                  "as": "AS12345",
                                  "query": "8.8.8.8"
                                }
                                """)));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "EntryFile.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1"
                        .getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(
                        multipart("/api/v1/process")
                                .file(file)
                                .header("X-Forwarded-For", "8.8.8.8")
                                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordCount").value(1))
                .andExpect(jsonPath("$.outcome[0].Name").value("John Smith"))
                .andExpect(jsonPath("$.outcome[0].Transport").value("Rides A Bike"))
                .andExpect(jsonPath("$.outcome[0]['Top Speed']").value(12.1));

        // Ensure the request was logged to the database
        assertThat(requestLogRepository.count()).isEqualTo(1);
    }
}

