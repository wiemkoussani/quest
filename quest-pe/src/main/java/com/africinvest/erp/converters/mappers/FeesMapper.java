package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.dto.commons.FeesDto;
import com.africinvest.erp.dto.commons.FeesHistoryDto;
import com.africinvest.erp.agentic.model.deal.FeesModelDTO;
import com.africinvest.erp.repository.document.DocumentRepository;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, CompanyMapper.class,
    FundMapper.class, AIUserMapper.class, DealMapper.class,
    DealOverviewMapper.class, CurrencyMapper.class,
    CommonMapperService.class, AfricinvestEntityMapper.class,
    DocumentMapper.class, PaymentDetailMapper.class})

public abstract class FeesMapper {

  @Autowired
  protected DocumentRepository documentRepository;


  @Mapping(target = "description", source = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "scopeOfServices", source = "scopeOfServices", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "history", ignore = true)
  public abstract Fees feesDtoToFees(FeesDto dto);

  @Mapping(target = "advisorName",          expression = "java(fees.getAdvisor() != null ? fees.getAdvisor().toAfricinvestEntityDto().getName() : null)")
  @Mapping(target = "scopeOfServices",      source = "scopeOfServices")
  @Mapping(target = "classification",       source = "classification.value")
  @Mapping(target = "approvedBudgetInLcy",  source = "approvedBudgetInLcy")
  @Mapping(target = "paid",                 expression = "java(fees.getPaymentDetails().stream().mapToDouble(p -> p.getAmount()).sum())")
  @Mapping(target = "amountToBeReInvoiced", source = "amountToBeReInvoiced")
  public abstract FeesModelDTO feesToFeesModelDto(Fees fees);


  @Mapping(target = "description", source = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "invoiceUploadedby", source = "invoiceUploadedBy")
  public abstract FeesHistory feesHistoryDtoToFeesHistory(FeesHistoryDto dto);


  @Mapping(target = "description", source = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "invoiceUploadedBy", source = "invoiceUploadedby")
  public abstract FeesHistoryDto feesHistoryToFeesHistoryDto(FeesHistory feesHistory);


  @Mapping(target = "company", source = "deal.company")
  @Mapping(target = "scopeOfServices", source = "scopeOfServices", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "description", source = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "paid", source = "history", qualifiedByName = "getPaid")
  @Mapping(target = "paidFcy", source = "history", qualifiedByName = "getPaidFcy")
  @Mapping(target = "invoiced", source = "history", qualifiedByName = "getInvoiced")
  public abstract FeesDto feesToFeesDto(Fees fees);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "company", source = "deal.company")
  @Mapping(target = "scopeOfServices", source = "scopeOfServices", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "description", source = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "paid", source = "history", qualifiedByName = "getPaid")
  @Mapping(target = "paidFcy", source = "history", qualifiedByName = "getPaidFcy")
  @Mapping(target = "invoiced", source = "history", qualifiedByName = "getInvoiced")
  public abstract FeesDto feesToFeesDtoNoId(Fees fees);

  @Named("getPaid")
  protected Double getPaid(List<FeesHistory> histories) {
    if (histories == null) {
      return 0D;
    }

    Double paid = 0.0;
    for (FeesHistory history : histories) {
      if (history.getPaidInLcy() != null) {
        paid += history.getPaidInLcy();
      }
    }
    return paid;
  }

  @Named("getPaidFcy")
  protected Double getPaidFcy(List<FeesHistory> histories) {
    if (histories == null) {
      return 0D;
    }
    Double paidFcy = 0.0;
    for (FeesHistory history : histories) {
      if (history.getPaidInLcy() != null) {
        paidFcy += history.getPaidInFcy();
      }
    }
    return paidFcy;
  }

  @Named("getInvoiced")
  protected Double getInvoiced(List<FeesHistory> histories) {
    if (histories == null) {
      return 0D;
    }
    Double invoiced = 0.0;
    for (FeesHistory history : histories) {
      if (history.getPaidInLcy() != null) {
        invoiced += history.getInvoicedInLcy();
      }
    }
    return invoiced;
  }


}
