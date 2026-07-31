package com.africinvest.erp.domain.accessRights;

import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Table(name = "AccessRightsSubModule", uniqueConstraints = {@UniqueConstraint(columnNames = {"moduleName", "subModuleName"})})
@NoArgsConstructor
@Audited
public class AccessRightsSection {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "moduleName", columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AccessRightsModuleEnum module;

  @Column(name = "subModuleName")
  private String sectionName;

  @Column
  private boolean dynamicSection;

  @Column
  private int rankOrder = 0;

  public AccessRightsSection(AccessRightsModuleEnum module, String sectionName, boolean dynamicSection, int rankOrder) {
    this.module = module;
    this.sectionName = sectionName;
    this.dynamicSection = dynamicSection;
    this.rankOrder = rankOrder;
  }
}
