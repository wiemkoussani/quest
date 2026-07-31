package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.fund.Fund;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class NoticeReportConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String opening;

  @Column(columnDefinition = "TEXT")
  private String representation;

  @OneToOne(fetch = FetchType.LAZY)
  private Fund fund;

  @ElementCollection(fetch = FetchType.LAZY)
  @CollectionTable(name = "NoticeReportConfiguration_report_notice_signature", joinColumns = @JoinColumn(name = "NoticeReportConfiguration_id"))
  private Set<ReportNoticeSignature> signatures;

  @ElementCollection(fetch = FetchType.LAZY)
  @CollectionTable(name = "NoticeReportConfiguration_report_notice_contact", joinColumns = @JoinColumn(name = "NoticeReportConfiguration_id"))
  private Set<ReportNoticeContact> contacts;

  public NoticeReportConfiguration() {
    signatures = new HashSet<ReportNoticeSignature>();
    contacts = new HashSet<ReportNoticeContact>();
  }
}
