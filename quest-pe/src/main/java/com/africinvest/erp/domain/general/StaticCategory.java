package com.africinvest.erp.domain.general;

import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.utils.annotations.EnumField;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity(show = false)
public class StaticCategory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String value;

  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private LinkTypeScopeEnum staticCategoryType;

  @ElementCollection(fetch = FetchType.LAZY)
  @Column(columnDefinition = "TEXT")
  private Set<String> subCategories = new HashSet<>();

  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  @ElementCollection()
  private Set<LinkTypeEnum> staticSubCategory = new HashSet<>();

  public void setValue(String value) {
    this.value = value;
    this.staticCategoryType = Arrays.stream(LinkTypeScopeEnum.values())
        .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(value))
        .findFirst().orElse(null);
  }

  public void setSubCategories(Set<String> subCategories) {
    this.subCategories = subCategories;
    this.staticSubCategory = Arrays.stream(LinkTypeEnum.values())
        .filter(linkTypeScopeEnum -> subCategories.contains(linkTypeScopeEnum.getLabelKey())).collect(Collectors.toSet());
  }
}
