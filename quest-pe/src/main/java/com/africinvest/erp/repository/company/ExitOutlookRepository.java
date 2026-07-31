package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface ExitOutlookRepository
        extends GenericDeleteRepository<ExitOutlook, Long>, JpaSpecificationExecutor<ExitOutlook>,
        RevisionRepository<ExitOutlook, Long, Integer> {


    public ExitOutlook findByDealId(Long dealId);

    @Modifying
    @Query("delete from ExitOutlook where deal= ?1")
    public void deleteByDeal(Deal deal);

    public List<ExitOutlook> findAll();

    @Modifying
    @Query(value = "DELETE FROM exit_outlook__expected_exits_outlook_list WHERE exit_outlook_id IN (SELECT id FROM exit_outlook WHERE company_id = ?1)", nativeQuery = true)
    void deleteExpectedExitsOutlookLinksByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM exit_outlook WHERE company_id = ?1", nativeQuery = true)
    void deleteCompanyExitOutlookByCompanyId(Long companyId);
}
