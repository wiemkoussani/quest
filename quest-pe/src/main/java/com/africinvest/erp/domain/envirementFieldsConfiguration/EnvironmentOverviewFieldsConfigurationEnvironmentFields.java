package com.africinvest.erp.domain.envirementFieldsConfiguration;


import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "environmentOverviewFieldsConfiguration_environmentFields")
public class EnvironmentOverviewFieldsConfigurationEnvironmentFields {

    @EmbeddedId
    private EnvironmentOverviewFieldsConfigurationEnvironmentFieldsId id;

    @ManyToOne
    @MapsId("environmentOverviewFieldsId")
    @JoinColumn(name = "environment_overview_fields")
    private EnvironmentOverviewFields environmentOverviewFields;

    @ManyToOne
    @MapsId("environmentFieldsId")
    @JoinColumn(name = "environment_fields_id")
    private EnvironmentFields environmentFields;

    @Column
    private boolean mandatory;

    @Column
    private boolean displayed = true;
public EnvironmentOverviewFieldsConfigurationEnvironmentFields(EnvironmentOverviewFields environmentOverviewFields,EnvironmentFields environmentFields){
    this.id= new EnvironmentOverviewFieldsConfigurationEnvironmentFieldsId(environmentOverviewFields.getId(),environmentFields.getId());
    this.environmentOverviewFields=environmentOverviewFields;
    this.environmentFields=environmentFields;
}

}
