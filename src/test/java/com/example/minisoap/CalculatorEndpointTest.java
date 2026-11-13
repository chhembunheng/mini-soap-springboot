package com.example.minisoap;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.xml.transform.StringSource;
import static org.springframework.ws.test.server.RequestCreators.withPayload;
import static org.springframework.ws.test.server.ResponseMatchers.*;

@SpringBootTest
class CalculatorEndpointTest {
    @Autowired ApplicationContext context;
    private MockWebServiceClient client;

    @BeforeEach
    void setup() {
        client = MockWebServiceClient.createClient(context);
    }

    @ParameterizedTest
    @CsvSource({"ADD,0.1,0.2,0.3", "SUBTRACT,5,8,-3", "MULTIPLY,2.5,4,10.0", "DIVIDE,9,2,4.5"})
    void calculatesThroughSoap(String operation, String a, String b, String expected) {
        client.sendRequest(withPayload(request(operation, a, b)))
                .andExpect(noFault())
                .andExpect(xpath("/c:calculateResponse/c:result", Map.of("c", WebServiceConfig.NAMESPACE))
                        .evaluatesTo(expected));
    }

    @Test
    void divisionByZeroReturnsClientFault() {
        client.sendRequest(withPayload(request("DIVIDE", "5", "0")))
                .andExpect(clientOrSenderFault("Cannot divide by zero"));
    }

    @Test
    void invalidOperationReturnsClientFault() {
        client.sendRequest(withPayload(request("POWER", "2", "3")))
                .andExpect(clientOrSenderFault());
    }

    @Test
    void missingNumberReturnsClientFault() {
        client.sendRequest(withPayload(new StringSource("""
                <c:calculateRequest xmlns:c="urn:mini:calculator">
                  <c:operation>ADD</c:operation><c:a>5</c:a>
                </c:calculateRequest>
                """))).andExpect(clientOrSenderFault());
    }

    private StringSource request(String operation, String a, String b) {
        return new StringSource("""
                <c:calculateRequest xmlns:c="urn:mini:calculator">
                  <c:operation>%s</c:operation><c:a>%s</c:a><c:b>%s</c:b>
                </c:calculateRequest>
                """.formatted(operation, a, b));
    }
}
