package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
public class CompanyLiteDto {

    private String businessDescription;

    private Long id;

    private Long identificationDate;

    private Integer identificationYear;

    private String name;

    private String shortName;

    private String alias;

    private String keyStakeholders;

    private Double shareholdingPercentage;

    private String description;

    private boolean confidential;

    private Date closingDate;

    private Boolean closingDateDisabled;

    private String rib;

    private String uniqueIdentifier;

    private Date issuanceDate;

    private String address;

    private boolean hasGrant;

    private Long predominantSecondarySectorId;

    private List<GICSDto> companyGroupIndustry;
}
