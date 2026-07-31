package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.UpdateDocumentRequest;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface UpdateDocumentRequestRepository extends
    CrudRepository<UpdateDocumentRequest, Long>,
    RevisionRepository<UpdateDocumentRequest, Long, Integer> {

  @Query("select task from UpdateDocumentRequest as task where " +
      "?1 in elements(task.concernedUsers) and " +
      " task.active = true and task.validated is null")
  List<UpdateDocumentRequest> findActiveByUser(AIUser aiUser);

  Long countAllBySeenIsFalseAndConcernedUsersContains(AIUser aiUser);

  @Modifying
  @Query(value = "update UpdateDocumentRequest as task set task.seen = true where ?1 in elements(task.concernedUsers)")
  public void markTaskSeenByUser(AIUser user);

  public List<UpdateDocumentRequest> findUpdateDocumentRequestsByConcernedUsersAndValidatedIsNotNull(
      AIUser user);

  public List<UpdateDocumentRequest> findUpdateDocumentRequestsByRequestedBy(AIUser user);

  public List<UpdateDocumentRequest> findByArchivedByUsersContainsAndStatusNotLike(AIUser user,
      TaskStatusEnum status);

  @Query("select task from UpdateDocumentRequest as task where " +
      "?1 in elements(task.concernedUsers) and " +
      " task.active = true and task.validated is null and task.creationDate >= ?2 and task.creationDate <= ?3")
  List<UpdateDocumentRequest> findActiveByUserAndCreationDateBetween(AIUser aiUser, Date startDate,
      Date endDate);
}
