package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface FundShareholdingRepository
        extends GenericDeleteRepository<FundShareholding, Long>, FundShareholdingRepositoryCustom,
    RevisionRepository<FundShareholding, Long, Integer> {

  public Page<FundShareholding> findByOrderByCreationDateDesc(Pageable pageable);
  List<FundShareholding> findByFundIdAndInvestorIdOrderByClosingDateDesc(Long fundId, Long investorId);


  @Query("select distinct shareholders from FundShareholding as shareholders where shareholders.investor.id in ?1")
  public Page<FundShareholding> findShareholdersByInvestorIdInPage(List<Long> investorId, Pageable pageable);

  @Query("select distinct shareholders from FundShareholding as shareholders where shareholders.investor.id in ?1")
  public List<FundShareholding> findShareholdersByInvestorIdIn(List<Long> investorId);

  @Query("select distinct count(shareholders) from FundShareholding as shareholders where shareholders.investor.id=?1")
  public Long countShareholdersByInvestor(Long investorId);

  @Query("select distinct count(shareholders) from FundShareholding as shareholders where shareholders.investor.id=?1 or shareholders.investor.id =?2")
  public Long countShareholdersByInvestorVehicle(Long vehicleId, Long parentinvestorId);

  @Query("select sum(commitment) from FundShareholding")
  public Double sumAllCommitments();

  @Query("select distinct count(shareholders) from FundShareholding as shareholders where shareholders.investor.id=?1")
  public Long countShareholdersByVehicle(Long vehicleId);

  @Query("select distinct count(shareholders) from FundShareholding as shareholders where shareholders.fund.id=?1")
  public Long countShareholdersByFund(Long fundId);

  @Query(
      "select distinct shareholding from FundShareholding as shareholding inner join shareholding.fund as "
          +
          "fund inner join fund.shareholders as investorShareholding where investorShareholding.investor.id=?1")
  public List<FundShareholding> findShareholdingOfInvestorFunds(Long investorId);

  public List<FundShareholding> findByFundId(Long id);

  // @Query("select shareholding from FundShareholding as shareholding where
  // shareholding.id =?1 and upper(shareholding.investor.shortName) like
  // upper('%?2%') ")
  @Query("select distinct shareholders from FundShareholding as shareholders where shareholders.fund.id=?1 and shareholders.investor.investorEntity.name like %?2% ")

  public List<FundShareholding> findByFundIdAndInvestorInvestorEntityNameIgnoreCaseContaining(Long id,
      String searchTerm);

  public List<FundShareholding> findByFundIdOrderByCommitmentDesc(Long id, Pageable pageable);

  public List<FundShareholding> findByFundIdOrderByCommitmentDesc(Long id);

  public List<FundShareholding> findAllByOrderByClosingDateDesc();

    public List<FundShareholding> findByFundIdOrderByClosingDateDesc(Long id);



    @Query("SELECT fs.investor.summary.id FROM FundShareholding fs WHERE fs.fundShareholdingType = :type ORDER BY fs.commitment DESC")
  List<Long> findInvestorShareholdingsIdsByType(@Param("type") FundShareholdingTypeEnum type);

  @Query("select distinct count(shareholding) from FundShareholding as shareholding where shareholding.fund.id=:id and shareholding.investor.id in :ids  and shareholding.closingDate <= :calculationDate")
  public Long countShareholdingsByFundIdAndInvestorNameAndClosingDateLessThanEqual(Long id, List<Long> ids, Date calculationDate);

  @Query("select distinct shareholding from FundShareholding as shareholding where shareholding.fund.id=?1 and shareholding.investor.id=?2")
  public List<FundShareholding> findByFundIdAndInvestorIdBeforeClosingDate(Long fundId,
      Long investorId);

  @Query("select sum(commitment) from FundShareholding as shareholding where shareholding.fund.id=?1")
  public double findTotalCommitmentByFundId(Long fundId);

  public void deleteByFund(Fund fund);

  @Modifying
  @Query("update FundShareholding  set fundShareholdingType = ?1 where fundShareholdingType is null")
  void updateShareholdingInvestorsType(FundShareholdingTypeEnum type);

  @Query("SELECT fs.investor.summary.id FROM FundShareholding fs WHERE fs.fund.id = :fundId ")
  List<Long> findFundInvestorShareholdingsIds(@Param("fundId") Long fundId);

  @Query("SELECT fs.investor.summary.id FROM FundShareholding fs WHERE fs.fundShareholdingType = :type and fs.fund.id = :fundId ")
  List<Long> findFundInvestorShareholdingsIdsByType(@Param("type") FundShareholdingTypeEnum type, @Param("fundId") Long fundId);

}
