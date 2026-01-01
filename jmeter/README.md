# JMeter Test Plans

This directory contains JMeter test plans for the 4 benchmark scenarios.

## Test Plans

1. **READ-heavy.jmx** - Read-heavy scenario with relations
2. **JOIN-filter.jmx** - JOIN-filter targeted scenario
3. **MIXED.jmx** - Mixed read/write operations on both entities
4. **HEAVY-body.jmx** - Heavy payload scenario (5KB)

## Setup

1. Install JMeter (5.6+)
2. Install Backend Listener plugin for InfluxDB (if not already included)
3. Update the `baseUrl` variable in each test plan to match your variant:
   - Variant A: `http://localhost:8080`
   - Variant C: `http://localhost:8081`
   - Variant D: `http://localhost:8082`
4. Update port numbers in HTTP Samplers if needed
5. Update the `application` value in Backend Listener to identify the variant

## Running Tests

```bash
jmeter -n -t READ-heavy.jmx -l results.jtl -e -o report/
```

## InfluxDB Configuration

- Organization: `perf`
- Bucket: `jmeter`
- Token: `jmeter-token-12345`
- URL: `http://localhost:8086`

## Test Plans

- `READ-heavy.jmx` - Read-heavy scenario with relations
- `JOIN-filter.jmx` - JOIN-filter targeted scenario  
- `MIXED.jmx` - Mixed read/write operations
- `HEAVY-body.jmx` - Heavy payload scenario (5KB)

All test plans use JMeter functions (${__Random()}, ${__RandomString()}) to generate test data dynamically, so no CSV files are required.

