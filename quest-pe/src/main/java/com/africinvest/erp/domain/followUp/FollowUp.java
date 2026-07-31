package com.africinvest.erp.domain.followUp;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.SynonymParameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.List;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
public class FollowUp {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Activity activity;

  @ManyToMany
  private Set<AfricinvestEntitySummary> relatedTo;

  private String name;

  private String description;

  private Date dueDate;

  @ManyToOne
  private SynonymParameter status;

  @ManyToMany
  private Set<AIUser> responsibles;

  @OneToMany(fetch = FetchType.LAZY)
  private List<Document> documents;

  @Column
  private Boolean auditField = false;
}
