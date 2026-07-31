package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.ConvertibleDto;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.ParticipatoryDto;
import com.africinvest.erp.dto.financialInstrument.specificCharacteristics.PreferenceDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class InstrumentInfoDto {

  private Long id;

  private String name;

  private CurrencyDto currency;

  private CompanyNameDto company;

  private CurrencyDto companyCurrency;

  private InstrumentTypeEnum instrumentType;

  private String shortCode;

  private Date issueDate;

  private String comment;

  private List<DocumentDto> documents;

  private ConvertibleDto convertible;

  private ParticipatoryDto participatory;

  private PreferenceDto preference;

  private Long permissionLevel = 0L;

}
