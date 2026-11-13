# SOAP for beginners: your Spring Boot calculator

Follow this guide from top to bottom. Your first goal is to send **10 + 5** to
the Java application and receive **15**.

## 1. What is SOAP?

SOAP means **Simple Object Access Protocol**. It defines a format for messages
that applications exchange. This project sends those messages as XML over HTTP.

An API lets one program ask another program to do something. Here, Postman is
the client asking your Spring Boot server to calculate a result:

```text
Postman sends XML → Spring Boot calculates → Postman receives XML
```

You write the request; Spring handles reading and creating the SOAP messages.

### Why would a team use SOAP?

A team usually chooses SOAP because another system already requires it, or
because both teams want a formal service contract and compatible tooling.

| Reason | What it means | Example |
| --- | --- | --- |
| A shared contract | WSDL describes the service and XSD defines the XML types and structure | Both teams agree that a payment request needs an amount and currency |
| Different programming languages | Each side exchanges XML rather than sharing Java objects | A Java server communicates with a C# client |
| Client generation | Tools can generate client code from the WSDL | A client calls generated methods instead of writing every XML message by hand |
| Schema validation | The server can reject requests that do not match the agreed shape | Our calculator rejects a missing `b` or unsupported `POWER` value |
| Message security extensions | WS-Security can add signatures, encryption, or security tokens when configured | A partner requires signed SOAP messages |

Spring-WS supports a contract-first approach and optional WS-Security. These
are capabilities you configure: SOAP alone does not enable authentication,
encryption, or guaranteed delivery. This calculator implements schema
validation and SOAP faults; it does not implement WS-Security or reliable
messaging. See [Spring-WS: introduction and supported features](https://docs.spring.io/spring-ws/docs/current/reference/html/).

### Where could you use it?

These are illustrative integration scenarios:

| Scenario | Example request | Example response |
| --- | --- | --- |
| Payment partner exposing a SOAP API | Submit a payment reference and amount | Accepted status and transaction ID |
| Insurance partner exposing a SOAP API | Submit customer and policy details | Quote reference and premium |
| Existing business system exposing a SOAP API | Ask for an order by ID | Order details and delivery status |
| Our learning project | Send `ADD`, `10`, and `5` | Receive `15` |

The same idea applies in each case: the client sends a defined message, the
server performs the operation, and the client reads the response or fault.
An industry does not require SOAP by itself; check the particular provider's
API documentation.

### Should I use SOAP or REST?

SOAP is a messaging protocol. REST is an architectural style; HTTP APIs that
follow it often use JSON. They are different kinds of concepts, so compare
the actual service requirements rather than assuming one is always better.

As practical guidance:

| Your situation | A reasonable choice |
| --- | --- |
| A provider gives you a SOAP WSDL and requires SOAP requests | Use its SOAP API |
| Your integration requires specific WS-* standards | Evaluate a SOAP stack that supports those standards |
| You control a small new web or mobile backend without SOAP requirements | Consider an HTTP API using REST conventions and JSON for a simpler starting point |
| You want to learn an existing enterprise SOAP integration | Practice with this calculator, then study that provider's WSDL |

SOAP XML envelopes and the associated tooling add complexity and message
size. REST APIs can also have formal contracts and validation, for example
through OpenAPI and JSON Schema. SOAP is not automatically faster, safer, or
better suited to every business system.

For this calculator, SOAP is a learning choice. The arithmetic is deliberately
small so you can focus on XML, WSDL, requests, responses, and faults.

### How SOAP is used in this project

1. **Define:** `calculator.xsd` describes the allowed input and output.
2. **Describe:** the running application publishes a WSDL for clients to inspect.
3. **Call:** Postman sends a SOAP envelope using HTTP POST to `/ws`.
4. **Validate and process:** Spring checks the request against the XSD and calls
   `CalculatorEndpoint` when it is valid.
5. **Respond:** Spring returns a SOAP response containing the result, or a fault
   for a handled error such as division by zero.

WSDL tells a client how to call the service; opening the WSDL does not perform
the calculation. Follow the steps below to make the actual call.

## 2. Start your application

Open a terminal inside `mini-soap-springboot`, the folder containing `pom.xml`.
Run:

```sh
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8089"
```

On Windows Command Prompt or PowerShell:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--server.port=8089"
```

If Maven is already installed, you can use `mvn` instead of `./mvnw`.
You need JDK 17 or later. The first run downloads build dependencies.

Keep this terminal open. Wait for a startup message containing `Started
MiniSoapApplication`. The server stays running until you press Ctrl+C.

**Why 8089?** This matches the port in your latest Postman screenshots and
avoids the earlier conflict on 8080. These commands override the project's
default port for this run. If 8089 is
also occupied, choose another port and use it in every URL below.

## 3. Open the WSDL

While the app is running, open this in a browser:

<http://localhost:8089/ws/calculator.wsdl>

An XML page is the expected result.

**WSDL** means **Web Services Description Language**. It describes how a client
can call your service: the available operation, the message shapes, and the
service address. Think of it as the service's instruction sheet.

There are two URLs to remember:

| Purpose | URL | How to use it |
| --- | --- | --- |
| Read the service description | `http://localhost:8089/ws/calculator.wsdl` | GET in a browser |
| Ask for a calculation | `http://localhost:8089/ws` | POST a SOAP message |

Use the second URL when sending a calculation from Postman.

## 4. Send your first request in Postman

Use the Postman desktop app on the same computer as the Java application.
This demo requires no login, API key, or authentication header.

1. Open a new **HTTP request**.
2. Select the **POST** method.
3. Enter `http://localhost:8089/ws` as the URL.
4. Open **Headers** and enter these values:

| Key | Value |
| --- | --- |
| `Content-Type` | `text/xml; charset=utf-8` |
| `SOAPAction` | `""` |

For `SOAPAction`, type two double quotation marks. This project uses an empty
action and selects the calculation handler from the XML body.

5. Open **Body**, select **raw**, then choose **XML**.
6. Paste this complete message:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:cal="urn:mini:calculator">
  <soapenv:Header/>
  <soapenv:Body>
    <cal:calculateRequest>
      <cal:operation>ADD</cal:operation>
      <cal:a>10</cal:a>
      <cal:b>5</cal:b>
    </cal:calculateRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

7. Check the headers again: leave only one enabled `Content-Type`, using the
   value above. Postman may add `application/xml` automatically when you select XML.
8. Click **Send**.

Postman's [official SOAP instructions](https://learning.postman.com/docs/use/send-requests/protocols/soap/making-soap-requests/)
explain the raw XML body and header settings.

## 5. Understand the request

| Part | Meaning in this project |
| --- | --- |
| `Envelope` | The outer wrapper identifying a SOAP message |
| `Header` | Optional SOAP metadata; empty here |
| `Body` | The calculation request |
| `calculateRequest` | The request element that selects our Java handler |
| `operation` | The arithmetic choice: `ADD`, `SUBTRACT`, `MULTIPLY`, or `DIVIDE` |
| `a` and `b` | The first and second numbers |
| `xmlns:cal` | Associates the `cal:` prefix with our calculator namespace |

The namespace `urn:mini:calculator` is an identifier; you do not open it in a
browser. Keep it exactly as shown. Prefix names such as `cal` can change as
long as they refer to the same namespace.

Keep the input elements in this order: **operation, a, b**. All three are
required by this project's XSD. Use uppercase operations and plain decimals
such as `2.5` or `-3`; scientific notation such as `1e3` is not accepted.

The **HTTP Headers tab** in Postman and the XML `<soapenv:Header>` are separate
things. Set `Content-Type` in Postman's tab.

## 6. Read the response

For ADD with 10 and 5, expect HTTP **200 OK** and a response like:

```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Header/>
  <SOAP-ENV:Body>
    <ns2:calculateResponse xmlns:ns2="urn:mini:calculator">
      <ns2:result>15</ns2:result>
    </ns2:calculateResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

The important value is `result`: **15**. Your response may use different XML
prefixes or whitespace and still mean exactly the same thing.

## 7. Try the other calculations

Change only the values inside `operation`, `a`, and `b`, then send again.

| operation | a | b | Expected result |
| --- | --- | --- | --- |
| ADD | 10 | 5 | 15 |
| SUBTRACT | 10 | 5 | 5 |
| MULTIPLY | 10 | 5 | 50 |
| DIVIDE | 10 | 5 | 2 |
| ADD | 0.1 | 0.2 | 0.3 |

Subtraction means `a - b`; division means `a / b`. The server uses Java
`BigDecimal`. Division rounds repeating results to 34 significant digits.

## 8. Recognize a SOAP Fault

Try `DIVIDE` with `a` = `10` and `b` = `0`.
This service returns HTTP **500** with a SOAP Fault containing:

```xml
<SOAP-ENV:Fault xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <faultcode>SOAP-ENV:Client</faultcode>
  <faultstring>Cannot divide by zero</faultstring>
</SOAP-ENV:Fault>
```

This fragment appears inside the response's SOAP Body. A Fault is the SOAP
error message. Here, `Client` means the request needs correcting. Change `b`
to a nonzero number and send again; you do not need to restart the app.

An unsupported operation such as `POWER`, or a missing `b` field, also produces
a client fault because the request fails schema validation. Read the response
body for details, even when the HTTP status is an error.

## 9. Use the terminal instead of Postman

Keep the server running, open a second terminal in the project folder, and run:

```sh
curl -sS http://localhost:8089/ws \
  -H 'Content-Type: text/xml; charset=utf-8' \
  -H 'SOAPAction: ""' \
  --data-binary @request.xml
```

`request.xml` is already included. The `@` tells curl to read the message from
that file. On Windows, run this as one line using `curl.exe`:

```powershell
curl.exe -sS http://localhost:8089/ws -H 'Content-Type: text/xml; charset=utf-8' -H 'SOAPAction: ""' --data-binary '@request.xml'
```

Edit `request.xml` to try different numbers or operations.

## 10. Find the relevant Java files

Paths below are relative to the project folder:

| File | What it does |
| --- | --- |
| `src/main/java/com/example/minisoap/MiniSoapApplication.java` | Starts Spring Boot |
| `src/main/resources/calculator.xsd` | Defines the allowed XML and operation values |
| `src/main/java/com/example/minisoap/WebServiceConfig.java` | Registers `/ws`, validation, and WSDL generation |
| `src/main/java/com/example/minisoap/CalculatorEndpoint.java` | Performs the calculation |
| `target/generated-sources/jaxb/` | Contains Java model classes generated during the build |

The endpoint uses `@PayloadRoot` to match `calculateRequest` in the calculator
namespace. `@RequestPayload` receives the Java request object; `@ResponsePayload`
makes Spring write the result into the SOAP response. See
[Spring's official service guide](https://spring.io/guides/gs/producing-web-service/)
for the framework's contract-first approach.

To add a new SOAP operation later, start with the XSD, rebuild to generate the
Java models, and implement the handler. Generated Java files are build output;
make contract changes in the XSD.

## Troubleshooting

| Problem | What to check |
| --- | --- |
| Port 8080 is already in use | Start with the 8089 command in step 2 |
| Connection refused | Confirm the server finished starting; check the port in the URL |
| WSDL opens, but browser cannot calculate | Send a POST with XML using Postman or curl |
| 404 response | Use `/ws` for requests and `/ws/calculator.wsdl` for the description |
| Content type error | Use one enabled `Content-Type: text/xml; charset=utf-8` header |
| HTTP 500 with a JSON error body | Check the headers, then inspect the Spring Boot terminal error and `Caused by:` lines; the status alone does not identify the cause |
| Validation fault | Check element order, namespace, uppercase operation, and both numbers |
| No matching endpoint | Check the exact `calculateRequest` name and `urn:mini:calculator` namespace |
| `mvnw` permission denied on Linux/macOS | Run `chmod +x mvnw`, then retry |
| First build cannot download files | Check internet access and Maven's error message |

For a permanent port setting, change `server.port=8089` in
`src/main/resources/application.properties`.

Your first practice task: send `MULTIPLY` with `a` = `6` and `b` = `7`.
You should receive **42**.
