package com.africinvest.erp.service.impl.Reporting;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.shareholding.ShareholdingDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRepository;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportingMapInitServiceImpl implements ReportingMapInitService {

  final ShareholdingRepository shareholdingRepository;

  final FundCashflowRepository fundCashflowRepository;

  final CompanyRepository companyRepository;

  private Map<ShareholdingDto, Shareholding> shareholdingMap = new HashMap<>();

  private Map<Long, Set<FundCashflow>> fundCashflowsMap = new HashMap<>();

  private Map<Long, Long> sharesByCompanyMap = new HashMap<>();


  @Override
  @Transactional
  public void initializeDataMaps() {

    shareholdingMap = new HashMap<>();
    fundCashflowsMap = new HashMap<>();
    sharesByCompanyMap = new HashMap<>();

    List<Map<String, Object>> cashflows = fundCashflowRepository.findAllGroupByCompanyIdAndFundId();
    for (Map<String, Object> map : cashflows) {
      Set<FundCashflow> fundCashflows = new HashSet<>();
      if (fundCashflowsMap.get(map.get("dealId")) == null) {
        fundCashflows.add((FundCashflow) map.get("cashflow"));
      } else {
        fundCashflows = fundCashflowsMap.get(map.get("dealId"));
        fundCashflows.add((FundCashflow) map.get("cashflow"));
      }
      fundCashflowsMap.put((Long) map.get("dealId"), fundCashflows);
    }
    Date calculationDate = new Date();
    List<ShareholdingDto> sharehlodingDtoList = shareholdingRepository
        .findShareholdingByDateLessThanEqualOrderByDateDesc(calculationDate);
    HashMap<Long, Boolean> otherShareholdingsharesByCompanyMap = new HashMap<>();
    for (ShareholdingDto shareholdingdto : sharehlodingDtoList) {
      if (shareholdingMap.get(shareholdingdto) == null) {
        shareholdingMap.put(shareholdingdto, shareholdingdto.getShareholding());
      }
      if (sharesByCompanyMap.get(shareholdingdto.getCompanyId()) == null) {
        if (shareholdingdto.getShareholding().getShareholder() == null) {
          if (otherShareholdingsharesByCompanyMap.get(shareholdingdto.getCompanyId()) == null) {
            sharesByCompanyMap.put(shareholdingdto.getCompanyId(),
                sharesByCompanyMap.get(shareholdingdto.getCompanyId()) == null ? 0
                    : sharesByCompanyMap.get(shareholdingdto.getCompanyId())
                    + shareholdingdto.getShareholding().getSharesCount());
            otherShareholdingsharesByCompanyMap.put(shareholdingdto.getCompanyId(), true);
          }
        } else {
          sharesByCompanyMap.put(shareholdingdto.getCompanyId(),
              sharesByCompanyMap.get(shareholdingdto.getCompanyId()) == null ? 0
                  : sharesByCompanyMap.get(shareholdingdto.getCompanyId())
                  + shareholdingdto.getShareholding().getSharesCount());
        }
      }
    }

  }

  @Override
  public Map<ShareholdingDto, Shareholding> getShareholdingMap() {
    return shareholdingMap;
  }

  @Override
  public Map<Long, Set<FundCashflow>> getFundCashflowsMap() {
    return fundCashflowsMap;
  }

  @Override
  public Map<Long, Long> getSharesByCompanyMap() {
    return sharesByCompanyMap;
  }

}
