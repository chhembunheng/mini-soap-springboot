package com.example.minisoap;

import java.math.BigDecimal;
import java.math.MathContext;
import com.example.minisoap.generated.CalculateRequest;
import com.example.minisoap.generated.CalculateResponse;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@Endpoint
public class CalculatorEndpoint {
    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "calculateRequest")
    @ResponsePayload
    public CalculateResponse calculate(@RequestPayload CalculateRequest request) {
        BigDecimal a = request.getA();
        BigDecimal b = request.getB();
        BigDecimal result = switch (request.getOperation()) {
            case ADD -> a.add(b);
            case SUBTRACT -> a.subtract(b);
            case MULTIPLY -> a.multiply(b);
            case DIVIDE -> {
                if (b.signum() == 0) {
                    throw new DivisionByZeroException();
                }
                // Round repeating decimals to 34 significant digits.
                yield a.divide(b, MathContext.DECIMAL128);
            }
        };
        CalculateResponse response = new CalculateResponse();
        response.setResult(result);
        return response;
    }

    @SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "Cannot divide by zero")
    public static class DivisionByZeroException extends RuntimeException {
        public DivisionByZeroException() {
            super("Cannot divide by zero");
        }
    }
}
