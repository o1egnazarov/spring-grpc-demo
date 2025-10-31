package ru.noleg.courierservice.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.noleg.courierservice.model.Courier;
import ru.noleg.courierservice.repository.CourierRepository;
import ru.noleg.delivery.CourierServiceGrpc;
import ru.noleg.delivery.Delivery;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@GrpcService
public class CourierServiceImpl extends CourierServiceGrpc.CourierServiceImplBase {

    private final Logger LOGGER = LoggerFactory.getLogger(CourierServiceImpl.class);

    private final CourierRepository courierRepository;

    public CourierServiceImpl(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    @Override
    public void assignCourier(Delivery.AssignCourierRequest request,
                              StreamObserver<Delivery.AssignCourierResponse> responseObserver) {
        LOGGER.info("Assigning courier for order: {}", request.getOrderId());

        Optional<Courier> courierOpt = courierRepository.findAvailableCourier();

        if (courierOpt.isEmpty()) {
            LOGGER.warn(" No couriers available!");
            responseObserver.onError(new RuntimeException("No couriers available"));
            return;
        }

        Courier courier = courierOpt.get();
        courierRepository.setBusy(courier.getId());

        Delivery.AssignCourierResponse response = Delivery.AssignCourierResponse.newBuilder()
                .setCourierId(courier.getId())

                .setCourierName(courier.getName())
                .build();

        LOGGER.info("Courier {} assigned to order {}", courier.getName(), request.getOrderId());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Client streaming: курьер шлёт поток координат; сервер считает количество точек и возвращает summary.
     */
    @Override
    public StreamObserver<Delivery.CourierLocation> reportLocations(StreamObserver<Delivery.ReportSummary> responseObserver) {
        AtomicInteger count = new AtomicInteger(0);

        return new StreamObserver<>() {
            @Override
            public void onNext(Delivery.CourierLocation loc) {
                count.incrementAndGet();
                LOGGER.info(" Received loc from courier {}: lat={}, lon={}, ts={}",
                        loc.getCourierId(),
                        loc.getLatitude(),
                        loc.getLongitude(),
                        loc.getTimestamp()
                );
                courierRepository.updateLocation(loc.getCourierId(), loc.getLatitude(), loc.getLongitude());
            }

            @Override
            public void onCompleted() {
                Delivery.ReportSummary summary = Delivery.ReportSummary.newBuilder()
                        .setTotalPointsSent(count.get())
                        .build();
                responseObserver.onNext(summary);
                responseObserver.onCompleted();
                LOGGER.info("ReportLocations completed, total points={}", count.get());
            }

            @Override
            public void onError(Throwable t) {
                LOGGER.error("reportLocations stream error", t);
            }
        };
    }
}
