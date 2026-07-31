package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.enumerations.MissionAdvanceStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class MissionAdvance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String title;
  @Column
  private String description;
  @Column
  private Date receivedBefore;
  @Column
  private Double amount;
  @ManyToOne
  private Currency currency;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MissionAdvanceStatusEnum status;
  @OneToMany
  private List<Document> attachments = new ArrayList<Document>();
}
