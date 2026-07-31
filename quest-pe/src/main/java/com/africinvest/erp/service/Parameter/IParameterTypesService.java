package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.enumerations.ParameterTypeEnum;

import java.util.List;

public interface IParameterTypesService {

  List<ParameterDto> getCollectionByType(ParameterTypeEnum paramType);

  List<Parameter> getParameterByType(ParameterTypeEnum paramType);

  List<ParameterDto> getParameterByType(List<String> paramType);

  List<ParameterModelDTO> getParameterValueByType(ParameterTypeEnum paramType);

}
