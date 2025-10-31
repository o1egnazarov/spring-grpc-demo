package ru.noleg.courierservice.repository;

import org.springframework.stereotype.Repository;
import ru.noleg.courierservice.model.Courier;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CourierRepository {
    private final Map<String, Courier> couriers = new ConcurrentHashMap<>();

    public CourierRepository() {
        couriers.put("c1", new Courier("c1", "Иван", false, 55.75, 37.61));
        couriers.put("c2", new Courier("c2", "Анна", true, 55.76, 37.63));
        couriers.put("c3", new Courier("c3", "Павел", false, 55.77, 37.62));
    }

    public Optional<Courier> findAvailableCourier() {
        return couriers.values().stream()
                .filter(Courier::isAvailable)
                .findFirst();
    }

    public void setBusy(String courierId) {
        Courier courier = couriers.get(courierId);
        if (courier != null) courier.setAvailable(false);
    }

    public List<Courier> findAll() {
        return new ArrayList<>(couriers.values());
    }

    public void updateLocation(String courierId, double latitude, double longitude) {
        Courier courier = couriers.get(courierId);
        if (courier != null) {
            courier.setLatitude(latitude);
            courier.setLongitude(longitude);
            couriers.put(courierId, courier);
        }
    }
}
