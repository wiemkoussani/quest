package com.africinvest.erp.domain.envirementFieldsConfiguration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
@Getter
@Setter
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class EnvironmentOverviewFieldsConfigurationEnvironmentFieldsId  implements Serializable {
    @Column(name = "environment_overview_fields_id")
    private Long environmentOverviewFieldsId;

    @Column(name = "environment_fields_id")
    private Long environmentFieldsId;
}
