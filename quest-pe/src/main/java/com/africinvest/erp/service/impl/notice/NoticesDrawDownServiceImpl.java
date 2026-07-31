package com.africinvest.erp.service.impl.notice;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.NoticeMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.notice.Drawdown;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.notice.*;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.enumerations.AllocationTypeEnum;
import com.africinvest.erp.repository.notice.DrawdownDistributionStatsRepository;
import com.africinvest.erp.repository.notice.DrawdownRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRepository;
import com.africinvest.erp.repository.notice.NoticeRepository;
import com.africinvest.erp.service.notice.INoticesDrawDownService;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NoticesDrawDownServiceImpl implements INoticesDrawDownService {


  public static final int PERCENTAGE_DIVISOR = 100;
  public static final int SCALING_FACTOR = 100;
  private final NoticeMapper noticeMapper;
  private final NoticeRepository noticeRepository;
  private final DrawdownRepository drawdownRepository;
  private final DrawdownSubTypeRepository drawdownSubTypeRepository;
  private final DrawdownDistributionStatsRepository drawdownDistributionStatsRepository;
  private final NoticeUtilsService noticeUtilsService;


  private List<String> loanSearchFields = new ArrayList<>(
      Arrays.asList("subject", "fund.name", "fund.shortName", "issueDate", "dueDate"));

  @Override
  @Transactional
  public void deleteSubDrawdown(Long id) {
    drawdownSubTypeRepository.deleteById(id);
  }

  @Override
  @Transactional
  public void deleteDrawdown(Long id) {
    drawdownSubTypeRepository.deleteByDrawdown_Id(id);
    drawdownDistributionStatsRepository.deleteByDrawdown_Id(id);
    drawdownRepository.deleteById(id);
  }


  @Override
  public DrawdownDto saveDrawDown(DrawdownDto drawdownDto) {
    Drawdown drawdown = drawdownRepository.save(noticeMapper.drawdownDtoToDrawdown(drawdownDto));
    return noticeMapper.drawdownToDrawdownDto(drawdown);
  }

  @Override
  public List<NoticeInvestorDto> calculateDrawdownSubTypesContributions(
      DrawdownSubTypeDistributionDto repartitionDto) {
    List<NoticeInvestorDto> distributionDto = new ArrayList<>();
    if (repartitionDto.getAllocationtype() == null || repartitionDto.getAllocationtype()
        .equals(AllocationTypeEnum.PERCENTAGE_OF_COMMITMENT)) {
      calculateDrawdownSubTypesContributionsForPercentageOfCommitement(repartitionDto, distributionDto);
    } else if (repartitionDto.getAllocationtype()
        .equals(AllocationTypeEnum.PERCENTAGE_OF_DRAWN_COMMITMENT)) {
      calculateDrawdownSubTypesContributionsForPercentageOfDrawnCommitement(repartitionDto, distributionDto);
    } else if (repartitionDto.getAllocationtype()
        .equals(AllocationTypeEnum.PERCENTAGE_OF_REMAINING_COMMITMENT)) {
      calculateDrawdownSubTypesContributionsForPercentageOfRemainingCommitement(repartitionDto, distributionDto);
    } else if (repartitionDto.getAllocationtype().equals(AllocationTypeEnum.MANUALLY)) {
      calculateDrawdownSubTypesContributionsForManualAllocation(repartitionDto, distributionDto);
    }
    return distributionDto;
  }

  public void calculateDrawdownSubTypesContributionsForManualAllocation(DrawdownSubTypeDistributionDto repartitionDto,
      List<NoticeInvestorDto> distributionDto) {
    repartitionDto.getRecords().stream().filter(DrawdownSubTypeRecordDto::isChecked)
        .forEach(recordDto -> {
          NoticeInvestorDto dto = new NoticeInvestorDto();
          dto.setInvestor(recordDto.getInvestor());
          ShareholdingStats stats = new ShareholdingStats();
          stats.setTotalCommitment(recordDto.getAmount());
          stats.setTotalCommitmentPortion(recordDto.getStats().getTotalCommitmentPortion());
          dto.setStats(stats);
          distributionDto.add(dto);
        });
  }

  public void calculateDrawdownSubTypesContributionsForPercentageOfRemainingCommitement(DrawdownSubTypeDistributionDto repartitionDto,
      List<NoticeInvestorDto> distributionDto) {
    HashMap<Long, Double> drawnAmountByInvestor = new HashMap<>();
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getPreviousRecords()) {
      if (drawnAmountByInvestor.containsKey(recordDto.getInvestor().getId())) {
        drawnAmountByInvestor.put(recordDto.getInvestor().getId(),
            drawnAmountByInvestor.get(recordDto.getInvestor().getId()) + ((recordDto.isChecked())
                ? recordDto.getAmount() : 0.0));
      } else {
        drawnAmountByInvestor.put(recordDto.getInvestor().getId(),
            (recordDto.isChecked()) ? recordDto.getAmount() : 0.0);
      }
    }
    Double totalRemaining = 0.0;
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      totalRemaining += recordDto.getStats().getTotalRemaining() - (
          (drawnAmountByInvestor.get(recordDto.getInvestor().getId()) != null)
              ? drawnAmountByInvestor.get(recordDto.getInvestor().getId()) : 0.0);
    }
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      NoticeInvestorDto dto = new NoticeInvestorDto();
      dto.setInvestor(recordDto.getInvestor());
      ShareholdingStats stats = new ShareholdingStats();
      stats.setTotalCommitmentPortion(NumericFormatter.formatRateFloat(
          (recordDto.getStats().getTotalRemaining() - (
              (drawnAmountByInvestor.get(recordDto.getInvestor().getId()) != null)
                  ? drawnAmountByInvestor.get(recordDto.getInvestor().getId()) : 0.0))
              / totalRemaining) * SCALING_FACTOR);
      stats.setTotalCommitment(repartitionDto.getAmount() * (stats.getTotalCommitmentPortion() / PERCENTAGE_DIVISOR));
      dto.setStats(stats);
      distributionDto.add(dto);
    }
  }

  public void calculateDrawdownSubTypesContributionsForPercentageOfDrawnCommitement(DrawdownSubTypeDistributionDto repartitionDto,
      List<NoticeInvestorDto> distributionDto) {
    HashMap<Long, Double> drawnAmountByInvestor = new HashMap<>();
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getPreviousRecords()) {
      if (drawnAmountByInvestor.containsKey(recordDto.getInvestor().getId())) {
        drawnAmountByInvestor.put(recordDto.getInvestor().getId(),
            drawnAmountByInvestor.get(recordDto.getInvestor().getId()) + ((recordDto.isChecked())
                ? recordDto.getAmount() : 0.0));
      } else {
        drawnAmountByInvestor.put(recordDto.getInvestor().getId(),
            (recordDto.isChecked()) ? recordDto.getAmount() : 0.0);
      }
    }
    Double totalDrawn = 0.0;
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      totalDrawn += recordDto.getStats().getTotalDrawn() + (
          (drawnAmountByInvestor.get(recordDto.getInvestor().getId()) != null)
              ? drawnAmountByInvestor.get(recordDto.getInvestor().getId()) : 0.0);
    }
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      NoticeInvestorDto dto = new NoticeInvestorDto();
      dto.setInvestor(recordDto.getInvestor());
      ShareholdingStats stats = new ShareholdingStats();
      stats.setTotalCommitmentPortion(NumericFormatter.formatRateFloat(
          (recordDto.getStats().getTotalDrawn() + (
              (drawnAmountByInvestor.get(recordDto.getInvestor().getId()) != null)
                  ? drawnAmountByInvestor.get(recordDto.getInvestor().getId()) : 0.0))
              / totalDrawn) * SCALING_FACTOR);
      stats.setTotalCommitment(repartitionDto.getAmount() * (stats.getTotalCommitmentPortion() / PERCENTAGE_DIVISOR));
      dto.setStats(stats);
      distributionDto.add(dto);
    }
  }

  public void calculateDrawdownSubTypesContributionsForPercentageOfCommitement(DrawdownSubTypeDistributionDto repartitionDto,
      List<NoticeInvestorDto> distributionDto) {
    Double totalPercentage = 0.0;
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      totalPercentage +=
          (recordDto.isChecked()) ? recordDto.getStats().getTotalCommitmentPortion() : 0.0;
    }
    for (DrawdownSubTypeRecordDto recordDto : repartitionDto.getRecords()) {
      if (recordDto.isChecked()) {
        NoticeInvestorDto dto = new NoticeInvestorDto();
        dto.setInvestor(recordDto.getInvestor());
        ShareholdingStats stats = new ShareholdingStats();
        stats.setTotalCommitment(
            repartitionDto.getAmount() * recordDto.getStats().getTotalCommitmentPortion()
                / totalPercentage);
        dto.setStats(stats);
        distributionDto.add(dto);
      }
    }
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<DrawdownShortcutDto> getFiltredNoticesDrawdowns(NoticeFilterDto filter) {
    List<DrawdownShortcutDto> dtos = new ArrayList<>();
    SpecificationConfig specificationConfig = new SpecificationConfig();
    specificationConfig.setSearchFields(loanSearchFields);
    Specification<Notice> specification = Specification.where(
        new EntitySpecification<>(noticeUtilsService.getNoticeSpecification(filter), specificationConfig));
    long debut = System.currentTimeMillis();
    List<Notice> notices = noticeRepository.findAll(specification);
    List<Drawdown> drawdowns = drawdownRepository.findAllByNoticeInOrderByDate(notices);
    System.out.println("query time:    " + (System.currentTimeMillis() - debut));

    List<Drawdown> sortedDrawdowns = new ArrayList<>();
    Map<Notice, List<Drawdown>> groupedListByNotice = drawdowns.stream()
        .collect(Collectors.groupingBy(Drawdown::getNotice, Collectors.toList()));
    groupedListByNotice.values().forEach(list -> {
      Collections.sort(list, Comparator.comparingInt(Drawdown::getOrderInNotice));
      sortedDrawdowns.addAll(list);
    });
    debut = System.currentTimeMillis();
    sortedDrawdowns.stream()
        .sorted(Comparator.nullsLast((e1, e2) -> e1.getDate().compareTo(e2.getDate())))
        .forEach(drawdown -> {
          DrawdownShortcutDto dto = noticeMapper.drawdownToDrawdownShortcutDto(drawdown);
          dto.setNotice(noticeMapper.noticeToNoticeShortcutDto(drawdown.getNotice()));
          dtos.add(dto);
        });
    System.out.println("sort & conversion time:    " + (System.currentTimeMillis() - debut));
    Long count = Long.valueOf(drawdowns.size());

    return new ResultListWrapper<>(count, dtos);
  }

  @Override
  public List<DrawdownDto> getDrawDownsByNoticeId(Long noticeId) {
    List<DrawdownDto> dtos = new ArrayList<>();
    for (Drawdown drawdown : drawdownRepository.findAllByNotice_Id(noticeId)) {
      dtos.add(noticeMapper.drawdownToDrawdownDto(drawdown));
    }
    return dtos;
  }

}
