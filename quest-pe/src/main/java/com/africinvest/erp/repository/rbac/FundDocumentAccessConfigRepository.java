package com.africinvest.erp.repository.rbac;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface FundDocumentAccessConfigRepository extends
        GenericDeleteRepository<FundDocumentAccessConfig, Long>,
        RevisionRepository<FundDocumentAccessConfig, Long, Integer> {

    @Query(value = "select document from FundDocumentAccessConfig as document where document.fund.id = ?1 ")
    List<FundDocumentAccessConfig> findByFundId(Long fundId);

    @Query(value = "select document from FundDocumentAccessConfig as document where document.deal.id = ?1 ")
    List<FundDocumentAccessConfig> findByDealId(Long dealId);

    @Modifying
    @Query(value = "update FundDocumentAccessConfig set fund = NULL where fund = ?1")
    public void dissociateByFund(AfricinvestEntity entity);

    @Modifying
    @Query(value = "update FundDocumentAccessConfig set deal = NULL where deal = ?1")
    public void dissociateByDeal(Deal deal);

    @Modifying
    @NativeQuery("delete from FUNDDOCUMENTACCESSCONFIG_AUTHROLES where authRoles_id = ?1")
    public void deleteAuthRoleFromOperationConfiguration(Long roleId);

    @Modifying
    @NativeQuery("delete from FUNDDOCUMENTACCESSCONFIG_RELATEDROLES where relatedRoles_id = ?1")
    public void deleteRelatedRoleFromOperationConfiguration(Long roleId);

    public List<FundDocumentAccessConfig> findByWhiteListContainsOrBlackListContains(AIUser user,
                                                                                     AIUser user2);


}
