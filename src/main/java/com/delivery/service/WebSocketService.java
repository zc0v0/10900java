package com.delivery.service;

import com.delivery.entity.ExceptionEvent;
import com.delivery.entity.Order;
import com.delivery.entity.Rider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebSocketService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketService.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void notifyNewOrder(Order order) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "NEW_ORDER");
        message.put("data", order);
        messagingTemplate.convertAndSend("/topic/orders", message);
        log.debug("WebSocket: 发送新订单通知 - {}", order.getOrderNo());
    }

    public void notifyOrderUpdate(Order order) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "ORDER_UPDATE");
        message.put("data", order);
        messagingTemplate.convertAndSend("/topic/orders", message);
        log.debug("WebSocket: 发送订单更新通知 - {}", order.getOrderNo());
    }

    public void notifyRiderUpdate(Rider rider) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "RIDER_UPDATE");
        message.put("data", rider);
        messagingTemplate.convertAndSend("/topic/riders", message);
        log.debug("WebSocket: 发送骑手更新通知 - {}", rider.getName());
    }

    public void notifyException(ExceptionEvent event) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "EXCEPTION");
        message.put("data", event);
        messagingTemplate.convertAndSend("/topic/exceptions", message);
        log.warn("WebSocket: 发送异常事件通知 - {}", event.getType());
    }

    public void notifyDashboardUpdate(Map<String, Object> dashboardData) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "DASHBOARD_UPDATE");
        message.put("data", dashboardData);
        messagingTemplate.convertAndSend("/topic/dashboard", message);
    }

    public void notifyHeatmapUpdate(Map<String, Object> heatmapData) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "HEATMAP_UPDATE");
        message.put("data", heatmapData);
        messagingTemplate.convertAndSend("/topic/heatmap", message);
    }
}