# JMeter Test Plans

This directory contains ready-to-use JMeter test plan files (.jmx) for all 4 benchmark scenarios.

## Test Plan Structure

Each test plan should include:

1. **Test Plan** (root)
   - Name: Scenario name
   - User Defined Variables:
     - `baseUrl`: http://localhost:8080 (variant A), 8081 (variant C), 8082 (variant D)
     - `threads`: Starting thread count
     - `rampUp`: 60 seconds
     - `duration`: Test duration per level

2. **Thread Group**
   - Number of Threads: `${threads}`
   - Ramp-up period: `${rampUp}`
   - Loop Count: Forever
   - Duration: `${duration}`

3. **HTTP Request Defaults**
   - Server Name: Extract from `${baseUrl}`
   - Port: Extract from `${baseUrl}`
   - Protocol: http

4. **CSV Data Set Config**
   - Filename: Path to CSV files
   - Variable Names: As needed
   - Recycle on EOF: True
   - Stop thread on EOF: False

5. **Backend Listener**
   - Backend Listener implementation: `org.apache.jmeter.visualizers.backend.influxdb.InfluxdbBackendListenerClient`
   - influxdbMetricsSender: `org.apache.jmeter.visualizers.backend.influxdb.HttpMetricsSender`
   - influxdbUrl: `http://localhost:8086/api/v2/write?org=perf&bucket=jmeter`
   - influxdbToken: `jmeter-token-12345`
   - application: Variant name (A, C, or D)
   - measurement: `jmeter`
   - summaryOnly: `false`
   - samplersRegex: `.*`
   - percentiles: `90;95;99`

6. **HTTP Requests** (as per scenario mix)

## Scenario Configurations

### READ-heavy
- 50% GET /items?page=&size=50
- 20% GET /items?categoryId=...&page=&size=
- 20% GET /categories/{id}/items?page=&size=
- 10% GET /categories?page=&size=
- Threads: 50 → 100 → 200
- Duration: 10 min per level

### JOIN-filter
- 70% GET /items?categoryId=...&page=&size=
- 30% GET /items/{id}
- Threads: 60 → 120
- Duration: 8 min per level

### MIXED
- 40% GET /items?page=...
- 20% POST /items (1 KB)
- 10% PUT /items/{id} (1 KB)
- 10% DELETE /items/{id}
- 10% POST /categories (0.5–1 KB)
- 10% PUT /categories/{id}
- Threads: 50 → 100
- Duration: 10 min per level

### HEAVY-body
- 50% POST /items (5 KB)
- 50% PUT /items/{id} (5 KB)
- Threads: 30 → 60
- Duration: 8 min per level

## Using the Test Plans

1. Open the .jmx files in JMeter GUI or run them from command line
2. Update the `baseUrl` variable in User Defined Variables to match your variant:
   - Variant A: `http://localhost:8080`
   - Variant C: `http://localhost:8081`
   - Variant D: `http://localhost:8082`
3. Update the `application` value in Backend Listener to match the variant being tested
4. Adjust thread counts and durations as needed for your test environment

## Running from Command Line

```bash
jmeter -n -t READ-heavy.jmx -l results.jtl -e -o report/
```

## Notes

- The test plans use Uniform Random Controllers to achieve the specified mix percentages
- All plans are configured to send metrics to InfluxDB
- Port numbers in the test plans default to 8080 - update them for variants C and D

