package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.utils.annotations.RuleEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity(show = false)
public class AfricinvestEntitySummary {

  @Id
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityCategoryEnum category;

  @Column
  private String name;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityEnumType type;

  @Column
  private String subType;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "africinvestEntity_id", referencedColumnName = "id")
  private AfricinvestEntity africinvestEntity;

  @Lob
  private ExtraDetails extraDetails;

  @NotAudited
  @OneToMany(fetch = FetchType.LAZY)
  private List<MailObject> mailObjects = new ArrayList<>();

  @NotAudited
  @OneToOne(fetch = FetchType.LAZY, mappedBy = "entitySummary", cascade = CascadeType.REMOVE)
  private SearchHistory searchHistory;

  public AfricinvestEntitySummary() {
  }

  public AfricinvestEntitySummary(Long id, String name, AfricinvestEntityEnumType type) {
    this.id = id;
    this.name = name;
    this.type = type;
  }

  public AfricinvestEntitySummary(Long id, String name, AfricinvestEntityEnumType type,
      String subType) {
    this.id = id;
    this.name = name;
    this.type = type;
    this.subType = subType;
  }

  public AfricinvestEntitySummary(Long id, AfricinvestEntityCategoryEnum category, String name,
      AfricinvestEntityEnumType type, String subType, AfricinvestEntity africinvestEntity) {
    this.id = id;
    this.category = category;
    this.name = name;
    this.type = type;
    this.subType = subType;
    this.africinvestEntity = africinvestEntity;
  }

  public AfricinvestEntitySummary(Long id, String name) {
    this.id = id;
    this.name = name;
  }


  public AfricinvestEntitySummary(AfricinvestEntityCategoryEnum category, String name,
      AfricinvestEntityEnumType type, String subType) {
    this.category = category;
    this.name = name;
    this.type = type;
    this.subType = subType;
  }

  public AfricinvestEntityDto toAfricinvestEntityDto() {
    AfricinvestEntityDto dto = new AfricinvestEntityDto();
    dto.setId(this.id);
    dto.setName(this.getName());
    dto.setType(this.getType());
    dto.setExtraDetails(this.getExtraDetails());
    try {
      if (AfricinvestEntityEnumType.COMPANY.equals(this.getType())) {
        dto.setSubType(this.getSubType());
      } else if (active) {
        AfricinvestEntity ae = this.getAfricinvestEntity();
        dto.setSubType(ae != null ? ae.getEntitySubType() : null);
      }
    } catch (EntityNotFoundException e) {
      dto.setSubType(null);
    }
    dto.setCategory(this.category);
    return dto;
  }

  public AfricinvestEntityDto toSoftAfricinvestEntityDto() {
    AfricinvestEntityDto dto = new AfricinvestEntityDto();
    dto.setId(this.id);
    dto.setName(this.getName());
    dto.setType(this.getType());
    dto.setCategory(this.category);
    return dto;
  }

  public AfricinvestEntity toAfricinvestEntity() {
    AfricinvestEntity africinvestEntity = new AfricinvestEntity();
    africinvestEntity.setId(this.getId());
    return africinvestEntity;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof AfricinvestEntitySummary)) {
      return false;
    }
    AfricinvestEntitySummary that = (AfricinvestEntitySummary) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
