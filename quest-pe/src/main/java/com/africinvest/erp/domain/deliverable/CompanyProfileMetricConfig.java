package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.userManagement.CompanyProfile;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CompanyProfileMetricConfig {

  public static final int NUMBER_OF_COLUMN = 10;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private CompanyProfile companyProfile;

  @ManyToMany(targetEntity = Template.class)
  @JoinTable(name = "TEMPLATE_COMPANY_PROFILE_CONFIG", joinColumns = @JoinColumn(name = "CONFIG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "TEMPLATE_ID", referencedColumnName = "id"))
  private List<Template> templates;

  @Column
  private Integer numberOfColumn;

  @Column
  private boolean sortColumn;

  @Column(nullable = false)
  private boolean adaptable;

  public CompanyProfileMetricConfig() {
    this.sortColumn = true;
    this.numberOfColumn = NUMBER_OF_COLUMN;
    this.adaptable = true;
  }
}
