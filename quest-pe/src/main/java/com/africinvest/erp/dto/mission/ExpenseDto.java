package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class ExpenseDto {
    private Long id;
    private String label;
    private Parameter category;
    private Date date;
    private Double cost;
    private Currency currency;
    private List<DocumentDto> bill;
    private MissionRequestStatusEnum status;
    private AIUserDto validator;

    public ExpenseDto() {
    }
}
