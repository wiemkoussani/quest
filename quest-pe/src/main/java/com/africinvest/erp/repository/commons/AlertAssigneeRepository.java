package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface AlertAssigneeRepository extends GenericDeleteRepository<AlertAssignee, Long> {

  @Modifying
  @NativeQuery("update alert_assignee set name = ?2, assignee_id = ?3 where id = ?1 and type ='USER'")
  void updateAssigned(Long id, String name, Long assignedId);

  @Modifying
  @NativeQuery("DELETE FROM alert_assignee WHERE assignee_id = :assigneeId")
  void deleteByAssignee(@Param("assigneeId") Long assigneeId);

}
