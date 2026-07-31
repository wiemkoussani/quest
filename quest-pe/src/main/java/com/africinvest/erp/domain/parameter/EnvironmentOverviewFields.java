package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Entity
@Table(name = "EnvironmentOverviewFields")
@Audited
@Getter
@Setter
@AllArgsConstructor
public class EnvironmentOverviewFields {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Column
    private Date lastModification;

    private OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum;

    private MandatoryFieldsEnum mandatoryFieldsEnum;

    private boolean isCustomField = false;

    private String relatedCustomFieldsetName;

    @NotAudited
    @OneToMany(mappedBy = "environmentOverviewFields", cascade = CascadeType.REMOVE)
    private List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configurationEnvironmentFields = new ArrayList<>();

   public  EnvironmentOverviewFields() {}

    public EnvironmentOverviewFields(String label) {
        this.label = label;
    }

    public EnvironmentOverviewFields(String label,MandatoryFieldsEnum mandatoryFieldsEnum) {
        this.label = label;
        this.mandatoryFieldsEnum =mandatoryFieldsEnum;
    }
    public EnvironmentOverviewFields(String label,MandatoryFieldsEnum mandatoryFieldsEnum,OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum) {
        this.label = label;
        this.mandatoryFieldsEnum =mandatoryFieldsEnum;
        this.relatedFieldSetEnum =relatedFieldSetEnum;
    }
    public EnvironmentOverviewFields(String label,String relatedCustomFieldsetName) {
        this.label = label;
        this.relatedCustomFieldsetName =relatedCustomFieldsetName;
    }
}
