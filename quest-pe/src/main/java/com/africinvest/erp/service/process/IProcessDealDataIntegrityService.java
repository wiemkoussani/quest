package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import java.util.List;

public interface IProcessDealDataIntegrityService {

  List<Long> getNotFilledDynamicSubICApprovalMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal);

  List<Long> getNotFilledDynamicICApprovalMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal);

  List<Long> getNotFilledCompanyKeyDates(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal);

  List<Long> getNotFilledDealMainTerms(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal);

  boolean areMandatoryCustomKeyFiguresFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields);

  boolean areMandatoryCustomValuationFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields);

  boolean areMandatoryCustomDealInfoFilled(FillFieldsFormTask formTask, Deal deal,
      TaskFormFieldsDto taskFormFields);

  boolean areMandatoryCustomDealOverviewFilled(FillFieldsFormTask formTask, Deal deal,

      TaskFormFieldsDto taskFormFields);
}
