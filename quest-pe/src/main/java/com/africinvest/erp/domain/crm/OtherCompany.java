package com.africinvest.erp.domain.crm;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@Deprecated
public class OtherCompany extends AfricinvestEntity {

  @ManyToMany(targetEntity = Location.class)
  @JoinTable(name = "OTHER_COMPANY_COUNTRIES", joinColumns = @JoinColumn(name = "OTHER_COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<Location> countries = new ArrayList<Location>();

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter type;

  @OneToMany(targetEntity = ContactInfo.class)
  private List<ContactInfo> info;

  @ManyToOne
  private AfricinvestEntity parentGroup;

  @Column
  private String email;

  @Column
  private String address;

  public OtherCompany() {
    this.countries = new ArrayList<>();
    this.info = new ArrayList<>();
  }
}
