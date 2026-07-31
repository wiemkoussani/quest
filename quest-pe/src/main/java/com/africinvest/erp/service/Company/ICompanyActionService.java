package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.dto.fund.ActionDto;
import java.util.List;

public interface ICompanyActionService {

  List<ActionDto> getActionsByEntity(Long entityId, Integer revisionId, boolean... throughDeal);
  List<Action> getRawActionsByEntity(Long entityId, boolean throughDeal) ;

  List<ActionDto> getDeletedActions(Long entityId, Integer revisionNumber, boolean... throughDeal);

  ActionDto saveActionByEntity(Long entityId, ActionDto actionDto, boolean... throughDeal);

  void deleteActions(Long id);

  ActionDto getActionById(Long Id, Integer revisionNumber);

}
