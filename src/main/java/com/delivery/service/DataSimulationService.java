package com.delivery.service;

import com.delivery.entity.*;
import com.delivery.repository.BusinessDistrictRepository;
import com.delivery.repository.OrderRepository;
import com.delivery.repository.RiderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DataSimulationService {

    private static final Logger log = LoggerFactory.getLogger(DataSimulationService.class);

    @Autowired
    private BusinessDistrictRepository businessDistrictRepository;

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private DispatchService dispatchService;

    private final AtomicLong orderCounter = new AtomicLong(0);
    private final AtomicLong riderCounter = new AtomicLong(0);
    private final AtomicLong districtCounter = new AtomicLong(0);

    private final Random random = new Random();

    private final String[] restaurantNames = {
        "美味中餐厅", "川味火锅城", "日式料理店", "韩式烤肉坊", "西餐厅",
        "汉堡快餐店", "披萨店", "麻辣烫", "过桥米线", "黄焖鸡米饭",
        "兰州拉面", "沙县小吃", "重庆小面", "螺蛳粉", "桂林米粉",
        "炸鸡店", "奶茶店", "咖啡店", "包子铺", "饺子馆"
    };

    private final String[] customerNames = {
        "张先生", "李女士", "王先生", "赵女士", "刘先生",
        "陈女士", "杨先生", "黄女士", "周先生", "吴女士",
        "郑先生", "孙女士", "胡先生", "朱女士", "林先生"
    };

    private final String[] riderNames = {
        "刘强", "张伟", "李明", "王鹏", "陈阳",
        "杨洋", "黄磊", "周杰", "吴涛", "郑军",
        "赵云", "钱磊", "孙浩", "马超", "朱龙"
    };

    private final String[] districtNames = {
        "中心商务区", "大学城商圈", "科技园商圈", "居民区商圈", "火车站商圈"
    };

    private List<BusinessDistrict> districts = new ArrayList<>();

    @PostConstruct
    @Transactional
    public void initializeData() {
        log.info("开始初始化测试数据...");

        initBusinessDistricts();
        initRiders();

        districts = businessDistrictRepository.findAll();

        log.info("测试数据初始化完成: 商圈 {} 个, 骑手 {} 名", 
                businessDistrictRepository.count(), riderRepository.count());
    }

    @Transactional
    public void initBusinessDistricts() {
        if (businessDistrictRepository.count() > 0) {
            log.info("商圈数据已存在，跳过初始化");
            return;
        }

        double[] centerLats = {39.9042, 39.9142, 39.8942, 39.9242, 39.8842};
        double[] centerLngs = {116.4074, 116.4174, 116.3974, 116.4274, 116.3874};
        double[] radii = {3.0, 2.5, 3.5, 2.0, 2.8};

        for (int i = 0; i < districtNames.length; i++) {
            BusinessDistrict district = BusinessDistrict.builder()
                    .districtNo("D" + String.format("%03d", districtCounter.incrementAndGet()))
                    .name(districtNames[i])
                    .description(districtNames[i] + "配送区域")
                    .center(Location.builder()
                            .latitude(centerLats[i])
                            .longitude(centerLngs[i])
                            .build())
                    .radius(radii[i])
                    .build();
            
            businessDistrictRepository.save(district);
            log.info("创建商圈: {}", district.getName());
        }
    }

    @Transactional
    public void initRiders() {
        if (riderRepository.count() > 0) {
            log.info("骑手数据已存在，跳过初始化");
            return;
        }

        List<BusinessDistrict> allDistricts = businessDistrictRepository.findAll();

        for (int i = 0; i < 15; i++) {
            BusinessDistrict district = allDistricts.get(i % allDistricts.size());
            
            double latOffset = (random.nextDouble() - 0.5) * 0.02;
            double lngOffset = (random.nextDouble() - 0.5) * 0.02;

            Rider rider = Rider.builder()
                    .riderNo("R" + String.format("%05d", riderCounter.incrementAndGet()))
                    .name(riderNames[i])
                    .phone("138" + String.format("%08d", random.nextInt(100000000)))
                    .businessDistrictId(district.getId())
                    .businessDistrictName(district.getName())
                    .currentLocation(Location.builder()
                            .latitude(district.getCenter().getLatitude() + latOffset)
                            .longitude(district.getCenter().getLongitude() + lngOffset)
                            .build())
                    .status(RiderStatus.AVAILABLE)
                    .currentOrderCount(0)
                    .maxOrderCapacity(4 + random.nextInt(3))
                    .score(85.0 + random.nextDouble() * 15.0)
                    .onTimeRate(90.0 + random.nextDouble() * 10.0)
                    .totalDeliveredOrders(random.nextInt(50))
                    .totalTimeoutOrders(random.nextInt(3))
                    .isCircuitBreakerOpen(false)
                    .build();
            
            riderRepository.save(rider);
            log.info("创建骑手: {} - {}", rider.getName(), district.getName());
        }
    }

    @Transactional
    public Order generateRandomOrder() {
        if (districts.isEmpty()) {
            districts = businessDistrictRepository.findAll();
        }

        if (districts.isEmpty()) {
            log.warn("没有可用的商圈数据");
            return null;
        }

        BusinessDistrict district = districts.get(random.nextInt(districts.size()));

        double latOffset = (random.nextDouble() - 0.5) * 0.03;
        double lngOffset = (random.nextDouble() - 0.5) * 0.03;

        double restaurantLat = district.getCenter().getLatitude() + latOffset;
        double restaurantLng = district.getCenter().getLongitude() + lngOffset;

        double customerLatOffset = (random.nextDouble() - 0.5) * 0.04;
        double customerLngOffset = (random.nextDouble() - 0.5) * 0.04;

        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                + String.format("%04d", orderCounter.incrementAndGet());

        Order order = Order.builder()
                .orderNo(orderNo)
                .businessDistrictId(district.getId())
                .businessDistrictName(district.getName())
                .restaurantName(restaurantNames[random.nextInt(restaurantNames.length)])
                .restaurantLocation(Location.builder()
                        .latitude(restaurantLat)
                        .longitude(restaurantLng)
                        .build())
                .customerName(customerNames[random.nextInt(customerNames.length)])
                .customerPhone("13" + String.format("%09d", random.nextInt(1000000000)))
                .customerAddress("北京市朝阳区某街道" + (random.nextInt(1000) + 1) + "号")
                .customerLocation(Location.builder()
                        .latitude(restaurantLat + customerLatOffset)
                        .longitude(restaurantLng + customerLngOffset)
                        .build())
                .orderAmount(20.0 + random.nextDouble() * 80.0)
                .status(OrderStatus.PENDING)
                .isTimeout(false)
                .reassignmentCount(0)
                .build();

        return orderService.createOrder(order);
    }

    @Transactional
    public void generateBatchOrders(int count) {
        for (int i = 0; i < count; i++) {
            try {
                Order order = generateRandomOrder();
                if (order != null) {
                    log.debug("生成订单: {}", order.getOrderNo());
                }
            } catch (Exception e) {
                log.error("生成订单失败: {}", e.getMessage(), e);
            }
        }
    }

    @Transactional
    public void simulateRiderMovement() {
        List<Rider> allRiders = riderRepository.findAll();

        for (Rider rider : allRiders) {
            if (rider.getCurrentLocation() != null && 
                (rider.getStatus() == RiderStatus.AVAILABLE || rider.getStatus() == RiderStatus.BUSY)) {
                
                double latChange = (random.nextDouble() - 0.5) * 0.002;
                double lngChange = (random.nextDouble() - 0.5) * 0.002;

                Location newLocation = Location.builder()
                        .latitude(rider.getCurrentLocation().getLatitude() + latChange)
                        .longitude(rider.getCurrentLocation().getLongitude() + lngChange)
                        .build();
                
                rider.setCurrentLocation(newLocation);
                riderRepository.save(rider);
            }
        }
    }

    public Map<String, Object> getSimulationStatus() {
        Map<String, Object> status = new HashMap<>();
        
        status.put("totalOrders", orderRepository.count());
        status.put("totalRiders", riderRepository.count());
        status.put("totalDistricts", businessDistrictRepository.count());
        
        status.put("pendingOrders", orderRepository.countByStatus(OrderStatus.PENDING));
        status.put("assignedOrders", orderRepository.countByStatus(OrderStatus.ASSIGNED));
        status.put("deliveringOrders", orderRepository.countByStatus(OrderStatus.DELIVERING));
        status.put("completedOrders", orderRepository.countByStatus(OrderStatus.DELIVERED));
        
        status.put("availableRiders", riderRepository.countAvailableByBusinessDistrictId(0L));
        status.put("busyRiders", riderRepository.countBusyByBusinessDistrictId(0L));
        
        return status;
    }
}