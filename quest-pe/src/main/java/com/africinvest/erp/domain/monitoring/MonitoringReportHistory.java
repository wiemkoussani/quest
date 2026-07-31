package com.africinvest.erp.domain.monitoring;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "monitoring_report_history", indexes = {
        @Index(name = "idx_mrh_company_name", columnList = "company_name")
})
@Getter
@Setter
public class MonitoringReportHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "deal_id")
    private Long dealId;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name = "signal_count")
    private Integer signalCount;

    @Column(name = "stress_signal_count")
    private Integer stressSignalCount;

    @Column(name = "risk_alert_count")
    private Integer riskAlertCount;

    @Column(name = "opp_alert_count")
    private Integer oppAlertCount;

    @Column(name = "partial")
    private Boolean partial;

    /** Serialized {report, sourceArticles, financialSnapshot, lookbackDays} — see MonitoringReportHistoryService. */
    @Lob
    @Column(name = "report_json", columnDefinition = "LONGTEXT", nullable = false)
    private String reportJson;
}
