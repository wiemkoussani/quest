package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "CompanyKeyDateParameter", uniqueConstraints = @UniqueConstraint(columnNames = {
    "value", "active"}))
@Audited
@Getter
@Setter
public class CompanyKeyDateParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String value;

  @Column
  private boolean active = true;

  @Column
  private Integer sortRank;

  @Column
  private boolean yearDate;

  @Column
  @ElementCollection(targetClass = AfricinvestEntityCategoryEnum.class)
  private Set<AfricinvestEntityCategoryEnum> enabledCompanyCategories = new HashSet<>();

  public CompanyKeyDateParameter() {
  }
}
