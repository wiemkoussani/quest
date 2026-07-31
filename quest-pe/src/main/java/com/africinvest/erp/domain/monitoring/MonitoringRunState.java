package com.africinvest.erp.domain.monitoring;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "monitoring_run_state", indexes = {
        @Index(name = "idx_mrs_deal_id", columnList = "deal_id", unique = true)
})
@Getter
@Setter
public class MonitoringRunState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deal_id", nullable = false, unique = true)
    private Long dealId;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "last_run_at")
    private LocalDateTime lastRunAt;

    /** JSON array of alert fingerprints notified last run — prevents re-push of same alert. */
    @Column(name = "last_notified_fingerprints", columnDefinition = "TEXT")
    private String lastNotifiedFingerprints;

    /** Raw FinancialContextBuilder output from last run — diff baseline for next run. */
    @Lob
    @Column(name = "last_snapshot_text", columnDefinition = "LONGTEXT")
    private String lastSnapshotText;
}
