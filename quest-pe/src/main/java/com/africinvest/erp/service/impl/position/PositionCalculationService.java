package com.africinvest.erp.service.impl.position;

import com.africinvest.erp.converters.mappers.FundCashflowMapper;
import com.africinvest.erp.converters.mappers.position.PositionFieldsMapper;
import com.africinvest.erp.converters.mappers.position.PositionMapper;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.position.PositionFieldValuesDto;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.erp.repository.positionFieldsConfig.PositionFieldsTransactionConfigRepository;
import com.africinvest.erp.service.position.IPositionCalculationService;
import com.africinvest.erp.service.position.IPositionService;
import com.africinvest.erp.service.positionFieldsConfig.IPositionFieldsTransactionConfigService;
import com.africinvest.utils.Timing;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PositionCalculationService implements IPositionCalculationService {

  private final PositionRepository positionRepository;
  private final PositionMapper positionMapper;
  private final FieldValueHandlerService fieldValueHandlerService;
  private final FundCashflowRepository fundCashflowRepository;
  private final FundCashflowMapper fundCashflowMapper;
  private final FundCashflowDeltaCalculatorService fundCashflowDeltaCalculatorService;
  @Lazy
  private final IPositionFieldsTransactionConfigService positionFieldsTransactionConfigService;
  @Lazy
  private final IPositionService positionService;
  private final PositionFieldsRepository positionFieldsRepository;
  private final PositionFieldsMapper positionFieldsMapper;
  private final PositionFieldsTransactionConfigRepository positionFieldsTransactionConfigRepository;

  @Transactional
  @Override
  public PositionDto calculatePositionByCashflow(FundCashflowDto fundCashflowDto) {
    FundCashflowDto dbfundCashflow = this.getOldSavedCashflow(fundCashflowDto);
    FundCashflowDto deltaCashflow = new FundCashflowDto(true);
    PositionDto positionDto = new PositionDto(true);
    List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = this.getUpdatedCashflowPositionFieldsLinksList(fundCashflowDto,
        dbfundCashflow);
    if (this.isCashflowDateUpdated(fundCashflowDto, dbfundCashflow)) {
      // ReCalculate Position if date changed
      deltaCashflow = fundCashflowDto;
      positionDto = this.findRecalculatedPositionByLastFundCashflowBeforeDate(fundCashflowDto);
    } else {
      // Calculate delta between new not persisted cashflow values and old saved cashflow
      deltaCashflow = fundCashflowDeltaCalculatorService.calculateDelta(dbfundCashflow, fundCashflowDto);
      positionDto = this.getCashflowPositionDto(fundCashflowDto);
    }
    // Calculate Position By Cashflow Delta

    return this.calculatePositionByCashflow(fundCashflowMapper.fundCashflowDtoToFundCashflow(deltaCashflow), positionDto, cashflowPositionFieldsLinksList,positionFieldsRepository.findByActiveTrueOrderBySortRankAsc());
  }

  @Override
  public boolean isCashflowDateUpdated(FundCashflowDto fundCashflowDto, FundCashflowDto dbfundCashflow) {
    return dbfundCashflow.getId() != null && dbfundCashflow.getDate() != null && fundCashflowDto.getId() != null
        && fundCashflowDto.getDate() != null && !isSameDay(dbfundCashflow.getDate(), fundCashflowDto.getDate());
  }

  @Transactional
  @Override
  public void reCalculatePositionsAfterCashflowChange(Long cashflowId, Long fundId, Long companyId) {
      Timing timing = new Timing();
      timing.init();
    List<FundCashflow> fundCashflows = fundCashflowRepository.findAllCompanyFundCashflowsOrderByDateASC(fundId, companyId);
      Map<Long, List<PositionFieldsTransactionConfig>> transactionConfigsByTransactionNatureMap=getPositionFieldsTransactionConfigsByTransactionNatureMap();
      Map<Long,Position> positionMap=getPositionsMap();
      List<FundCashflow> allFundCashflows=fundCashflowRepository.findAll();
    List<PositionFields> allPositionFieldsList=positionFieldsRepository.findByActiveTrueOrderBySortRankAsc();
      fundCashflows.forEach(cashflow -> {reCalculatePositionForCashflow(cashflow, transactionConfigsByTransactionNatureMap,positionMap,allFundCashflows,allPositionFieldsList);});
      timing.getTime();
  }

  @Transactional
  public void reCalculatePositionsAfterConfigurationMatrixChange(Long transactionNatureId) {
      // to initialise new positionfieldvalues correctly we should work on all transaction natures
    List<FundCashflow> fundCashflows = fundCashflowRepository.findAllOrderByDateASC();
     Map<Long, List<PositionFieldsTransactionConfig>> transactionConfigsByTransactionNatureMap=getPositionFieldsTransactionConfigsByTransactionNatureMap();
    Map<Long,Position> positionMap=getPositionsMap();
    List<FundCashflow> allFundCashflows=fundCashflowRepository.findAll();
    List<PositionFields> allPositionFieldsList=positionFieldsRepository.findByActiveTrueOrderBySortRankAsc();
    fundCashflows.forEach(cashflow -> {reCalculatePositionForCashflow(cashflow, transactionConfigsByTransactionNatureMap,positionMap,allFundCashflows,allPositionFieldsList);});
  }

  @Transactional
  public void reCalculatePositionsAfterCashflowFieldsDisabled() {

      List<FundCashflow> fundCashflows = fundCashflowRepository.findAllOrderByDateASC();
       Map<Long, List<PositionFieldsTransactionConfig>> transactionConfigsByTransactionNatureMap=getPositionFieldsTransactionConfigsByTransactionNatureMap();
    Map<Long,Position> positionMap=getPositionsMap();
    List<FundCashflow> allFundCashflows=fundCashflowRepository.findAll();
    List<PositionFields> allPositionFieldsList=positionFieldsRepository.findByActiveTrueOrderBySortRankAsc();
    fundCashflows.forEach(cashflow -> {reCalculatePositionForCashflow(cashflow, transactionConfigsByTransactionNatureMap,positionMap,allFundCashflows,allPositionFieldsList);});
  }

  @Transactional
  public void reCalculatePositionForCashflow(FundCashflow cashflow,Map<Long,
                                                     List<PositionFieldsTransactionConfig>> positionFieldsTransactionConfigsByTransactionNature,Map<Long,Position> positionMap,List<FundCashflow> allFundCashflows,
                                             List<PositionFields> allPositionFields)  {


      PositionDto beforePosition = this.findPositionByLastFundCashflowBeforeDateFromMap(cashflow,positionMap,allFundCashflows);
      List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = this.getCashflowPositionFieldsLinksListFromMap(cashflow,positionFieldsTransactionConfigsByTransactionNature);
      PositionDto newPosition = this.calculatePositionByCashflow(cashflow, beforePosition, cashflowPositionFieldsLinksList,allPositionFields);
      // Update Position
      positionMap.put(cashflow.getId(),positionMapper.positionDtoToPosition(newPosition));
      positionService.saveCashflowPosition(newPosition, cashflow);
  }

  private Map<Long, List<PositionFieldsTransactionConfig>> getPositionFieldsTransactionConfigsByTransactionNatureMap()
  {
      Map<Long, List<PositionFieldsTransactionConfig>> transactionConfigsByTransactionNatureMap=new HashMap<>();
      List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigs = positionFieldsTransactionConfigRepository.findAll();
      positionFieldsTransactionConfigs.forEach(positionFieldsTransactionConfig -> {
          Long key=positionFieldsTransactionConfig.getTransactionNature().getId();
          if(!transactionConfigsByTransactionNatureMap.containsKey(key)) {
              transactionConfigsByTransactionNatureMap.put(key, new ArrayList<>());
          }
          transactionConfigsByTransactionNatureMap.get(key).add(positionFieldsTransactionConfig);
      });

      return transactionConfigsByTransactionNatureMap;
  }

  private Map<Long ,Position> getPositionsMap()
  {
      Map<Long ,Position> positionsMap=new HashMap<>();
      List<Position> positions = positionRepository.findAll();
      positions.forEach(position -> {positionsMap.put(position.getId(), position);});

      return positionsMap;
  }

  @Override
  // Get old saved cashflow if it exists or initialize one
  public FundCashflowDto getOldSavedCashflow(FundCashflowDto fundCashflowDto) {
    FundCashflowDto dbfundCashflow = new FundCashflowDto(true);
    if (fundCashflowDto.getId() != null) {
      dbfundCashflow = fundCashflowMapper.fundCashflowToFundCashflowDto(
          fundCashflowRepository.findByCashflowId(fundCashflowDto.getId()));
    }
    return dbfundCashflow;
  }

  // Get cashflow position if exists or find the last cashflow position
  private PositionDto getCashflowPositionDto(FundCashflowDto fundCashflowDto) {
    Position position = fundCashflowDto.getId() != null ? positionRepository.findById(fundCashflowDto.getId()).orElse(null) : null;
    if (position != null) {
      return positionMapper.positionToPositionDTO(position);
    } else {
      return this.findPositionByLastFundCashflowBeforeDate(fundCashflowDto);
    }
  }

  private List<CashflowPositionFieldsLinkDto> getUpdatedCashflowPositionFieldsLinksList(FundCashflowDto fundCashflowDto,
      FundCashflowDto dbfundCashflow) {
    List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = new ArrayList<>();
    if (fundCashflowDto.getTransactionNature() != null && fundCashflowDto.getTransactionNature().getId() != null) {
      cashflowPositionFieldsLinksList.addAll(positionFieldsTransactionConfigService.getCashflowPositionFieldsLinkByTransactionNature(
          fundCashflowDto.getTransactionNature().getId()));
      // If new cashflow position is different from old saved cashflow update cashflowPositionFieldsLinksList
      if (dbfundCashflow.getTransactionNature() != null && dbfundCashflow.getTransactionNature().getId() != null &&
          !dbfundCashflow.getTransactionNature().getId().equals(fundCashflowDto.getTransactionNature().getId())) {
        cashflowPositionFieldsLinksList.addAll(positionFieldsTransactionConfigService.getCashflowPositionFieldsLinkByTransactionNature(
            dbfundCashflow.getTransactionNature().getId()));
      }
    }
    return cashflowPositionFieldsLinksList;
  }

  private List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinksList(FundCashflowDto fundCashflowDto) {
    List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = new ArrayList<>();
    if (fundCashflowDto.getTransactionNature() != null && fundCashflowDto.getTransactionNature().getId() != null) {
      cashflowPositionFieldsLinksList.addAll(positionFieldsTransactionConfigService.getCashflowPositionFieldsLinkByTransactionNature(
          fundCashflowDto.getTransactionNature().getId()));
    }
    return cashflowPositionFieldsLinksList;
  }
    private List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinksListFromMap(FundCashflow fundCashflow,Map<Long,
            List<PositionFieldsTransactionConfig>> positionFieldsTransactionConfigsByTransactionNature) {
        List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = new ArrayList<>();
        if (fundCashflow.getTransactionNature() != null && fundCashflow.getTransactionNature().getId() != null) {
            cashflowPositionFieldsLinksList.addAll(positionFieldsTransactionConfigService.getCashflowPositionFieldsLinkByTransactionNatureFromMap(
                    fundCashflow.getTransactionNature().getId(),positionFieldsTransactionConfigsByTransactionNature));
        }
        return cashflowPositionFieldsLinksList;
    }

  // Copy position (Id null) of last cashflow by date if it exists or initialize new position
  @Override
  public PositionDto findPositionByLastFundCashflowBeforeDate(FundCashflowDto fundCashflowDto) {
    PositionDto positionDto = new PositionDto(true);
    if (fundCashflowDto != null) {
      Long fundId = fundCashflowDto.getFund() != null ? fundCashflowDto.getFund().getId() : null;
      Long companyId = fundCashflowDto.getCompany() != null ? fundCashflowDto.getCompany().getId() : null;
      Date date = fundCashflowDto.getDate();
      if (fundId != null && companyId != null && date != null) {
        FundCashflow fundCashflow = this.findLastFundCashflowBeforeDate(fundCashflowDto);
        if (fundCashflow != null) {
          Position position = positionRepository.findById(fundCashflow.getId()).orElse(null);
          if (position != null) {
            positionDto = positionMapper.positionToPositionDTO(position);
            positionDto.setId(null);
            return positionDto;
          }
        }
      }
    }
    return positionDto;
  }
    public PositionDto findPositionByLastFundCashflowBeforeDateFromMap(FundCashflow cashflow,Map<Long,Position> positionsMap,List<FundCashflow> allFundCashflows) {
        PositionDto positionDto = new PositionDto(true);
        if (cashflow != null) {
            Long fundId = cashflow.getFund() != null ? cashflow.getFund().getId() : null;
            Long companyId = cashflow.getFund() != null ? cashflow.getCompany().getId() : null;
            Date date = cashflow.getDate();
            if (fundId != null && companyId != null && date != null) {
                FundCashflow fundCashflow = this.findLastFundCashflowBeforeDateFromList(cashflow,allFundCashflows);
                if (fundCashflow != null && positionsMap.containsKey(fundCashflow.getId())) {
                    Position position = positionsMap.get(fundCashflow.getId());
                    if (position != null) {
                        positionDto = positionMapper.positionToPositionDTO(position);
                        positionDto.setId(null);
                        return positionDto;
                    }
                }
            }
        }
        return positionDto;
    }

  @Override
  // Recalculate previous positions in memory and get the last one before the cashflow
  public PositionDto findRecalculatedPositionByLastFundCashflowBeforeDate(FundCashflowDto fundCashflowDto) {
    List<FundCashflow> fundCashflows = fundCashflowRepository.findAllOtherCompanyFundCashflowsBeforeDateOrderByDateASC(
        fundCashflowDto.getId(), fundCashflowDto.getFund().getId(), fundCashflowDto.getCompany().getId(), fundCashflowDto.getDate());
    return recalculatePositionByCashflowList(fundCashflows);

  }
    @Override
    public PositionDto findRecalculatedPositionByLastFundCashflowBeforeDateAndInstrument(FundCashflowDto fundCashflowDto) {
        List<FundCashflow> fundCashflows = fundCashflowRepository.findAllOtherCompanyFundCashflowsByInstrumentBeforeDateOrderByDateASC(
                fundCashflowDto.getId()!=null ? fundCashflowDto.getId() :-1L, fundCashflowDto.getFund().getId(), fundCashflowDto.getCompany().getId(),
                fundCashflowDto.getDate(),fundCashflowDto.getInstrument().getId());
        return recalculatePositionByCashflowList(fundCashflows);

    }

    @Override
    public PositionDto recalculatePositionByCashflowList(List<FundCashflow> fundCashflows)
  {
      PositionDto result= new PositionDto(true);
      boolean instrumentsWithTheSameCurrency=true;
      if (fundCashflows != null && !fundCashflows.isEmpty()) {
          List<PositionFields> allPositionFields= positionFieldsRepository.findByActiveTrueOrderBySortRankAsc();
          final PositionDto[] previousPosition = {new PositionDto(true)}; // Default position for the first element
          List<PositionDto> positionDtoList = fundCashflows.stream()
                  .map(cashflow -> {
                      PositionDto beforePosition = previousPosition[0];
                      FundCashflowDto cashflowDto = fundCashflowMapper.fundCashflowToFundCashflowDto(cashflow);
                      List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList = this.getCashflowPositionFieldsLinksList(cashflowDto);
                      PositionDto calculatedPosition = this.calculatePositionByCashflow(cashflow, beforePosition, cashflowPositionFieldsLinksList,allPositionFields);
                      // Update previousPosition for the next iteration
                      previousPosition[0] = calculatedPosition;
                      return calculatedPosition;
                  })
                  .toList();
          Set<String> fundCashflowsCurrencies=fundCashflows.stream().filter(
                          fundCashflow ->fundCashflow.getInstrument()!=null && fundCashflow.getInstrument().getCurrency()!=null)
                  .map(fundCashflow ->fundCashflow.getInstrument().getCurrency().getName()).collect(Collectors.toSet());
           instrumentsWithTheSameCurrency=fundCashflowsCurrencies.size()<=1;
          result=positionDtoList.get(positionDtoList.size() - 1);

      }
      result.setInstrumentsWithTheSameCurrency(instrumentsWithTheSameCurrency);
      return result;
  }

  public FundCashflow findLastFundCashflowBeforeDate(FundCashflowDto fundCashflowDto) {
    Long id = fundCashflowDto.getId();
    Long fundId = fundCashflowDto.getFund() != null ? fundCashflowDto.getFund().getId() : null;
    Long companyId = fundCashflowDto.getFund() != null ? fundCashflowDto.getCompany().getId() : null;
    Date date = fundCashflowDto.getDate();
    FundCashflow fundCashflow = null;
    if (fundId != null && companyId != null && date != null) {
      List<FundCashflow> beforeDateCashflows =
          id != null ? fundCashflowRepository.findOtherFundCashflowsBeforeDate(id, fundId, companyId, date)
              : fundCashflowRepository.findFundCashflowsBeforeDate(fundId, companyId, date);
      if (beforeDateCashflows != null && !beforeDateCashflows.isEmpty()) {
        if (id == null) {
          fundCashflow = beforeDateCashflows.get(0);
        } else {
          fundCashflow = beforeDateCashflows.stream()
              // Exclude cashflows with the same date but a greater Id if id is not null
              .filter(cashflow -> {
                boolean isSameDay = isSameDay(cashflow.getDate(), date);
                return !(isSameDay && cashflow.getId() > id);
              })
              .findFirst()
              .orElse(null);
        }
      }
    }
    return fundCashflow;
  }
    public FundCashflow findLastFundCashflowBeforeDateFromList(FundCashflow cashflow, List<FundCashflow> allFundCashflows) {
        Long id = cashflow.getId();
        Long fundId = cashflow.getFund() != null ? cashflow.getFund().getId() : null;
        Long companyId = cashflow.getFund() != null ? cashflow.getCompany().getId() : null;
        Date date = cashflow.getDate();
        FundCashflow fundCashflow = null;
        if (fundId != null && companyId != null && date != null) {
            List<FundCashflow> beforeDateCashflows =
                    id != null ? findOtherFundCashflowsBeforeDateInList(allFundCashflows,id, fundId, companyId, date)
                            : findFundCashflowsBeforeDateInList(allFundCashflows,fundId, companyId, date);
            if (beforeDateCashflows != null && !beforeDateCashflows.isEmpty()) {
                if (id == null) {
                    fundCashflow = beforeDateCashflows.get(0);
                } else {
                    fundCashflow = beforeDateCashflows.stream()
                            // Exclude cashflows with the same date but a greater Id if id is not null
                            .filter(cf -> {
                                boolean isSameDay = isSameDay(cf.getDate(), date);
                                return !(isSameDay && cf.getId() > id);
                            })
                            .findFirst()
                            .orElse(null);
                }
            }
        }
        return fundCashflow;
    }
    private  List<FundCashflow> findOtherFundCashflowsBeforeDateInList(
            List<FundCashflow> allFundCashflows,
            Long id,
            Long fundId,
            Long companyId,
            Date date
    ) {
        return allFundCashflows.stream()
                .filter(fc ->
                        fc.getFund().getId().equals(fundId) &&
                                fc.getCompany().getId().equals(companyId) &&
                                !fc.getId().equals(id) &&
                                !fc.getDate().after(date)
                )
                .sorted(
                        Comparator
                                .comparing(FundCashflow::getDate, Comparator.reverseOrder())
                                .thenComparing(FundCashflow::getCreationDate, Comparator.reverseOrder())
                )
                .toList();
    }
    public List<FundCashflow> findFundCashflowsBeforeDateInList(
            List<FundCashflow> allFundCashflows,
            Long fundId,
            Long companyId,
            Date date
    ) {
        return allFundCashflows.stream()
                .filter(fc ->
                        fc.getFund().getId().equals(fundId) &&
                                fc.getCompany().getId().equals(companyId) &&
                                !fc.getDate().after(date)
                )
                .sorted(
                        Comparator
                                .comparing(FundCashflow::getDate, Comparator.reverseOrder())
                                .thenComparing(FundCashflow::getCreationDate, Comparator.reverseOrder())
                )
                .toList();
    }

  private boolean isSameDay(Date date1, Date date2) {
    Calendar cal1 = Calendar.getInstance();
    Calendar cal2 = Calendar.getInstance();
    cal1.setTime(date1);
    cal2.setTime(date2);
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
        cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
        cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
  }

  @Transactional
  public PositionDto calculatePositionByCashflow(FundCashflow deltaCashflow, PositionDto position,
      List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList,List<PositionFields> allPositionField) {
    // Order so as cashflowPositionFieldsLinks of PositionLinkTypeEnum.FORMULA are last
    List<CashflowPositionFieldsLinkDto> orderedCashflowPositionFieldsLinks = this.orderCashflowPositionFieldsLinks(
        cashflowPositionFieldsLinksList);
    HashMap<String ,Object> positionFieldValues = new HashMap<>();
    HashMap<String ,Object> cashflowFieldValues = new HashMap<>();
    PositionDto newPosition = new PositionDto(true);

    position.getPositionFieldValues().forEach(positionFieldValue -> {

        if(positionFieldValue.getPositionField().isActive())
        {
            positionFieldValues.put(positionFieldValue.getPositionField().getLabel(),
                    positionFieldValue.getAmountValue()!=null?positionFieldValue.getAmountValue():positionFieldValue.getQuantityValue());
        }
       });

    this.AddPositionFieldValues(newPosition,positionFieldValues, allPositionField);

    deltaCashflow.getCashflowFieldValues().forEach(cashflowFieldValue -> {
        CashflowFields field=cashflowFieldValue.getCashflowField();
        List<CashflowFieldSingularValue> values = cashflowFieldValue.getValues().stream().toList();
        if(!values.isEmpty() && field.isActive() && !field.isPrincipalField()){
            if(CashflowFieldTypeEnum.MULTICURRENCY.equals(field.getFieldType()))
            {
                cashflowFieldValues.put(field.getLabelKey(),values.get(0).getAmountValue());
            }
            else if(CashflowFieldTypeEnum.NUMBER.equals(field.getFieldType()))
            {
                cashflowFieldValues.put(field.getLabelKey(),fieldValueHandlerService.parseNumber(values.get(0).getValue()));
            }
        }
    });


    orderedCashflowPositionFieldsLinks.forEach(cashflowPositionFieldsLink ->
            this.calculatePositionFieldByFieldsLink(deltaCashflow,cashflowFieldValues, positionFieldValues, cashflowPositionFieldsLink.getCashflowField(),
        cashflowPositionFieldsLink.getPositionField(), cashflowPositionFieldsLink.getPositionLinkTypeEnum(),
        cashflowPositionFieldsLink.getPositionFormulaEnum()));

      newPosition.getPositionFieldValues().forEach(positionFieldValue -> {
          if(positionFieldValue.getPositionField().isActive())
          {
              if(PositionTypeEnum.AMOUNT.equals(positionFieldValue.getPositionField().getPositionType()))
              {
                  positionFieldValue.setAmountValue((MultiCurrencyAmount) positionFieldValues.get(positionFieldValue.getPositionField().getLabel()));
              }
              else
              {
                  positionFieldValue.setQuantityValue((Double) positionFieldValues.get(positionFieldValue.getPositionField().getLabel()));
              }
          }


    });


    return newPosition;
  }

    private void AddPositionFieldValues(PositionDto position, HashMap<String, Object> positionFieldValuesMap, List<PositionFields> allPositionField) {


        allPositionField.forEach(positionField -> {
            if(positionField.isActive())
            {
                if(positionFieldValuesMap.get(positionField.getLabel()) == null)
                {
                    positionFieldValuesMap.put(positionField.getLabel(),positionField.getPositionType()==PositionTypeEnum.AMOUNT?new MultiCurrencyAmount():0.0);

                }
                PositionFieldValuesDto newPositionFieldValue = new PositionFieldValuesDto();
                newPositionFieldValue.setPositionField(positionFieldsMapper.positionFieldsToPositionFieldsDto(positionField));
                if(PositionTypeEnum.AMOUNT.equals(positionField.getPositionType()))
                     newPositionFieldValue.setAmountValue(new MultiCurrencyAmount());
                else
                {
                    newPositionFieldValue.setQuantityValue(0.0);
                }
                position.getPositionFieldValues().add(newPositionFieldValue);
            }
        });

    }

    private List<CashflowPositionFieldsLinkDto> orderCashflowPositionFieldsLinks(
      List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinksList) {
    return cashflowPositionFieldsLinksList.stream()
        .sorted(Comparator.comparing(cashflowPositionFieldsLink ->
            cashflowPositionFieldsLink.getPositionLinkTypeEnum() == PositionLinkTypeEnum.FORMULA
        ))
        .toList();
  }

  public void calculatePositionFieldByFieldsLink(FundCashflow deltaCashflow,HashMap<String ,Object> cashflowFieldValues,  HashMap<String ,Object> positionFieldValues, CashflowFieldsDto cashflowField,
      PositionFieldsDto positionField, PositionLinkTypeEnum positionLinkTypeEnum, PositionFormulaEnum positionFormulaEnum) {
      if(positionField.isActive() && cashflowField.isActive())
      {
          Object cashflowValue =cashflowFieldValues.get(cashflowField.getLabelKey());
          Object oldPositionValue = positionFieldValues.get(positionField.getLabel());
          Object newPositionValue = null;
          if (positionLinkTypeEnum.equals(PositionLinkTypeEnum.ADD)) {
              newPositionValue = fieldValueHandlerService.add(oldPositionValue, cashflowValue);
          } else if (positionLinkTypeEnum.equals(PositionLinkTypeEnum.REDUCE)) {
              newPositionValue = fieldValueHandlerService.subtract(oldPositionValue, cashflowValue);
          } else if (positionLinkTypeEnum.equals(PositionLinkTypeEnum.FORMULA) && positionFormulaEnum != null) {
              newPositionValue = this.applyFormula(deltaCashflow, positionFieldValues, positionFormulaEnum);
          }
          if (newPositionValue != null) {
              positionFieldValues.put(positionField.getLabel(),newPositionValue);
          }
      }

  }

  private Object applyFormula(FundCashflow deltaCashflow,  HashMap<String ,Object> positionFieldValues, PositionFormulaEnum positionFormulaEnum) {


    return switch (positionFormulaEnum) {
      case SOFT_AMOUNT_COMMITTED_MINUS_AMOUNT_CALLED ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Soft Amount Committed"), positionFieldValues.get("Amount Called"));
      case HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_CALLED ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Hard Amount Committed"), positionFieldValues.get("Amount Called"));
      case AMOUNT_CALLED_MINUS_AMOUNT_DISBURSED ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Amount Called"),positionFieldValues.get("Total Value of Shares Paid"));
      case HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_DISBURSED ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Hard Amount Committed"), positionFieldValues.get("Total Value of Shares Paid"));
      case NOMINAL_ACQUIRED_PLUS_TOTAL_ACQUISITION_FEES ->
          fieldValueHandlerService.add(positionFieldValues.get("Nominal Acquired"), positionFieldValues.get("Total Acquisition Fees"));
      case NOMINAL_ACQUIRED_MINUS_NOMINAL_AMOUNT_CEDED ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Nominal Acquired"), positionFieldValues.get("Nominal Amount Ceded"));
      case TOTAL_ACQUIRED_QUANTITY_MINUS_TOTAL_QUANTITY_SOLD ->
          fieldValueHandlerService.subtract(positionFieldValues.get("Total Acquired Quantity"), positionFieldValues.get("Total Quantity Sold"));
      case AMOUNT_DISBURSED_DIVIDED_BY_QUANTITY_DISBURSED ->
              fieldValueHandlerService.div(positionFieldValues.get("Amount Disbursed"), positionFieldValues.get("Quantity Disbursed"));
      case OUTSTANDING_TOTAL_VALUE_OF_SHARES_HELD_AT_COST_MINUS_QUANTITY_OF_SHARES_EXITED_PERCEIVED_MULTIPLIED_BY_TOTAL_VALUE_PER_SHARE ->
        fieldValueHandlerService.subtract(positionFieldValues.get("Outstanding Total Value Of Shares Held At Cost"),
                deltaCashflow.getTotalValueOfSharesExitedPerceivedAtTotalValuePerShare());
      case OUTSTANDING_TOTAL_VALUE_OF_SHARES_SUBSCRIBED_MINUS_QUANTITY_OF_SHARES_EXITED_PERCEIVED_MULTIPLIED_BY_TOTAL_VALUE_PER_SHARE ->
              fieldValueHandlerService.subtract(positionFieldValues.get("Outstanding Total Value Of Shares Subscribed"),
                      deltaCashflow.getTotalValueOfSharesExitedPerceivedAtTotalValuePerShare());

      default -> throw new IllegalArgumentException("Unsupported formula: " + positionFormulaEnum);
    };
  }


}
