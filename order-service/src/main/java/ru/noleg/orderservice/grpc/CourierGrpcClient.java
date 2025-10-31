package ru.noleg.orderservice.grpc;

import ru.noleg.delivery.CourierServiceGrpc;
import ru.noleg.delivery.Delivery;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CourierGrpcClient {

    private final static Logger LOGGER = LoggerFactory.getLogger(CourierGrpcClient.class);

    @GrpcClient("courier-service")
    private CourierServiceGrpc.CourierServiceBlockingStub courierStub;

    public String assignCourier() {
        try {
            LOGGER.info("Calling courier-service to assign courier...");
            Delivery.AssignCourierResponse response = courierStub.assignCourier(
                    Delivery.AssignCourierRequest.newBuilder()
                            .setOrderId("temp")
                            .build()
            );
            return response.getCourierId();
        } catch (StatusRuntimeException e) {
            LOGGER.error("gRPC error calling courier-service: {}", e.getStatus(), e);
            return "unavailable";
        }
    }
}