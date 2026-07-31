package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessMandatoryFieldsDefinitionRepository extends
    JpaRepository<ProcessMandatoryFieldsDefinition, Long> {

  List<ProcessMandatoryFieldsDefinition> findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
      MandatoryFieldsEnum mandatoryFieldsEnum);

}
