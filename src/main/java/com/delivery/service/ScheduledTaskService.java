package com.delivery.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private DataSimulationService dataSimulationService;

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ExceptionService exceptionService;

    @Autowired
    private BusinessDistrictService businessDistrictService;

    private boolean isSimulationEnabled = true;
    private int orderGenerationInterval = 5000;
    private int ordersPerBatch = 1;

    @Scheduled(fixedRateString = "${dispatch.order.interval:5000}")
    public void generateOrders() {
        if (!isSimulationEnabled) {
            return;
        }

        try {
            dataSimulationService.generateBatchOrders(ordersPerBatch);
            log.debug("生成了 {} 个新订单", ordersPerBatch);
        } catch (Exception e) {
            log.error("生成订单时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.process.interval:2000}")
    public void processPendingOrders() {
        try {
            dispatchService.processPendingOrders();
        } catch (Exception e) {
            log.error("处理待派单订单时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.progress.interval:3000}")
    public void simulateOrderProgress() {
        if (!isSimulationEnabled) {
            return;
        }

        try {
            orderService.simulateOrderProgress();
        } catch (Exception e) {
            log.error("模拟订单进度时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.rider.movement.interval:1000}")
    public void simulateRiderMovement() {
        if (!isSimulationEnabled) {
            return;
        }

        try {
            dataSimulationService.simulateRiderMovement();
        } catch (Exception e) {
            log.error("模拟骑手移动时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.timeout.check.interval:10000}")
    public void checkTimeoutOrders() {
        try {
            exceptionService.handleTimeoutOrders();
        } catch (Exception e) {
            log.error("检查超时订单时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.rider.performance.interval:30000}")
    public void checkRiderPerformance() {
        try {
            exceptionService.checkRiderPerformance();
        } catch (Exception e) {
            log.error("检查骑手表现时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.circuit.breaker.interval:60000}")
    public void checkCircuitBreakerRecovery() {
        try {
            exceptionService.checkCircuitBreakerRecovery();
        } catch (Exception e) {
            log.error("检查熔断恢复时发生错误: {}", e.getMessage(), e);
        }
    }

    @Scheduled(fixedRateString = "${dispatch.district.stats.interval:15000}")
    public void updateDistrictStats() {
        try {
            businessDistrictService.updateDistrictStats();
        } catch (Exception e) {
            log.error("更新商圈统计时发生错误: {}", e.getMessage(), e);
        }
    }

    public boolean isSimulationEnabled() {
        return isSimulationEnabled;
    }

    public void setSimulationEnabled(boolean simulationEnabled) {
        isSimulationEnabled = simulationEnabled;
        log.info("模拟服务已 {}", simulationEnabled ? "启用" : "禁用");
    }

    public int getOrderGenerationInterval() {
        return orderGenerationInterval;
    }

    public void setOrderGenerationInterval(int interval) {
        this.orderGenerationInterval = interval;
        log.info("订单生成间隔已设置为 {} 毫秒", interval);
    }

    public int getOrdersPerBatch() {
        return ordersPerBatch;
    }

    public void setOrdersPerBatch(int count) {
        this.ordersPerBatch = count;
        log.info("每批订单数量已设置为 {}", count);
    }
}