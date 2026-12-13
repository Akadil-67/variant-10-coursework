package com.example.orders.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.orders.service.PaymentServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

class PaymentAdapterTest {

    private PaymentAdapter adapterFor(MockRestServiceServer[] holder) {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://payment.test");
        holder[0] = MockRestServiceServer.bindTo(builder).build();
        return new PaymentAdapter(builder.build());
    }

    @Test
    void ignoresNewFieldsFromExternalSystem() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        PaymentAdapter adapter = adapterFor(holder);
        holder[0].expect(requestTo("http://payment.test/payments"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"orderId\":1,\"status\":\"PAID\",\"newField\":\"x\"}",
                        MediaType.APPLICATION_JSON));

        assertThat(adapter.pay(1L, 500).approved()).isTrue();
        holder[0].verify();
    }

    @Test
    void declinedPaymentIsNotApproved() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        PaymentAdapter adapter = adapterFor(holder);
        holder[0].expect(requestTo("http://payment.test/payments"))
                .andRespond(withSuccess("{\"orderId\":2,\"status\":\"DECLINED\"}",
                        MediaType.APPLICATION_JSON));

        assertThat(adapter.pay(2L, 20000).approved()).isFalse();
    }

    @Test
    void unknownStatusIsTreatedAsExternalFailure() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        PaymentAdapter adapter = adapterFor(holder);
        holder[0].expect(requestTo("http://payment.test/payments"))
                .andRespond(withSuccess("{\"orderId\":3,\"status\":\"WEIRD\"}",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> adapter.pay(3L, 100))
                .isInstanceOf(PaymentServiceUnavailableException.class);
    }

    @Test
    void serverErrorSurfacesAsHttpServerError() {
        MockRestServiceServer[] holder = new MockRestServiceServer[1];
        PaymentAdapter adapter = adapterFor(holder);
        holder[0].expect(requestTo("http://payment.test/payments")).andRespond(withServerError());

        assertThatThrownBy(() -> adapter.pay(4L, 100))
                .isInstanceOf(HttpServerErrorException.class);
    }
}
