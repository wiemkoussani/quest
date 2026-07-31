package com.africinvest.erp.service.Crm;

import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.dto.crm.*;

import java.util.List;

public interface IContactParameterService {

  ContactParametersDto getContactParameter();

  ContactFilterParametersDto getcontactFilterParameters();

  RelationParametersDto getRelationParameter();

  List<AfricinvestEntityDto> getCompanyiesAndInvestorsAndOtherCompanies();

  List<ParameterModelDTO> getContactJobTitlesForModel();

  List<ParameterNameValueModelDTO> getContactTypesForModel();
}
