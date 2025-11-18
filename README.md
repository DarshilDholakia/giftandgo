## File Processor (Java/Spring Boot)

### Run the App
1. Install Java 17+ and PostgreSQL (database name `giftandgo`).
2. Copy `src/main/resources/application.properties` and adjust DB credentials if needed.
3. Start the API:
   - PowerShell / Windows: `.\gradlew.bat bootRun`
   - macOS / Linux: `./gradlew bootRun`
4. Send the sample request:
   ```
   curl -X POST http://localhost:8080/api/v1/process \
        -F "file=@EntryFile.txt"
   ```
   (On PowerShell use `curl.exe` or `Invoke-RestMethod`.)

### Tests
```
.\gradlew.bat test       # Windows
./gradlew test           # macOS / Linux
```
Key suites:
- `FileParserServiceTest`, `ValidationServiceTest`, `RequestLoggingServiceTest`
- `IpValidationServiceTest` (unit)
- `FileProcessorControllerWireMockTest` (WireMock REST integration)

### Verifying PostgreSQL Request Logs
Each request that hits the filter is stored in the `request_logs` table.

1. Connect to Postgres:
   ```
   psql -h localhost -U postgres -d giftandgo
   ```
2. View all logged requests:
   ```sql
   SELECT request_id,
          request_uri,
          request_timestamp,
          http_response_code,
          request_ip_address,
          request_country_code,
          request_ip_provider,
          time_lapsed
   FROM request_logs
   ORDER BY request_timestamp DESC;
   ```
If the table is empty, ensure the app was running with a valid Postgres connection and that the request passed IP validation.


