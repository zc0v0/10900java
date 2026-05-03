package com.delivery.service;

import com.delivery.entity.Location;
import com.delivery.entity.Order;
import com.delivery.entity.Rider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PathPlanningService {

    private static final Logger log = LoggerFactory.getLogger(PathPlanningService.class);

    public List<Location> optimizeRoute(Rider rider, List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }

        Location currentLocation = rider.getCurrentLocation();
        List<Location> allLocations = new ArrayList<>();
        allLocations.add(currentLocation);

        for (Order order : orders) {
            if (order.getRestaurantLocation() != null) {
                allLocations.add(order.getRestaurantLocation());
            }
            if (order.getCustomerLocation() != null) {
                allLocations.add(order.getCustomerLocation());
            }
        }

        return solveTSP(allLocations);
    }

    private List<Location> solveTSP(List<Location> locations) {
        if (locations.size() <= 2) {
            return locations;
        }

        List<Location> unvisited = new ArrayList<>(locations.subList(1, locations.size()));
        List<Location> route = new ArrayList<>();
        route.add(locations.get(0));

        Location current = locations.get(0);

        while (!unvisited.isEmpty()) {
            Location nearest = findNearest(current, unvisited);
            route.add(nearest);
            unvisited.remove(nearest);
            current = nearest;
        }

        return route;
    }

    private Location findNearest(Location current, List<Location> candidates) {
        Location nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Location candidate : candidates) {
            double distance = current.distanceTo(candidate);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = candidate;
            }
        }

        return nearest;
    }

    public double calculateRouteDistance(List<Location> route) {
        if (route == null || route.size() < 2) {
            return 0.0;
        }

        double totalDistance = 0.0;
        for (int i = 0; i < route.size() - 1; i++) {
            totalDistance += route.get(i).distanceTo(route.get(i + 1));
        }

        return totalDistance;
    }

    public int calculateEstimatedTime(double distance, double averageSpeedKmPerHour) {
        if (distance <= 0) {
            return 0;
        }

        double timeInHours = distance / averageSpeedKmPerHour;
        double timeInMinutes = timeInHours * 60;

        int estimatedTime = (int) Math.ceil(timeInMinutes);

        estimatedTime += 5;

        return estimatedTime;
    }

    public int calculateOrderEstimatedTime(Order order) {
        Location restaurantLocation = order.getRestaurantLocation();
        Location customerLocation = order.getCustomerLocation();

        if (restaurantLocation == null || customerLocation == null) {
            return 30;
        }

        double distance = restaurantLocation.distanceTo(customerLocation);
        return calculateEstimatedTime(distance, 15.0);
    }

    public Map<String, Object> getRouteInfo(Rider rider, List<Order> orders) {
        Map<String, Object> routeInfo = new HashMap<>();

        List<Location> optimizedRoute = optimizeRoute(rider, orders);
        double totalDistance = calculateRouteDistance(optimizedRoute);
        int estimatedTime = calculateEstimatedTime(totalDistance, 15.0);

        routeInfo.put("riderId", rider.getId());
        routeInfo.put("riderName", rider.getName());
        routeInfo.put("orderCount", orders.size());
        routeInfo.put("route", optimizedRoute);
        routeInfo.put("totalDistanceKm", String.format("%.2f", totalDistance));
        routeInfo.put("estimatedTimeMinutes", estimatedTime);

        return routeInfo;
    }
}