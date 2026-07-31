package com.africinvest.erp.repository.commons;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AfricinvestEntitySummaryRepository extends
        GenericDeleteRepository<AfricinvestEntitySummary, Long>,
        RevisionRepository<AfricinvestEntitySummary, Long, Integer> {

    @Query("select distinct africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where name LIKE %?1%")
    public List<AfricinvestEntitySummary> findByWordSearch(String word);

    @Query("select distinct africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where name LIKE %?1% and type in ?2 and active=true")
    public List<AfricinvestEntitySummary> findByNameLikeAndTypeInAndActiveTrue(String word,
                                                                               List<AfricinvestEntityEnumType> types);

    @Query("select distinct africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where name LIKE %?1% and id in ?2 and type in ?3 and active=true")
    public List<AfricinvestEntitySummary> findByFundShareholdersAndNameLikeAndTypeInAndActiveTrue(String word, List<Long> fundShareholdersIds,
                                                                                                  List<AfricinvestEntityEnumType> types);

    @Query("select distinct africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where  id in ?1 and type in ?2 and active=true")
    public List<AfricinvestEntitySummary> findByFundShareholdersByTypeInAndActiveTrue(List<Long> fundShareholdersIds,
                                                                                      List<AfricinvestEntityEnumType> types);

    @Query("select distinct africinvestSummary " +
            "from  AfricinvestEntitySummary as africinvestSummary " +
            "where name LIKE %?1% and (type in ?2 or category in ?2) and active=true")
    public List<AfricinvestEntitySummary> findByNameLikeAndTypeInOrCategoryInAndActiveTrue(
            String word, List<AfricinvestEntityEnumType> types);


    @Query("select  africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where id =?1 and type=?2 and active=true")
    public AfricinvestEntitySummary findByIdAndTypeInAndActiveTrue(long id,
                                                                   AfricinvestEntityEnumType type);


    AfricinvestEntitySummary findByAfricinvestEntity_Id(Long id);

    @Query("select distinct africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where type in ?1 and active=true")
    public List<AfricinvestEntitySummary> findByTypeInAndActiveTrue(
            List<AfricinvestEntityEnumType> types);

    @Query("select distinct africinvestSummary from AfricinvestEntitySummary africinvestSummary where africinvestSummary.type = :type and africinvestSummary.category = :category and africinvestSummary.active = true")
    List<AfricinvestEntitySummary> findDistinctByTypeAndCategory(@Param("type") AfricinvestEntityEnumType type,
                                                                 @Param("category") AfricinvestEntityCategoryEnum category);


    @Query("select africinvestSummary from  AfricinvestEntitySummary as africinvestSummary where type = ?1")
    public List<AfricinvestEntitySummary> findByType(AfricinvestEntityEnumType type);

    @Query("select africinvestSummary.name from  AfricinvestEntitySummary as africinvestSummary where type = ?1 and active = true")
    public List<String> findNameByTypeAndActiveTrue(AfricinvestEntityEnumType type);


    @Modifying
    @Query("update AfricinvestEntitySummary c set c.category=?1 where c.africinvestEntity.id in ?2")
    void updateAESummaryCategoryByAE(AfricinvestEntityCategoryEnum category, List<Long> africinvestEntitiesIds);

    @Modifying
    @Query("update AfricinvestEntitySummary c set c.type=?1 , c.category= ?2 where c.type=?3")
    void updateAESummaryTypeAndCategoryByType(AfricinvestEntityEnumType newType,
                                              AfricinvestEntityCategoryEnum category, AfricinvestEntityEnumType oldType);

    List<AfricinvestEntitySummary> findByIdInAndTypeInAndActiveTrue(Collection<Long> ids,
                                                                    List<AfricinvestEntityEnumType> entityTypes);

    @Query("SELECT s.id FROM AfricinvestEntitySummary s")
    List<Long> getAllSummariesIds();

    List<AfricinvestEntitySummary> findByAfricinvestEntityNull();

    List<AfricinvestEntitySummary> findByCategory(AfricinvestEntityCategoryEnum category);

    @Query("select distinct africinvestSummary " +
            "from  AfricinvestEntitySummary as africinvestSummary " +
            "where  type = ?1 and category = ?2 and active=true")
    List<AfricinvestEntitySummary> findByTypeAndCategoryAndActiveIsTrue(AfricinvestEntityEnumType type,
                                                                        AfricinvestEntityCategoryEnum category);


    List<AfricinvestEntitySummary> findAllByIdIn(List<Long> ids);

    //  @Query("select af from AfricinvestEntitySummary as af where af.id IN (SELECT fs.investor_id FROM FundShareholding as fs WHERE fs.fundShareholdingType = :?1 ORDER BY fs.commitment DESC) and af.type in ?2 and af.active=true")
//  List<AfricinvestEntitySummary> findByFundShareholdingTypeAndTypeInAndActiveTrue(FundShareholdingTypeEnum shareholdingType,List<AfricinvestEntityEnumType> types);
    @Query("SELECT af FROM AfricinvestEntitySummary af WHERE af.id IN (SELECT fs.investor.id FROM FundShareholding fs WHERE fs.fundShareholdingType = :fundShareholdingType) AND af.type IN :types AND af.active = true")
    List<AfricinvestEntitySummary> findActiveEntitiesByFundShareholdingTypeAndTypes(
            @Param("fundShareholdingType") FundShareholdingTypeEnum fundShareholdingType, @Param("types") List<AfricinvestEntityEnumType> types);

    @Query("SELECT distinct fs.investor.summary FROM FundShareholding fs")
    List<AfricinvestEntitySummary> findInvestorShareholdingsIdsByType();

    @Query("select distinct afs from AfricinvestEntitySummary  as afs where afs.id in (select distinct deal.company.id  from Deal as deal where (deal.disabled = false) AND (deal.company is not null ))")
    List<AfricinvestEntitySummary> findAllByIdInCompaniesIds();

    List<AfricinvestEntitySummary> findAll(Specification specification);

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Query(value = "DELETE FROM africinvest_entity_summary WHERE id = ?1", nativeQuery = true)
    void deleteByIdNative(Long id);

    @Modifying
    @Query("update AfricinvestEntitySummary s set s.category = :category where s.id = :summaryId")
    void updateCategoryById(
            @Param("summaryId") Long summaryId,
            @Param("category") AfricinvestEntityCategoryEnum category
    );
}
