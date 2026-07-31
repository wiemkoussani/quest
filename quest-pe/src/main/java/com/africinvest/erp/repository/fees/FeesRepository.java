package com.africinvest.erp.repository.fees;

import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface FeesRepository extends
        GenericDeleteRepository<Fees, Long>,
        FeesRepositoryCustom,
        JpaSpecificationExecutor<Fees>,
        RevisionRepository<Fees, Long, Integer> {

    public Page<Fees> findByDealIdOrderByCreationDate(Long dealId, Pageable pageable);

    public Long countByDealId(Long dealId);

    public Page<Fees> findAllByOrderByCreationDateDesc(Pageable pageable);

    public List<Fees> findAllByOrderByCreationDateDesc();

    public List<Fees> findAll();

    @Modifying
    @Query("delete from Fees where deal.id = ?1")
    void deleteByDealId(Long dealId);

    @Modifying
    @Query("update Fees set provider=null where provider= ?1")
    public void updateFeesProviderOnUserDelete(AIUser user);

    List<Fees> findByDealIdAndFundId(Long dealId, Long fundId);
}
