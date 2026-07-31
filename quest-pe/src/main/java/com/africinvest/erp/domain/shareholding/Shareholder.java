package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.deal.SPV;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Shareholder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private CapTable capTable;

  @ManyToOne(fetch = FetchType.LAZY)
  private SPV spv;

  @OneToOne
  private AfricinvestEntitySummary shareholderDetails;

  @OneToMany(mappedBy = "shareholder")
  private List<ShareholdingRecord> shareholdingRecords = new ArrayList<>();


}
