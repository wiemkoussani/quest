package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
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
public class CompanyStatusDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column
  private Date creationDate;

  @OneToMany(cascade = CascadeType.REMOVE, orphanRemoval = true)
  @OrderBy("priority")
  private List<CompanyStatusConfig> companyStatusConfigList;

  private CompanyDynamicStatusEnum defaultStatus;

  public CompanyStatusDefinition() {
    this.creationDate = new Date();
    this.companyStatusConfigList = new ArrayList<>();
  }
}
