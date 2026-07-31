package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;

public interface IProcessDealCompanyStaticFieldsDataIntegrityService {


  List<MandatoryFieldsEnum> getNotFilledMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal);
}
