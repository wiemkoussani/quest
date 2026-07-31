package com.africinvest.migration.partitions.bloc86;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_406_0__AddNewCashflowTransactions extends BaseJavaMigration {

  private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
      InvestementCashflowTypeRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    InvestementCashflowType softCommitement = new InvestementCashflowType(
        true,
        "SOFT COMMITMENT",
        "Soft Commitment",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType capitalCall = new InvestementCashflowType(
        true,
        "CAPITAL CALL",
        "Capital Call",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType hardCommitment = new InvestementCashflowType(
        true,
        "HARD COMMITMENT",
        "Hard Commitment",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType purchaseSharesOrCashOut = new InvestementCashflowType(
        true,
        "PURCHASE SHARES OR CASH OUT",
        "Purchase - Share Subscription or Cash Out",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType shareRelease = new InvestementCashflowType(
        true,
        "SHARE RELEASE",
        "Share Release",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType valuation = new InvestementCashflowType(
        true,
        "VALUATION",
        "Valuation",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType shareSale = new InvestementCashflowType(
        true,
        "SHARE SALE",
        "Share Sale",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType totalProceedsFromShares = new InvestementCashflowType(
        true,
        "TOTAL PROCEEDS FROM SHARES",
        "Total Proceeds from Shares",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType proceedsReceivedActions = new InvestementCashflowType(
        true,
        "PROCEEDS RECEIVED ACTIONS",
        "Proceeds Received Actions",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType conversionIn = new InvestementCashflowType(
        true,
        "CONVERSION IN",
        "Conversion In",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    InvestementCashflowType writeOff = new InvestementCashflowType(
        true,
        "WRITE OFF",
        "Write Off",
        CashflowInstrumentEnum.EQUITY,
        InstrumentTypeEnum.ACTION,
        0L,
        false,
        CashflowTypeEnum.OTHER);

    List<InvestementCashflowType> investmentCashflowTypes = new ArrayList<>(List.of(
        softCommitement,
        capitalCall,
        hardCommitment,
        purchaseSharesOrCashOut,
        shareRelease,
        valuation,
        shareSale,
        totalProceedsFromShares,
        proceedsReceivedActions,
        conversionIn,
        writeOff
    ));

    Set<String> existingCodes = StreamSupport.stream(investementCashflowTypeRepository.findAll().spliterator(), false)
        .map(InvestementCashflowType::getCode)
        .collect(Collectors.toSet());

    List<InvestementCashflowType> newCashflowTypes = investmentCashflowTypes.stream()
        .filter(type -> !existingCodes.contains(type.getCode()))
        .collect(Collectors.toList());

    if (!newCashflowTypes.isEmpty()) {
      investementCashflowTypeRepository.saveAll(newCashflowTypes);
    } else {
      System.out.println("No new investment cashflow types to add.");
    }

  }
}
