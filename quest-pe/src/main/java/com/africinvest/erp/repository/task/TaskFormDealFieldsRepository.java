package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.workflow.TaskFormDealFields;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskFormDealFieldsRepository extends CrudRepository<TaskFormDealFields, Long>,
        RevisionRepository<TaskFormDealFields, Long, Integer> {

    @Modifying
    @NativeQuery("DELETE FROM task_form_deal_fields__deal_sources WHERE dealSources_id IN (:dealSourceIdsToDelete)")
    void clearDealSources(@Param("dealSourceIdsToDelete") List<Long> dealSourceIdsToDelete);

    @Modifying
    @Query(value = """
            update task_form_deal_fields
            set firstInvestment_id = null
            where firstInvestment_id = :investmentEntityId
            """, nativeQuery = true)
    void setFirstInvestmentNullByInvestmentEntityId(@Param("investmentEntityId") Long investmentEntityId);
}
