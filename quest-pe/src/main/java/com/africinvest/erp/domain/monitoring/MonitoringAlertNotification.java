package com.africinvest.erp.domain.monitoring;

import com.africinvest.erp.domain.company.AlertNotification;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Persisted record of an alert produced by the proactive monitoring pipeline.
 * Extends AlertNotification so it surfaces in the existing alert center.
 * Parent fields used: subject (alert title), description (body + recommendation),
 * creationDate, genericType=ALL, status=UNSEEN, state=UNREAD.
 */
@Entity
@Getter
@Setter
public class MonitoringAlertNotification extends AlertNotification {

    @Column(name = "deal_id")
    private Long dealId;

    @Column(name = "company_name")
    private String companyName;

    /** risk | opportunity — monitoring-specific type distinct from parent alertType enum */
    @Column(name = "monitoring_type")
    private String monitoringType;

    /** high | medium | watch */
    @Column(name = "alert_severity")
    private String alertSeverity;

    @Column(name = "alert_category")
    private String alertCategory;

    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;

    /** IDs of AIUser records to whom this was push-notified (high-severity only). */
    @ElementCollection
    @CollectionTable(name = "monitoring_alert_notification_receivers",
            joinColumns = @JoinColumn(name = "notification_id"))
    @Column(name = "receiver_id")
    private Set<Long> receiverIds;
}
