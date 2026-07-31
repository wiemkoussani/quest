package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.PeriodEnum;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliverableTaskRequestRepository extends
    CrudRepository<DeliverableTaskRequest, Long>,
    RevisionRepository<DeliverableTaskRequest, Long, Integer>,
    JpaSpecificationExecutor<DeliverableTaskRequest> {

  Page<DeliverableTaskRequest> findAll(Pageable pageable);

  List<DeliverableTaskRequest> findByPeriodicityAndDisabledIsFalse(PeriodEnum period);

  List<DeliverableTaskRequest> findByDisabledIsFalse();

  List<DeliverableTaskRequest> findByIncludedUsersContains(AIUser user);

  List<DeliverableTaskRequest> findByExcludedUsersContains(AIUser user);

  List<DeliverableTaskRequest> findByIncludedUsersAfterSendingContains(AIUser user);

  List<DeliverableTaskRequest> findByIncludedUsersBeforeSendingContains(AIUser user);

  @Modifying
  @NativeQuery("delete from DeliverableTaskRequest_IncludedCompanies where company_id =?1")
  void deleteIncludedCompaniesByCompanyId(Long companyId);

  @Modifying
  @NativeQuery("delete from DeliverableTaskRequest_Template where user_Profile_Id =?1")
  void deleteDeliverableTaskRequestTemplate(Long companyId);

  @NativeQuery("select task_id from DeliverableTaskRequest_Template where user_Profile_Id =?1")
  List<Long> findByTemplateId(Long id);

  @Query("select t.id from DeliverableTaskRequest t where t.templateList is empty and  t.templateSelectionStrategy = com.africinvest.erp.enumerations.DeliverableTemplateSelectionStrategyEnum.Manually and t.id in ?1")
  List<Long> findOrphanedTemplateTasks(@Param("ids") List<Long> ids);

  void deleteByIdIn(Collection<Long> ids);

}
