package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.parameter.SubIndustry;
import com.africinvest.erp.dto.parameter.GICSDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
@NoArgsConstructor
public class GICS {

  @Id
  @GeneratedValue(
      generator = "GICSSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "GICSSequence",
      allocationSize = 10
  )
  private Long id;
  @Column(name = "genericName")
  private String genericName;

  public GICS(Long id) {
    this.id = id;
  }

  @Deprecated
  public GICSDto toGICSDto() {
    GICSDto dto = new GICSDto();
    if (this.id != null) {
      dto.setId(id);
    }
    if (this instanceof SubIndustry si) {
      dto.setName(si.getName());
      dto.setParent(si.getIndustry().toGICSDto());

    }
    if (this instanceof Industry i) {
      dto.setName(i.getName());
      dto.setParent(i.getGroupIndustry().toGICSDto());
    }
    if (this instanceof GroupIndustry gi) {
      dto.setName(gi.getName());
      dto.setParent(gi.getSector().toGICSDto());
    }
    if (this instanceof Sector se) {
      dto.setName(se.getName());
    }
    return dto;
  }

}
