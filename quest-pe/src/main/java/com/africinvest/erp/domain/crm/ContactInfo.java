package com.africinvest.erp.domain.crm;


import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ContactInfo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String value;

  @Column
  private boolean exclusive;

  @Column
  private boolean main;

  @ManyToOne
  private Parameter type;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ContactInfoEnum infoType;

  public ContactInfo() {
  }

  public ContactInfo(String value, boolean main, ContactInfoEnum infoType) {
    this.value = value;
    this.main = main;
    this.infoType = infoType;
  }

  @Deprecated
  public ContactInfoDto toContactInfoDto() {
    ContactInfoDto dto = new ContactInfoDto();
    dto.setId(this.id);
    dto.setValue(this.value);
    dto.setExclusive(this.exclusive);
    dto.setMain(this.main);
    dto.setInfoType(this.getInfoType());
    if (this.type != null) {
      dto.setType(ParameterMapper.toParameterDto(this.type));
    }
    return dto;
  }

}
