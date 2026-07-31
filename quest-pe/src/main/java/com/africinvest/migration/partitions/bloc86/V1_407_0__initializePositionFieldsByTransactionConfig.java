package com.africinvest.migration.partitions.bloc86;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.positionFieldsConfig.CashflowPositionFieldsLinkRepository;
import com.africinvest.erp.repository.positionFieldsConfig.PositionFieldsTransactionConfigRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_407_0__initializePositionFieldsByTransactionConfig extends BaseJavaMigration {

  private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
      InvestementCashflowTypeRepository.class);
  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
      CashflowFieldsRepository.class);
  private final PositionFieldsRepository positionFieldsRepository = SpringUtility.getBean(
      PositionFieldsRepository.class);
  private final CashflowPositionFieldsLinkRepository cashflowPositionFieldsLinkRepository = SpringUtility.getBean(
      CashflowPositionFieldsLinkRepository.class);
  private final PositionFieldsTransactionConfigRepository positionFieldsTransactionConfigRepository = SpringUtility.getBean(
      PositionFieldsTransactionConfigRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    //Transaction Natures
    Map<String, InvestementCashflowType> typesByCode = investementCashflowTypeRepository
        .findByCodes(
            List.of("SOFT COMMITMENT", "CAPITAL CALL", "HARD COMMITMENT", "PURCHASE SHARES OR CASH OUT", "SHARE RELEASE", "VALUATION",
                "SHARE SALE"))
        .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));
    InvestementCashflowType softCommitmentTransaction = typesByCode.get("SOFT COMMITMENT");
    InvestementCashflowType capitalCallTransaction = typesByCode.get("CAPITAL CALL");
    InvestementCashflowType hardCommitmentTransaction = typesByCode.get("HARD COMMITMENT");
    InvestementCashflowType purchaseSharesTransaction = typesByCode.get("PURCHASE SHARES OR CASH OUT");
    InvestementCashflowType shareReleaseTransaction = typesByCode.get("SHARE RELEASE");
    InvestementCashflowType valuationTransaction = typesByCode.get("VALUATION");
    InvestementCashflowType shareSaleTransaction = typesByCode.get("SHARE SALE");

    //Cashflow Fields
    CashflowFields softAmountCommittedCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Soft Amount Committed",
        "CASHFLOW.CASHFLOW_DIALOG.SOFT_AMOUNT_COMMITTED");
    CashflowFields amountCalledCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Amount Called",
        "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_CALLED");
    CashflowFields hardAmountCommittedCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Hard Amount Committed",
        "CASHFLOW.CASHFLOW_DIALOG.HARD_AMOUNT_COMMITTED");
    CashflowFields acquiredQuantityCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Acquired quantity",
        "CASHFLOW.CASHFLOW_DIALOG.ACQUIRED_QUANTITY");
    CashflowFields totalNominalAcquiredCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Total Nominal Acquired",
        "CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_ACQUIRED");
    CashflowFields totalAcquisitionFeesIcCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Total Acquisition Fees",
        "CASHFLOW.CASHFLOW_DIALOG.TOTAL_ACQUISITION_FEES");
    CashflowFields amountDisbursedIcCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Amount Disbursed",
        "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_DISBURSED");
    CashflowFields disbursedQuantityCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Disbursed Quantity",
        "CASHFLOW.CASHFLOW_DIALOG.DISBURSED_QUANTITY");
    CashflowFields valuationDateCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Valuation Date",
        "CASHFLOW.CASHFLOW_DIALOG.VALUATION_DATE");
    CashflowFields valuationCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Valuation",
        "CASHFLOW.CASHFLOW_DIALOG.VALUATION");
    CashflowFields totalQuantitySoldCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Total Quantity Sold",
        "CASHFLOW.CASHFLOW_DIALOG.TOTAL_QUANTITY_SOLD");
    CashflowFields totalAmountSoldIcCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Total Amount Sold",
        "CASHFLOW.CASHFLOW_DIALOG.TOTAL_AMOUNT_SOLD");
    CashflowFields totalTransferCostsIcCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Total Transfer Costs",
        "CASHFLOW.CASHFLOW_DIALOG.TOTAL_TRANSFER_COSTS");

    //Position Fields
    PositionFields softAmountCommittedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Soft Amount Committed",
        "POSITION.FIELDS.SOFT_AMOUNT_COMMITTED");
    PositionFields softAmountUncalledPositionField = positionFieldsRepository.findByLabelAndLabelKey("Soft Committed Uncalled",
        "POSITION.FIELDS.SOFT_COMMITTED_UNCALLED");
    PositionFields amountCalledPositionField = positionFieldsRepository.findByLabelAndLabelKey("Amount Called",
        "POSITION.FIELDS.AMOUNT_CALLED");
    PositionFields hardAmountCommittedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Hard Amount Committed",
        "POSITION.FIELDS.HARD_AMOUNT_COMMITTED");
    PositionFields softCommittedUncalledPositionField = positionFieldsRepository.findByLabelAndLabelKey("Soft Committed Uncalled",
        "POSITION.FIELDS.SOFT_COMMITTED_UNCALLED");
    PositionFields hardCommittedUncalledPositionField = positionFieldsRepository.findByLabelAndLabelKey("Hard Committed Uncalled",
        "POSITION.FIELDS.HARD_COMMITTED_UNCALLED");
    PositionFields amountDisbursedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Amount Disbursed",
        "POSITION.FIELDS.AMOUNT_DISBURSED");
    PositionFields amountCalledNotDisbursedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Amount Called Not Disbursed",
        "POSITION.FIELDS.AMOUNT_CALLED_NOT_DISBURSED");
    PositionFields quantityDisbursedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Quantity Disbursed",
        "POSITION.FIELDS.QUANTITY_DISBURSED");
    PositionFields hardCommittedNotDisbursedPositionField = positionFieldsRepository.findByLabelAndLabelKey("Hard Committed Not Disbursed",
        "POSITION.FIELDS.HARD_COMMITTED_NOT_DISBURSED");
    PositionFields totalAcquiredQuantityPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Acquired Quantity",
        "POSITION.FIELDS.TOTAL_ACQUIRED_QUANTITY");
    PositionFields nominalAcquiredPositionField = positionFieldsRepository.findByLabelAndLabelKey("Nominal Acquired",
        "POSITION.FIELDS.NOMINAL_ACQUIRED");
    PositionFields totalAcquisitionFeesPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Acquisition Fees",
        "POSITION.FIELDS.TOTAL_ACQUISITION_FEES");
    PositionFields totalAmountPaidPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Amount Paid",
        "POSITION.FIELDS.TOTAL_AMOUNT_PAID");
    PositionFields totalQuantitySoldPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Quantity Sold",
        "POSITION.FIELDS.TOTAL_QUANTITY_SOLD");
    PositionFields totalAmountSoldPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Amount Sold",
        "POSITION.FIELDS.TOTAL_AMOUNT_SOLD");
    PositionFields totalTransferCostsPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Transfer Costs",
        "POSITION.FIELDS.TOTAL_TRANSFER_COSTS");
    PositionFields totalAmountCededPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Amount Ceded",
        "POSITION.FIELDS.TOTAL_AMOUNT_CEDED");
    PositionFields totalRemainingQuantityPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Remaining Quantity",
        "POSITION.FIELDS.TOTAL_REMAINING_QUANTITY");
    PositionFields remainingQuantityT1PositionField = positionFieldsRepository.findByLabelAndLabelKey("Remaining Quantity T1",
        "POSITION.FIELDS.REMAINING_QUANTITY_T1");
    PositionFields remainingQuantityT2PositionField = positionFieldsRepository.findByLabelAndLabelKey("Remaining Quantity T2",
        "POSITION.FIELDS.REMAINING_QUANTITY_T1");
    PositionFields remainingQuantityT3PositionField = positionFieldsRepository.findByLabelAndLabelKey("Remaining Quantity T3",
        "POSITION.FIELDS.REMAINING_QUANTITY_T1");
    PositionFields nominalAmountCededPositionField = positionFieldsRepository.findByLabelAndLabelKey("Nominal Amount Ceded",
        "POSITION.FIELDS.NOMINAL_AMOUNT_CEDED");
    PositionFields totalNominalRemainingPositionField = positionFieldsRepository.findByLabelAndLabelKey("Total Nominal Remaining",
        "POSITION.FIELDS.TOTAL_NOMINAL_REMAINING");

    List<CashflowPositionFieldsLink> links = new ArrayList<>();
    CashflowPositionFieldsLink link1 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link2 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link3 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link4 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link5 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link6 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link7 = new CashflowPositionFieldsLink();
    CashflowPositionFieldsLink link8 = new CashflowPositionFieldsLink();

    //Soft Commitment Links
    link1 = new CashflowPositionFieldsLink(softAmountCommittedCashflowField, softAmountCommittedPositionField, PositionLinkTypeEnum.ADD);
    link2 = new CashflowPositionFieldsLink(softAmountCommittedCashflowField, softAmountUncalledPositionField, PositionLinkTypeEnum.ADD);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(softCommitmentTransaction, links));

    //Capital Call Links
    link1 = new CashflowPositionFieldsLink(amountCalledCashflowField, softAmountUncalledPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.SOFT_AMOUNT_COMMITTED_MINUS_AMOUNT_CALLED);
    link2 = new CashflowPositionFieldsLink(amountCalledCashflowField, hardCommittedUncalledPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_CALLED);
    link3 = new CashflowPositionFieldsLink(amountCalledCashflowField, amountCalledNotDisbursedPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.AMOUNT_CALLED_MINUS_AMOUNT_DISBURSED);
    link4 = new CashflowPositionFieldsLink(amountCalledCashflowField, amountCalledPositionField, PositionLinkTypeEnum.ADD);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2, link3, link4));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(capitalCallTransaction, links));

    //Hard Commitment Links
    link1 = new CashflowPositionFieldsLink(hardAmountCommittedCashflowField, hardAmountCommittedPositionField, PositionLinkTypeEnum.ADD);
    link2 = new CashflowPositionFieldsLink(hardAmountCommittedCashflowField, hardCommittedUncalledPositionField,
        PositionLinkTypeEnum.FORMULA, PositionFormulaEnum.HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_CALLED);
    link3 = new CashflowPositionFieldsLink(hardAmountCommittedCashflowField, hardCommittedNotDisbursedPositionField,
        PositionLinkTypeEnum.FORMULA, PositionFormulaEnum.HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_DISBURSED);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2, link3));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(hardCommitmentTransaction, links));

    //Purchase - Share Subscription or Cash Out Links
    link1 = new CashflowPositionFieldsLink(acquiredQuantityCashflowField, totalAcquiredQuantityPositionField, PositionLinkTypeEnum.ADD);
    link2 = new CashflowPositionFieldsLink(acquiredQuantityCashflowField, totalRemainingQuantityPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.TOTAL_ACQUIRED_QUANTITY_MINUS_TOTAL_QUANTITY_CEDED);

    link3 = new CashflowPositionFieldsLink(totalNominalAcquiredCashflowField, nominalAcquiredPositionField, PositionLinkTypeEnum.ADD);
    link4 = new CashflowPositionFieldsLink(totalNominalAcquiredCashflowField, totalAmountPaidPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.NOMINAL_ACQUIRED_PLUS_TOTAL_ACQUISITION_FEES);
    link5 = new CashflowPositionFieldsLink(totalNominalAcquiredCashflowField, totalNominalRemainingPositionField,
        PositionLinkTypeEnum.FORMULA, PositionFormulaEnum.TOTAL_ACQUIRED_QUANTITY_MINUS_TOTAL_QUANTITY_SOLD);
    link6 = new CashflowPositionFieldsLink(totalAcquisitionFeesIcCashflowField, totalAcquisitionFeesPositionField,
        PositionLinkTypeEnum.ADD);
    link7 = new CashflowPositionFieldsLink(totalAcquisitionFeesIcCashflowField, totalAmountPaidPositionField, PositionLinkTypeEnum.FORMULA,
        PositionFormulaEnum.NOMINAL_ACQUIRED_PLUS_TOTAL_ACQUISITION_FEES);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2, link3, link4, link5, link6, link7));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(purchaseSharesTransaction, links));

    //Share Release
    link1 = new CashflowPositionFieldsLink(amountDisbursedIcCashflowField, amountDisbursedPositionField, PositionLinkTypeEnum.ADD);
    link2 = new CashflowPositionFieldsLink(amountDisbursedIcCashflowField, amountCalledNotDisbursedPositionField,
        PositionLinkTypeEnum.FORMULA, PositionFormulaEnum.AMOUNT_CALLED_MINUS_AMOUNT_DISBURSED);
    link3 = new CashflowPositionFieldsLink(amountDisbursedIcCashflowField, hardCommittedNotDisbursedPositionField,
        PositionLinkTypeEnum.FORMULA, PositionFormulaEnum.HARD_AMOUNT_COMMITTED_MINUS_AMOUNT_DISBURSED);

    link4 = new CashflowPositionFieldsLink(disbursedQuantityCashflowField, quantityDisbursedPositionField, PositionLinkTypeEnum.ADD);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2, link3, link4));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(shareReleaseTransaction, links));

    //Share Sale Links
    link1 = new CashflowPositionFieldsLink(totalQuantitySoldCashflowField, totalQuantitySoldPositionField, PositionLinkTypeEnum.ADD);
    link2 = new CashflowPositionFieldsLink(totalQuantitySoldCashflowField, totalRemainingQuantityPositionField,
        PositionLinkTypeEnum.REDUCE);
    link3 = new CashflowPositionFieldsLink(totalAmountSoldIcCashflowField, totalAmountSoldPositionField, PositionLinkTypeEnum.ADD);
    link4 = new CashflowPositionFieldsLink(totalAmountSoldIcCashflowField, totalAmountCededPositionField, PositionLinkTypeEnum.ADD);
    link5 = new CashflowPositionFieldsLink(totalAmountSoldIcCashflowField, totalNominalRemainingPositionField, PositionLinkTypeEnum.REDUCE);
    link6 = new CashflowPositionFieldsLink(totalTransferCostsIcCashflowField, totalTransferCostsPositionField, PositionLinkTypeEnum.ADD);
    link7 = new CashflowPositionFieldsLink(totalTransferCostsIcCashflowField, totalAmountCededPositionField, PositionLinkTypeEnum.ADD);
    links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1, link2, link3, link4, link5, link6, link7));
    positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(shareSaleTransaction, links));
  }
}
