# Mini SOAP Calculator — Spring Boot

A tiny Java project using Spring Boot and Spring Web Services. Send two numbers
and an operation as SOAP XML; receive a SOAP XML result. No database or account needed.

**New to SOAP?** Start with [the step-by-step beginner guide](SOAP-BEGINNER-GUIDE.md).
It explains why SOAP is used, compares common choices, and walks through
Postman, XML, responses, and common errors on port 8089 (matching your latest setup).

## Requirements

- JDK 17 or later (tested with JDK 25)
- Maven Wrapper is included; no separate Maven installation needed
- Internet access for the first build to download dependencies

## Run

Open a terminal in this project folder:

```sh
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. If Maven is already installed,
`mvn spring-boot:run` also works. The wrapper downloads Maven on its first run.

SOAP endpoint: `http://localhost:8080/ws`

WSDL: `http://localhost:8080/ws/calculator.wsdl`

The application listens on your local computer. Stop it with Ctrl+C.

## Try a request

In another terminal, from the project folder:

```sh
curl -sS http://localhost:8080/ws \
  -H 'Content-Type: text/xml; charset=utf-8' \
  -H 'SOAPAction: ""' \
  --data-binary @request.xml
```

The response body contains:

```xml
<cal:calculateResponse xmlns:cal="urn:mini:calculator">
  <cal:result>15</cal:result>
</cal:calculateResponse>
```

The actual response includes a SOAP envelope; namespace prefixes may differ.
Edit `request.xml` to use `ADD`, `SUBTRACT`, `MULTIPLY`, or `DIVIDE` (uppercase).
Use plain decimals such as `2.5`, not scientific notation.
Division uses 34 significant digits for repeating decimals.
Division by zero and schema-invalid requests return SOAP client faults.

## Postman

1. Create a **POST** request to `http://localhost:8080/ws`.
2. Set `Content-Type` to `text/xml; charset=utf-8` and `SOAPAction` to `""`.
3. Choose **Body → raw → XML** and paste `request.xml`.
4. Send. For ADD with 10 and 5, the result is 15.

You can also import the running WSDL URL into SoapUI.

## How the code fits together

- `calculator.xsd` defines the request, response, and allowed operations.
- Maven generates Java request/response classes from the XSD during the build.
- `WebServiceConfig` exposes `/ws`, publishes the WSDL, and validates XML.
- `CalculatorEndpoint` receives SOAP requests and performs the arithmetic.
- `MiniSoapApplication` starts Spring Boot and its embedded web server.

This project uses a SOAP `@Endpoint`, rather than a REST controller.

## Test and package

```sh
./mvnw test
./mvnw clean package
java -jar target/mini-soap-0.0.1-SNAPSHOT.jar
```

Tests exercise SOAP dispatch, all four operations, decimal precision, division
by zero, invalid operations, and missing fields through Spring's SOAP test client.

To use another port: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

Reference: [Spring's SOAP service guide](https://spring.io/guides/gs/producing-web-service/).
