package com.africinvest.erp.domain.mailing;

import com.africinvest.erp.enumerations.MailJobStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@ToString(exclude = "mailInfos")
public class MailJob {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(updatable = false)
  private Date creationDate = new Date();

  private Long templateId;

  private String subject;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MailJobStatusEnum status;

  private Double progress;

  @OneToMany(cascade = CascadeType.ALL)
  private List<MassMailInfo> mailInfos;

  public MailJob() {
    this.mailInfos = new ArrayList<>();
  }
}
