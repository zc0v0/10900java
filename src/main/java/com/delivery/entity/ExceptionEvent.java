package com.delivery.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exception_events")
public class ExceptionEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventNo;

    @Enumerated(EnumType.STRING)
    private ExceptionType type;

    @Enumerated(EnumType.STRING)
    private ExceptionSeverity severity;

    private String description;

    private Long orderId;
    private String orderNo;

    private Long riderId;
    private String riderName;

    private Long businessDistrictId;
    private String businessDistrictName;

    private LocalDateTime eventTime;

    @Enumerated(EnumType.STRING)
    private ExceptionStatus status;

    private String resolveNote;
    private String resolutionNote;
    private LocalDateTime resolveTime;
    private LocalDateTime resolutionTime;

    private Double impactScore;

    private LocalDateTime createTime;

    public ExceptionEvent() {
    }

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (eventTime == null) {
            eventTime = LocalDateTime.now();
        }
        if (status == null) {
            status = ExceptionStatus.OPEN;
        }
        if (impactScore == null) {
            impactScore = 0.0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEventNo() { return eventNo; }
    public void setEventNo(String eventNo) { this.eventNo = eventNo; }
    public ExceptionType getType() { return type; }
    public void setType(ExceptionType type) { this.type = type; }
    public ExceptionSeverity getSeverity() { return severity; }
    public void setSeverity(ExceptionSeverity severity) { this.severity = severity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getRiderId() { return riderId; }
    public void setRiderId(Long riderId) { this.riderId = riderId; }
    public String getRiderName() { return riderName; }
    public void setRiderName(String riderName) { this.riderName = riderName; }
    public Long getBusinessDistrictId() { return businessDistrictId; }
    public void setBusinessDistrictId(Long businessDistrictId) { this.businessDistrictId = businessDistrictId; }
    public String getBusinessDistrictName() { return businessDistrictName; }
    public void setBusinessDistrictName(String businessDistrictName) { this.businessDistrictName = businessDistrictName; }
    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }
    public ExceptionStatus getStatus() { return status; }
    public void setStatus(ExceptionStatus status) { this.status = status; }
    public String getResolveNote() { return resolveNote != null ? resolveNote : resolutionNote; }
    public void setResolveNote(String resolveNote) { 
        this.resolveNote = resolveNote; 
        this.resolutionNote = resolveNote;
    }
    public String getResolutionNote() { return resolutionNote != null ? resolutionNote : resolveNote; }
    public void setResolutionNote(String resolutionNote) { 
        this.resolutionNote = resolutionNote; 
        this.resolveNote = resolutionNote;
    }
    public LocalDateTime getResolveTime() { return resolveTime != null ? resolveTime : resolutionTime; }
    public void setResolveTime(LocalDateTime resolveTime) { 
        this.resolveTime = resolveTime; 
        this.resolutionTime = resolveTime;
    }
    public LocalDateTime getResolutionTime() { return resolutionTime != null ? resolutionTime : resolveTime; }
    public void setResolutionTime(LocalDateTime resolutionTime) { 
        this.resolutionTime = resolutionTime; 
        this.resolveTime = resolutionTime;
    }
    public Double getImpactScore() { return impactScore; }
    public void setImpactScore(Double impactScore) { this.impactScore = impactScore; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public static ExceptionEventBuilder builder() {
        return new ExceptionEventBuilder();
    }

    public static class ExceptionEventBuilder {
        private ExceptionEvent event = new ExceptionEvent();

        public ExceptionEventBuilder id(Long id) { event.setId(id); return this; }
        public ExceptionEventBuilder eventNo(String eventNo) { event.setEventNo(eventNo); return this; }
        public ExceptionEventBuilder type(ExceptionType type) { event.setType(type); return this; }
        public ExceptionEventBuilder severity(ExceptionSeverity severity) { event.setSeverity(severity); return this; }
        public ExceptionEventBuilder description(String description) { event.setDescription(description); return this; }
        public ExceptionEventBuilder orderId(Long orderId) { event.setOrderId(orderId); return this; }
        public ExceptionEventBuilder orderNo(String orderNo) { event.setOrderNo(orderNo); return this; }
        public ExceptionEventBuilder riderId(Long riderId) { event.setRiderId(riderId); return this; }
        public ExceptionEventBuilder riderName(String riderName) { event.setRiderName(riderName); return this; }
        public ExceptionEventBuilder businessDistrictId(Long businessDistrictId) { event.setBusinessDistrictId(businessDistrictId); return this; }
        public ExceptionEventBuilder businessDistrictName(String businessDistrictName) { event.setBusinessDistrictName(businessDistrictName); return this; }
        public ExceptionEventBuilder eventTime(LocalDateTime eventTime) { event.setEventTime(eventTime); return this; }
        public ExceptionEventBuilder status(ExceptionStatus status) { event.setStatus(status); return this; }
        public ExceptionEventBuilder resolveNote(String resolveNote) { event.setResolveNote(resolveNote); return this; }
        public ExceptionEventBuilder resolutionNote(String resolutionNote) { event.setResolutionNote(resolutionNote); return this; }
        public ExceptionEventBuilder resolveTime(LocalDateTime resolveTime) { event.setResolveTime(resolveTime); return this; }
        public ExceptionEventBuilder resolutionTime(LocalDateTime resolutionTime) { event.setResolutionTime(resolutionTime); return this; }
        public ExceptionEventBuilder impactScore(Double impactScore) { event.setImpactScore(impactScore); return this; }
        public ExceptionEventBuilder createTime(LocalDateTime createTime) { event.setCreateTime(createTime); return this; }

        public ExceptionEvent build() {
            return event;
        }
    }
}