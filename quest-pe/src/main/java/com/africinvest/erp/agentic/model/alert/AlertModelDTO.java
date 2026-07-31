package com.africinvest.erp.agentic.model.alert;

import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class AlertModelDTO {

    private String description;
    private String startDate;
    private String endDate;
    private ParameterNameValueModelDTO type;
    private Integer reminderBeforeInDays;
    private boolean reminderDateChanged;

}
