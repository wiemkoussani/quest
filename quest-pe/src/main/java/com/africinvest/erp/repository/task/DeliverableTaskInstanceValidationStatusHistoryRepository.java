package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.DeliverableTaskInstanceValidationStatusHistory;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface DeliverableTaskInstanceValidationStatusHistoryRepository
        extends CrudRepository<DeliverableTaskInstanceValidationStatusHistory,Long> {

    List<DeliverableTaskInstanceValidationStatusHistory> findByDeliverableTaskInstanceId(Long taskId);

}
