package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "OverviewFields", uniqueConstraints = @UniqueConstraint(columnNames = {"label"}))
@Audited
@Getter
@Setter
public class OverviewFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  private Date lastModification;

  @OneToMany(targetEntity = OverviewFieldsStatusConfiguration.class, mappedBy = "associatedField", cascade = CascadeType.REMOVE)
  private List<OverviewFieldsStatusConfiguration> overviewStatusConfigurations = new ArrayList<OverviewFieldsStatusConfiguration>();

  /** relatedFieldSetEnum is used for  overview fields related to custom fields or dynamic fields(parameters)**/
  /**
   * otherwise  (static fields ) it's  useless because  it will be retrieved from frontend client.overviewFields.json configuration
   **/
  private OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum;
  @Deprecated
  private OverviewFieldTypeEnum overviewFieldType = OverviewFieldTypeEnum.ALL;
  private OverviewFieldRelatedEntityEnum relatedEntityEnum;
  /**
   * it's a required attribute
   **/
  private MandatoryFieldsEnum mandatoryFieldsEnum;
  @Deprecated
  @Column
  private String labelKey;
  @Deprecated
  @Column
  private String visibilityKey;

  public OverviewFields() {
  }

  public OverviewFields(String label) {
    this.label = label;
  }

}
