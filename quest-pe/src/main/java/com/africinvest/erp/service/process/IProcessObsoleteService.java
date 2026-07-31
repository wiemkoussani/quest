package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.workflow.ProcessObsoleteDto;
import org.springframework.transaction.annotation.Transactional;

public interface IProcessObsoleteService {

  @Transactional
  void startObsoletes(Long processInstanceId, ProcessObsoleteDto processObsoleteReq);

}
