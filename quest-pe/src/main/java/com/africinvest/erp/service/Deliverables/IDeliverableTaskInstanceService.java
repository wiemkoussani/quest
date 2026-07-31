package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.DeliverableTaskInstanceRejectedDto;
import com.africinvest.erp.exception.DeliverableConflictFoundException;
import com.africinvest.erp.exception.TaskValidatedException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IDeliverableTaskInstanceService {

  void sendTaskInstances(DeliverableTaskDispatch taskDispatch);

  void rejectTask(DeliverableTaskInstanceRejectedDto deliverableTaskInstanceRejectedDto);

  @Transactional
  void terminateTask(Long taskId, int overwriteConflicts)
      throws DeliverableConflictFoundException;

  List<AIUser> extractTaskValidators(DeliverableTaskInstance taskInstance);

  @Transactional
  void submitTask(Long taskInstanceId) throws TaskValidatedException;
}
