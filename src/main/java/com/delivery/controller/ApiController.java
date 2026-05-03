package com.delivery.controller;

import com.delivery.entity.*;
import com.delivery.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RiderService riderService;

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private BusinessDistrictService businessDistrictService;

    @Autowired
    private ExceptionService exceptionService;

    @Autowired
    private DataSimulationService dataSimulationService;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @Autowired
    private WebSocketService webSocketService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        long totalOrders = orderService.countOrdersByStatus(OrderStatus.DELIVERED)
                + orderService.countOrdersByStatus(OrderStatus.DELIVERING)
                + orderService.countOrdersByStatus(OrderStatus.ASSIGNED)
                + orderService.countOrdersByStatus(OrderStatus.PENDING);
        
        long pendingOrders = orderService.countOrdersByStatus(OrderStatus.PENDING);
        long deliveringOrders = orderService.countOrdersByStatus(OrderStatus.DELIVERING);
        long completedOrders = orderService.countOrdersByStatus(OrderStatus.DELIVERED);

        List<Rider> allRiders = riderService.getAllRiders();
        long availableRiders = allRiders.stream()
                .filter(r -> r.getStatus() == RiderStatus.AVAILABLE && !Boolean.TRUE.equals(r.getIsCircuitBreakerOpen()))
                .count();
        long busyRiders = allRiders.stream()
                .filter(r -> r.getStatus() == RiderStatus.BUSY)
                .count();
        long circuitBreakerRiders = allRiders.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsCircuitBreakerOpen()))
                .count();

        long openExceptions = exceptionService.getOpenExceptionCount();

        dashboard.put("totalOrders", totalOrders);
        dashboard.put("pendingOrders", pendingOrders);
        dashboard.put("deliveringOrders", deliveringOrders);
        dashboard.put("completedOrders", completedOrders);
        
        dashboard.put("totalRiders", allRiders.size());
        dashboard.put("availableRiders", availableRiders);
        dashboard.put("busyRiders", busyRiders);
        dashboard.put("circuitBreakerRiders", circuitBreakerRiders);
        
        dashboard.put("openExceptions", openExceptions);
        dashboard.put("isSimulationEnabled", scheduledTaskService.isSimulationEnabled());

        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long districtId) {
        
        List<Order> orders;
        
        if (status != null && districtId != null) {
            orders = orderService.getOrdersByBusinessDistrictId(districtId).stream()
                    .filter(o -> o.getStatus() == status)
                    .collect(java.util.stream.Collectors.toList());
        } else if (status != null) {
            orders = orderService.getPendingOrders();
            if (status != OrderStatus.PENDING) {
                orders = orderService.getActiveOrders().stream()
                        .filter(o -> o.getStatus() == status)
                        .collect(java.util.stream.Collectors.toList());
            }
        } else if (districtId != null) {
            orders = orderService.getOrdersByBusinessDistrictId(districtId);
        } else {
            orders = orderService.getActiveOrders();
        }

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order);
        webSocketService.notifyNewOrder(createdOrder);
        return ResponseEntity.ok(createdOrder);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        
        Order updatedOrder = orderService.updateOrderStatus(id, status);
        if (updatedOrder == null) {
            return ResponseEntity.notFound().build();
        }
        webSocketService.notifyOrderUpdate(updatedOrder);
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/riders")
    public ResponseEntity<List<Rider>> getRiders(
            @RequestParam(required = false) Long districtId) {
        
        List<Rider> riders;
        
        if (districtId != null) {
            riders = riderService.getRidersByDistrictId(districtId);
        } else {
            riders = riderService.getAllRiders();
        }

        return ResponseEntity.ok(riders);
    }

    @GetMapping("/riders/{id}")
    public ResponseEntity<Rider> getRiderById(@PathVariable Long id) {
        Rider rider = riderService.getRiderById(id);
        if (rider == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rider);
    }

    @GetMapping("/districts")
    public ResponseEntity<List<BusinessDistrict>> getDistricts() {
        List<BusinessDistrict> districts = businessDistrictService.getAllDistricts();
        return ResponseEntity.ok(districts);
    }

    @GetMapping("/districts/{id}")
    public ResponseEntity<BusinessDistrict> getDistrictById(@PathVariable Long id) {
        BusinessDistrict district = businessDistrictService.getDistrictById(id);
        if (district == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(district);
    }

    @GetMapping("/heatmap")
    public ResponseEntity<Map<String, Object>> getHeatmap() {
        Map<String, Object> heatmapData = businessDistrictService.getHeatmapData();
        return ResponseEntity.ok(heatmapData);
    }

    @GetMapping("/report")
    public ResponseEntity<Map<String, Object>> getPerformanceReport(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime) : null;
        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime) : null;
        
        Map<String, Object> report = businessDistrictService.getPerformanceReport(start, end);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/exceptions")
    public ResponseEntity<List<ExceptionEvent>> getExceptions(
            @RequestParam(required = false, defaultValue = "30") int minutes) {
        
        List<ExceptionEvent> events = exceptionService.getRecentEvents(minutes);
        return ResponseEntity.ok(events);
    }

    @PostMapping("/exceptions/{id}/resolve")
    public ResponseEntity<ExceptionEvent> resolveException(@PathVariable Long id) {
        exceptionService.resolveEvent(id);
        ExceptionEvent event = exceptionService.getRecentEvents(60).stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);
        return ResponseEntity.ok(event);
    }

    @GetMapping("/simulation/status")
    public ResponseEntity<Map<String, Object>> getSimulationStatus() {
        Map<String, Object> status = dataSimulationService.getSimulationStatus();
        status.put("isSimulationEnabled", scheduledTaskService.isSimulationEnabled());
        return ResponseEntity.ok(status);
    }

    @PostMapping("/simulation/toggle")
    public ResponseEntity<Map<String, Object>> toggleSimulation() {
        boolean current = scheduledTaskService.isSimulationEnabled();
        scheduledTaskService.setSimulationEnabled(!current);
        
        Map<String, Object> result = new HashMap<>();
        result.put("isSimulationEnabled", !current);
        result.put("message", "模拟服务已" + (!current ? "启用" : "禁用"));
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/simulation/generate")
    public ResponseEntity<Map<String, Object>> generateOrders(
            @RequestParam(required = false, defaultValue = "10") int count) {
        
        dataSimulationService.generateBatchOrders(count);
        businessDistrictService.updateDistrictStats();
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "成功生成 " + count + " 个订单");
        result.put("count", count);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/simulation/settings")
    public ResponseEntity<Map<String, Object>> updateSimulationSettings(
            @RequestParam(required = false) Integer ordersPerBatch,
            @RequestParam(required = false) Integer intervalMs) {
        
        Map<String, Object> result = new HashMap<>();
        
        if (ordersPerBatch != null) {
            scheduledTaskService.setOrdersPerBatch(ordersPerBatch);
            result.put("ordersPerBatch", ordersPerBatch);
        }
        
        if (intervalMs != null) {
            scheduledTaskService.setOrderGenerationInterval(intervalMs);
            result.put("intervalMs", intervalMs);
        }
        
        result.put("message", "设置已更新");
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/riders")
    public ResponseEntity<Map<String, Object>> recruitRider(
            @RequestParam String name,
            @RequestParam(required = false) String phone,
            @RequestParam Long districtId,
            @RequestParam(required = false, defaultValue = "5") Integer maxCapacity,
            @RequestParam(required = false, defaultValue = "95.0") Double initialScore,
            @RequestParam(required = false, defaultValue = "AVAILABLE") String statusStr) {
        
        try {
            RiderStatus status = RiderStatus.valueOf(statusStr.toUpperCase());
            Rider rider = riderService.recruitRider(name, phone, districtId, maxCapacity, initialScore, status);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "骑手招募成功");
            result.put("rider", rider);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "招募失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/riders/{id}")
    public ResponseEntity<Map<String, Object>> fireRider(@PathVariable Long id) {
        boolean success = riderService.fireRider(id);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("success", true);
            result.put("message", "骑手已裁退");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "骑手不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/riders/{id}/status")
    public ResponseEntity<Map<String, Object>> updateRiderStatus(
            @PathVariable Long id,
            @RequestParam String statusStr) {
        
        try {
            RiderStatus status = RiderStatus.valueOf(statusStr.toUpperCase());
            Rider rider = riderService.updateRiderStatus(id, status);
            
            Map<String, Object> result = new HashMap<>();
            if (rider != null) {
                result.put("success", true);
                result.put("message", "状态已更新");
                result.put("rider", rider);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "骑手不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}