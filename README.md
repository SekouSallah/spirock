# Spirock ⚡

Spirock is a professional, robust API performance testing tool designed for modern Java and Quarkus environments. It executes a variety of load tests and generates comprehensive HTML reports, fully offline and autonomous.

Built with **Quarkus 3.38** and **Java 21** using **Virtual Threads** to easily generate massive concurrent loads efficiently.

## Requirements
- Java 21 or higher installed on your machine.

## Build the Project

```bash
# Compile and package the application
./mvnw clean package -DskipTests
```

This will produce the Uber-jar executable in the `spirock-core/target/` directory.

## Usage

Spirock can be executed using the handy shell wrapper provided:

```bash
./spirock --url=https://api.example.com [OPTIONS]
```

### 1. Test Types

You can execute different types of tests by specifying the `--type` option:

- `--type=load` : Simulates expected concurrent users to see how the system behaves under expected load.
- `--type=stress` : Pushes the system beyond normal capacity (multiplies virtual users by 3x).
- `--type=performance` : Measures baseline response times under steady load.
- `--type=soak` : Extended duration to detect memory leaks and performance degradation.
- `--type=spike` : Simulates sudden traffic spikes (10x virtual users).
- `--type=benchmark` : (Default) Measures raw API throughput with a fixed number of requests.

Example:
```bash
./spirock --url=https://api.example.com --type=load --virtual-users=50 --duration=60
```

### 2. Authentication Support

Spirock handles several authentication mechanisms, including advanced OIDC (Keycloak).

#### Keycloak / OIDC (Client Credentials)
```bash
./spirock --url=https://api.example.com/secured \
  --auth-type=oidc \
  --keycloak-url=https://auth.example.com \
  --keycloak-realm=master \
  --keycloak-client-id=my-client \
  --keycloak-client-secret=my-secret
```

#### Basic Authentication
```bash
./spirock --url=https://api.example.com/admin \
  --auth-type=basic \
  --username=admin \
  --password=secretpassword
```

#### JWT Token
```bash
./spirock --url=https://api.example.com/data \
  --auth-type=jwt \
  --jwt-token="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

#### API Key or Custom Headers
```bash
./spirock --url=https://api.example.com/data \
  --auth-type=api-key \
  --api-key="123456789" \
  --api-key-header="X-API-Key"

# Or completely custom headers
./spirock --url=https://api.example.com \
  --auth-type=custom-headers \
  --custom-header="X-Custom-Auth=value1" \
  --custom-header="Authorization=Bearer abc"
```

### 3. Endpoints & Methods

By default, Spirock tests `GET /` on the provided URL. You can specify precise endpoints, methods, and payloads.

```bash
./spirock --url=https://api.example.com \
  --endpoint=/api/users \
  --method=POST \
  --header="Content-Type=application/json" \
  --body='{"name": "Spirock", "role": "tester"}'
```

You can repeat `--endpoint` to test multiple routes sequentially per virtual user.

### 4. Configuration File

Instead of passing dozens of flags, you can provide a YAML or JSON configuration file.

```bash
./spirock --config=./spirock-config-example.yaml
```

See `spirock-config-example.yaml` for a complete example.

### 5. HTML Report

After every test execution, Spirock generates a professional, standalone HTML report using Tailwind CSS and Chart.js.

The report includes:
- **Global Metrics:** Total requests, error rate, throughput, avg/p50/p95/p99 latency.
- **Charts:** Response time trend over time, throughput over time.
- **Endpoint Details:** Breakdown of performance per tested endpoint.

By default, reports are saved to `./spirock-reports/`. 
You can use `--open-report` to automatically open the report in your default browser once the test completes.

---

## Author
* Sékou Sallah Sow <sowsekou@hotmail.com>
