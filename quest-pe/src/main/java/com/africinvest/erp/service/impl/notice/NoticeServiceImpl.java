package com.africinvest.erp.service.impl.notice;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.BankAccountMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.converters.mappers.NoticeMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.notice.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.notice.*;
import com.africinvest.erp.service.notice.INoticeService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements INoticeService {

  public static final int MINIMUM_RECORDS_ALLOWED = 2;
  private static Comparator<Drawdown> drawdownComparator = (t1, t2) -> {
    Date d1 = t1.getDate();
    Date d2 = t2.getDate();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  private final NoticeMapper noticeMapper;
  private final NoticeRepository noticeRepository;
  private final FundRepository fundRepository;
  private final DrawdownRepository drawdownRepository;
  private final DrawdownSubTypeRepository drawdownSubTypeRepository;
  private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
  private final DrawdownDistributionStatsRepository drawdownDistributionStatsRepository;
  private final InvestorMapper investorMapper;
  private final NoticeUtilsService noticeUtilsService;
  private final BankAccountMapper bankAccountMapper;
  private final DrawdownDistributionCumulativeRepository drawdownDistributionCumulativeRepository;
  private final DrawdownDistributionShareholdingStatsRepository drawdownDistributionShareholdingStatsRepository;


  private List<String> loanSearchFields = new ArrayList<>(
      Arrays.asList("subject", "fund.name", "fund.shortName", "issueDate", "dueDate"));


  @Override
  public void saveNotice(NoticeDto noticeDto) {
    //here is audit
    Fund fund = fundRepository.findById(noticeDto.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    //audit end here
    Notice notice = noticeMapper.noticeDtoToNotice(noticeDto);
    Notice savedNotice = noticeRepository.save(notice);
    savedNotice.getContributors().clear();
    if (noticeDto.getContributors() != null) {
      for (InvestorDto investorDto : noticeDto.getContributors()) {
        savedNotice.getContributors().add(investorMapper.investorDtoToInvestor(investorDto));
      }
    }
    savedNotice = noticeRepository.save(savedNotice);
    savedNotice.getDrawdownList().clear();
    List<Drawdown> drawdowns = new ArrayList<>();
    for (DrawdownDto drawdownDto : noticeDto.getDrawdownList()) {
      Drawdown drawdown = noticeMapper.drawdownDtoToDrawdown(drawdownDto);
      drawdown.setNotice(savedNotice);
      drawdown.setDate(savedNotice.getDueDate());
      if (drawdown.getId() == null) {
        drawdown = drawdownRepository.save(drawdown);
      }
      drawdown.getStats().clear();
      List<DrawdownDistributionStats> stats = new ArrayList<>();
      for (DrawdownDistributionStatsDto statsDto : drawdownDto.getStats()) {
        DrawdownDistributionStats stat = noticeMapper.drawdownDistributionStatsDtoToDrawdownDistributionStats(
            statsDto);
        stat.setDrawdown(drawdown);
        stats.add(stat);
      }
      drawdown.setStats(new HashSet<>(
          (List<DrawdownDistributionStats>) drawdownDistributionStatsRepository.saveAll(stats)));

      drawdown.getDrawdownSubTypeList().clear();
      List<DrawdownSubType> drawdownSubTypes = new ArrayList<>();
      for (DrawdownSubTypeDto drawdownSubTypeDto : drawdownDto.getDrawdownSubTypeList()) {
        DrawdownSubType drawdownSubType = noticeMapper.drawdownSubTypeDtoToDrawdownSubType(
            drawdownSubTypeDto);
        drawdownSubType.setDrawdown(drawdown);
        drawdownSubType.setDate(drawdown.getDate());
        if (drawdownSubType.getId() == null) {
          drawdownSubType = drawdownSubTypeRepository.save(drawdownSubType);
        }

        drawdownSubType.getRecords().clear();
        List<DrawdownSubTypeRecord> records = new ArrayList<>();
        for (DrawdownSubTypeRecordDto recordDto : drawdownSubTypeDto.getRecords()) {
          DrawdownSubTypeRecord record = noticeMapper.drawdownSubTypeRecordDtoToDrawdownSubTypeRecord(
              recordDto);
          record.setDrawdownSubType(drawdownSubType);
          CapitalCallAndDist capitalCallAndDist = constructFundCashflowFromRecord(record);
          capitalCallAndDist.setDate(drawdownSubType.getDate());
          record.setFundCashflow(capitalCallAndDist);
          records.add(record);
        }
        drawdownSubType.setRecords(new HashSet<>(
            (List<DrawdownSubTypeRecord>) drawdownSubTypeRecordRepository.saveAll(records)));
        drawdownSubTypes.add(drawdownSubType);
      }
      drawdown.setDrawdownSubTypeList(new HashSet<>(
          (List<DrawdownSubType>) drawdownSubTypeRepository.saveAll(drawdownSubTypes)));
      drawdowns.add(drawdown);
    }
    savedNotice.setDrawdownList((List<Drawdown>) drawdownRepository.saveAll(drawdowns));
    noticeRepository.save(savedNotice);
  }

  private CapitalCallAndDist constructFundCashflowFromRecord(DrawdownSubTypeRecord record) {
    CapitalCallAndDist capitalCallAndDist = new CapitalCallAndDist();
    if (record.getFundCashflow() != null) {
      capitalCallAndDist.setId(record.getFundCashflow().getId());
    }
    capitalCallAndDist.setCreationDate(new Date());
    capitalCallAndDist.setFund(record.getDrawdownSubType().getDrawdown().getNotice().getFund());
    capitalCallAndDist.setInvestor(record.getInvestor());
    capitalCallAndDist.setTypeCashflow(record.getDrawdownSubType().getInvestorCashflowType());
    capitalCallAndDist.setDate(record.getDrawdownSubType().getDrawdown().getDate());
    capitalCallAndDist.setAmount(record.getAmount());
    return capitalCallAndDist;
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<NoticeShortcutDto> getNoticesPage(NoticeFilterDto filter,
      PageRequest pageRequest, SpecificationConfig specificationConfig, Integer revisionId) {
    List<NoticeShortcutDto> dtos = new ArrayList<>();
    specificationConfig.setSearchFields(loanSearchFields);
    Specification<Notice> specification = Specification.where(
        new EntitySpecification<>(noticeUtilsService.getNoticeSpecification(filter), specificationConfig));
    List<Notice> notices = getNoticesPageFromRepository(specification, pageRequest,
        filter.getFunds().get(0).getId(), revisionId);
    for (Notice notice : notices) {
      dtos.add(noticeMapper.noticeToNoticeShortcutDto(notice));
    }
    Long count = countNotices(specification, filter.getFunds().get(0).getId(), revisionId);

    return new ResultListWrapper<>(count, dtos);
  }

  private List<Notice> getNoticesPageFromRepository(Specification<Notice> specification,
      PageRequest page, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return noticeRepository.findAll(specification, page).getContent();
    } else {
      return fundRepository.findFundNoticesPageAtSpecificRevision(fundId,
          revisionId, page);
    }
  }

  private Long countNotices(Specification<Notice> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return noticeRepository.count(specification);
    } else {
      return fundRepository.countFundNoticesAtSpecificRevision(fundId,
          revisionId);
    }
  }


//  @Override
//  @Transactional
//  public void deleteNotice(Long noticeId) {
//    //fund audit related
//    Notice notice = noticeRepository.findById(noticeId).get();
//    Fund fund = fundRepository.findById(notice.getFund().getId()).get();
//    fund.setAuditField(!fund.isAuditField());
//    fundRepository.save(fund);
//    //end
//    drawdownRepository.deleteByNotice_Id(noticeId);
//    noticeRepository.deleteById(noticeId);
//  }

  @Override
  @Transactional
  public void deleteNotice(Long noticeId) {
    Notice notice = noticeRepository.findById(noticeId).orElseThrow();

    Long fundId = notice.getFund() != null ? notice.getFund().getId() : null;

    if (fundId != null) {
      Fund fund = fundRepository.findById(fundId).orElseThrow();
      fund.setAuditField(!fund.isAuditField());
      fundRepository.save(fund);
    }

    List<Long> drawdownIds =
            drawdownRepository.selectWhereEquals("id", Long.class, "notice.id", noticeId);

    if (!drawdownIds.isEmpty()) {
      drawdownDistributionStatsRepository.deleteWhereIn("drawdown.id", drawdownIds);
      drawdownDistributionCumulativeRepository.deleteWhereIn("drawdown.id", drawdownIds);
      drawdownDistributionShareholdingStatsRepository.deleteWhereIn("drawdown.id", drawdownIds);

      List<Long> drawdownSubTypeIds =
              drawdownSubTypeRepository.selectWhereIn(
                      "id",
                      Long.class,
                      "drawdown.id",
                      drawdownIds
              );

      if (!drawdownSubTypeIds.isEmpty()) {
        drawdownSubTypeRecordRepository.deleteWhereIn("drawdownSubType.id", drawdownSubTypeIds);
        drawdownSubTypeRepository.deleteWhereIn("id", drawdownSubTypeIds);
      }

      drawdownRepository.deleteWhereIn("id", drawdownIds);
    }
    noticeRepository.deleteWhereEquals("id", noticeId);
  }
  @Override
  public Boolean fundAndDueDateValidation(NoticeValidationDto validationDto) {
    Fund fund = fundRepository.findById(validationDto.getFundId()).orElse(null);
    Long numberOfNotices =
        (validationDto.getNoticeId() == null) ? noticeRepository.countAllNoticeByFundIdAndDueDate(
            fund, validationDto.getDueDate())
            : noticeRepository.countNoticeByFundIdAndDueDate(validationDto.getNoticeId(), fund,
                validationDto.getDueDate());
    return numberOfNotices > 0;
  }


  @Override
  public ResultListWrapper<NoticeDto> getAllNotices(NoticeFilterDto filter) {
    List<NoticeDto> dtos = new ArrayList<>();
    SpecificationConfig specificationConfig = new SpecificationConfig();
    specificationConfig.setSearchFields(loanSearchFields);
    Specification<Notice> specification = Specification.where(
        new EntitySpecification<>(noticeUtilsService.getNoticeSpecification(filter), specificationConfig));
    List<Notice> notices = noticeRepository.findAll(specification);
    for (Notice notice : notices) {
      Collections.sort(notice.getDrawdownList(), drawdownComparator);
      dtos.add(noticeMapper.noticeToNoticeDto(notice));
    }
    Long count = noticeRepository.count(specification);

    return new ResultListWrapper<>(count, dtos);
  }


  @Override
  public BankAccountDto getBankAccountByFund(Long fundId) {
    Fund fund = fundRepository.findById(fundId).orElse(null);
    if (fund != null && fund.getBankAccount() != null) {
      return bankAccountMapper.bankAccountToBankAccountDto(fund.getBankAccount());
    }
    return null;
  }


  @Override
  @Transactional
  public void removeDuplicateRecords() {
    List<Notice> notices = (List<Notice>) noticeRepository.findAll();
    List<DrawdownSubTypeRecord> records = new ArrayList<>();
    Map<Long, List<DrawdownSubTypeRecord>> recordsByInvestor = new HashMap<>();
    notices.forEach(notice -> {
      notice.getDrawdownList().forEach(drawdown -> {
        drawdown.getDrawdownSubTypeList().forEach(subType -> {
          notice.getContributors().forEach(
              contributor -> recordsByInvestor.put(contributor.getId(),
                  new ArrayList<>()));
          subType.getRecords().forEach(record -> {
            if (recordsByInvestor.containsKey(record.getInvestor().getId())) {
              recordsByInvestor.get(record.getInvestor().getId()).add(record);
            }
          });
          recordsByInvestor.entrySet().forEach(entry -> {
            if (entry.getValue().size() >= MINIMUM_RECORDS_ALLOWED) {
              records.add(entry.getValue().get(0));
            }
          });
        });
      });
    });
    drawdownSubTypeRecordRepository.deleteAll(records);
  }

  @Override
  public NoticeDto getNoticeRevisionById(Long entityId, Integer revisionNumber) {
    Notice notice = null;
    if (revisionNumber == null) {
      notice = noticeRepository.findById(entityId).orElse(null);
    } else {
      notice = noticeRepository.findRevision(entityId, revisionNumber).get().getEntity();
    }
    return noticeMapper.noticeToNoticeDto(notice);
  }
}
