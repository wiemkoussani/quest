package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Shareholding implements Comparable<Shareholding> {

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column
  private Date date;

  @Column
  private String description;

  @Column
  private Double hold;

  @Column
  private Double expected;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Long sharesCount;

  @OneToOne
  private AfricinvestEntitySummary shareholder;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter type;

  @Column
  private String comment;

  @OneToMany(cascade = CascadeType.REMOVE)
  private List<Document> documents = new ArrayList<Document>();

  @OneToOne
  private SubmittedForm submittedForm;

  @Column(nullable = false, columnDefinition = "boolean default false")
  private boolean voteRight;

  @Column
  private Long voteRightNumber;

  @Override
  public int compareTo(Shareholding shareholding) {
    Long thisDateMillis = this.date.getTime();
    Long sndShareholdingDateMillis = shareholding.getDate().getTime();
    Long difference = thisDateMillis - sndShareholdingDateMillis;
    return difference.intValue();
  }
}
