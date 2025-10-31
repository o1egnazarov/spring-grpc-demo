package ru.noleg.orderservice.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.noleg.delivery.Delivery;
import ru.noleg.delivery.OrderServiceGrpc;
import ru.noleg.orderservice.model.Order;

@GrpcService
public class OrderServiceImpl extends OrderServiceGrpc.OrderServiceImplBase {

    private final static Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final CourierGrpcClient courierGrpcClient;

    public OrderServiceImpl(CourierGrpcClient courierGrpcClient) {
        this.courierGrpcClient = courierGrpcClient;
    }

    @Override
    public void createOrder(Delivery.CreateOrderRequest request,
                            StreamObserver<Delivery.CreateOrderResponse> responseObserver) {
        try {
            LOGGER.info("Received new order from user {}", request.getUserId());

            // Вызываем другой сервис, чтобы назначить курьера
            String courierId = courierGrpcClient.assignCourier();

            // Создаём внутренний объект заказа
            Order order = Order.create(
                    request.getUserId(),
                    request.getAddress(),
                    request.getItemsList(),
                    courierId
            );

            // Формируем gRPC ответ клиенту
            Delivery.CreateOrderResponse response = Delivery.CreateOrderResponse.newBuilder()
                    .setOrderId(order.getOrderId())
                    .setAssignedCourierId(order.getAssignedCourierId())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            LOGGER.info("Order {} created and assigned to courier {}", order.getOrderId(), courierId);
        } catch (Exception e) {
            LOGGER.error("Failed to create order", e);
            responseObserver.onError(e);
        }
    }
}
