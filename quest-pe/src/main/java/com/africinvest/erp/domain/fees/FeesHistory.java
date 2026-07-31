package com.africinvest.erp.domain.fees;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FeesHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date date;

  @Column
  private String description;

  @OneToMany
  private List<Document> documents = new ArrayList<Document>();

  @ManyToOne
  private AIUser invoiceUploadedby;

  @Column
  private Double invoicedInLcy;

  @Column
  private Double paidInLcy;

  @Column
  private Double paidInFcy;

  @ManyToOne()
  private Fees fees;
}
