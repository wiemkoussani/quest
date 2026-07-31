package com.africinvest.migration.partitions.bloc115;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.lang.reflect.Field;
import java.util.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_522_0__addCashflowFieldValues extends BaseJavaMigration {

  public static final Map<String, String> fieldNameToLabelMap = Map.<String, String>ofEntries(
      Map.entry("amountInFcy", "Amount In Fcy"),
      Map.entry("amountInLcy", "Amount In Lcy"),
      Map.entry("exchangeRate", "Exchange Rate"),
      Map.entry("numberOfShares", "Number Of Shares"),
      Map.entry("pricePerShare", "Price Per Share"),
      Map.entry("nominalValue", "Nominal Value"),
      Map.entry("averageCostPricePerShare", "Avg Cost Price Per Share"),
      Map.entry("balanceLoan", "Balance Loan"),
      Map.entry("numberOfCB", "Number of CB"),
      Map.entry("pricePerCB", "Price Per CB"),
      Map.entry("exitType", "Exit Type"),
      Map.entry("valuationMethod", "Valuation Method"),
      Map.entry("preMoneyValuation", "Pre-money Valuation"),
      Map.entry("postMoneyValuation", "Post-money Valuation"),
      Map.entry("ebitdaMultiple", "Ebitda multiples"),
      Map.entry("yearOfReference", "Year Of Reference"),
      Map.entry("per", "PER"),
      Map.entry("priceToBook", "Price To Book"),
      Map.entry("currency", "Currency"),
      Map.entry("amountInvestedInSPV", "Amount invested/received by SPV"),
      Map.entry("loan", "Loan"),
      Map.entry("cashflowStage", "Stage"),
      Map.entry("realized", "Realized"),
      Map.entry("options", "options"),
      Map.entry("calculationMethod", "Calculation method"),
      Map.entry("softAmountCommitted", "Soft Amount Committed"),
      Map.entry("capitalCallNumber", "Capital call Number"),
      Map.entry("dueDateCapitalCall", "Due Date Capital Call"),
      Map.entry("amountCalled", "Amount Called"),
      Map.entry("hardAmountCommitted", "Hard Amount Committed"),
      Map.entry("acquiredQuantity", "Quantity Subscribed"),
      Map.entry("unitPrice", "Nominal Value per Share"),
      Map.entry("issuancePremiumPerShare", "Issuance Premium Per Share"),
      Map.entry("totalValueOfShares", "Total value of shares subscribed"),
      Map.entry("totalNominalAcquired", "Total Nominal Value of Shares Paid"),
      Map.entry("totalAcquisitionFees", "Total Acquisition Fees"),
      Map.entry("amountDisbursed", "Total Value of Shares Paid"),
      Map.entry("disbursedQuantity", "Quantity of Shares Paid"),
      Map.entry("valuationDate", "Valuation Date"),
      Map.entry("workings", "Workings"),
      Map.entry("valuation", "Valuation"),
      Map.entry("totalQuantitySold", "Total Quantity Sold"),
      Map.entry("unitPriceOfSale", "Unit Price Of Sale"),
      Map.entry("unitTransferCosts", "Unit Transfer Costs"),
      Map.entry("totalAmountSold", "Total Amount Sold"),
      Map.entry("totalTransferCosts", "Total Transfer Costs"),
      Map.entry("dateOfDisbursement", "Date of disbursement"),
      Map.entry("invoiceNumber", "Invoice number"),
      Map.entry("invoiceDate", "Invoice Date"),
      Map.entry("dueDate", "Due date"),
      Map.entry("principalInvoiced", "Principal invoiced"),
      Map.entry("isPrincipalPaid", "Principal Paid"),
      Map.entry("principalPaymentDate", "Principal Payment Date"),
      Map.entry("principalPaidAmount", "Principal Paid Amount"),
      Map.entry("netInterestsInvoiced", "Net Interests invoiced"),
      Map.entry("areInterestsPaid", "Are Net Interests Paid"),
      Map.entry("interestPaymentDate", "Net Interests Payment Date"),
      Map.entry("netInterestsPaidAmount", "Net Interests Paid Amount"),
      Map.entry("transactionFeesInvoiced", "Transaction Fees invoiced"),
      Map.entry("areTransactionFeesPaid", "Are Transaction Fees Paid"),
      Map.entry("transactionFeesPaymentDate", "Transaction Fees Payment Date"),
      Map.entry("transactionFeesPaidAmount", "Transaction Fees Paid Amount"),
      Map.entry("fixedInterestsInvoiced", "Fixed Interests invoiced"),
      Map.entry("areFixedInterestsPaid", "Are Fixed Interests Paid"),
      Map.entry("fixedInterestsPaymentDate", "Fixed Interests Payment Date"),
      Map.entry("fixedInterestsPaidAmount", "Fixed Interests Paid Amount"),
      Map.entry("variableInterestsInvoiced", "Variable Interests invoiced"),
      Map.entry("areVariableInterestsPaid", "Are Variable Interests Paid"),
      Map.entry("variableInterestsPaymentDate", "Variable Interests Payment Date"),
      Map.entry("variableInterestsPaidAmount", "Variable Interests Paid Amount"),
      Map.entry("lateInterestsInvoiced", "Late Interests invoiced"),
      Map.entry("areLateInterestsPaid", "Are Late Interests Paid"),
      Map.entry("lateInterestsPaymentDate", "Late Interests Payment Date"),
      Map.entry("lateInterestsPaidAmount", "Late Interests Paid Amount"),
      Map.entry("withholdingTaxToDeductInvoiced", "Withholding tax to deduct invoiced"),
      Map.entry("areWithholdingTaxToDeductPaid", "Are Withholding tax to deduct Paid"),
      Map.entry("withholdingTaxToDeductPaymentDate", "Withholding tax to deduct Payment Date"),
      Map.entry("withholdingTaxToDeductPaidAmount", "Withholding tax to deduct Paid Amount"),
      Map.entry("totalValuePerShare", "Total Value per Share"),
      Map.entry("shareNumber", "Share number"),
      Map.entry("quantityOfSharesExitedCommitted", "Quantity of Shares Exited Committed"),
      Map.entry("totalValuePerShareExited", "Total Value per Share Exited"),
      Map.entry("totalValuePerShareExitCommitted", "Total Value per Share Exit Committed"),
      Map.entry("totalValueOfSharesExitedCommitted", "Total Value of Shares Exited Committed"),
      Map.entry("quantityOfSharesExitedPerceived", "Quantity of Shares Exited Perceived"),
      Map.entry("totalValueOfSharesExitedPerceived", "Total Value of Shares Exited Perceived"),
      Map.entry("totalNominalValueOfSharesExitedPerceived", "Total Nominal Value of Shares Exited Perceived"),
      Map.entry("totalPremiumValueOfSharesExitedPerceived", "Total Premium Value of Shares Exited Perceived"),
      Map.entry(
          "totalCapitalGainOrLossBasedOnTheTransactionBasedMethod",
          "Total Capital Gain or Loss Based on the Transaction Based Method"
      ),
      Map.entry(
          "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod",
          "Total Capital Gain or Loss Based on the Weighted Average Cost Method"
      ),
      Map.entry("totalCapitalGainOrLossOnSharesExitedDue", "Total Capital Gain or Loss on Shares Exited Due"),
      Map.entry("transactionFeeDue", "Transaction Fee Due"),
      Map.entry("dividendsDue", "Dividends Due"),
      Map.entry("boardAllowanceFeeDue", "Board Allowance Fee Due"),
      Map.entry("transactionFeePerceived", "Transaction Fee Perceived"),
      Map.entry("dividendsPerceived", "Dividends Perceived"),
      Map.entry("boardAllowanceFeePerceived", "Board Allowance Fee Perceived"),
      Map.entry(
          "totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod",
          "Total capital gain or loss on shares exited committed transaction method"
      ),
      Map.entry(
          "totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethod",
          "Total capital gain or loss on shares exited committed weighted average cost method"
      ),
      Map.entry("averageAcquisitionValuePerSharePaid", "Average Acquisition Value per Share Paid"),
      Map.entry("multipleSales", "Sales Multiple"),
      Map.entry(
          "totalCapitalGainOrLossOnSharesExitedReceived",
          "Total Capital Gain or Loss on Shares Exited Received"
      )
  );

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  private final FundCashflowRepository cashflowRepository = SpringUtility.getBean(FundCashflowRepository.class);
  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(CashflowFieldsRepository.class);
  private final DocumentMapper documentMapper = SpringUtility.getBean(DocumentMapper.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    HashMap<String, CashflowFields> cashflowFieldsMap = new HashMap<>();
    cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc().forEach(cashflowFields ->
        cashflowFieldsMap.put(cashflowFields.getLabel(), cashflowFields)
    );

    List<FundCashflow> cashflowsList = cashflowRepository.findAll();

    for (FundCashflow cashflow : cashflowsList) {
      List<CashflowFieldValues> cashflowFieldValues = cashflow.getCashflowFieldValues();

      // Build the set of already-persisted labels for this cashflow.
      Set<String> existingFieldLabels = new HashSet<>();
      for (CashflowFieldValues fieldValues : cashflowFieldValues) {
        existingFieldLabels.add(fieldValues.getCashflowField().getLabel());
      }

      for (Field field : FundCashflow.class.getDeclaredFields()) {
        field.setAccessible(true);

        String fieldName = field.getName();
        if (!fieldNameToLabelMap.containsKey(fieldName)) {
          continue;
        }

        String cashflowFieldLabel = fieldNameToLabelMap.get(fieldName);
        CashflowFields cashflowFields = cashflowFieldsMap.get(cashflowFieldLabel);
        if (cashflowFields == null) {
          continue;
        }

        // Skip if a CashflowFieldValues for this label already exists.
        if (existingFieldLabels.contains(cashflowFields.getLabel())) {
          continue;
        }

        Object value;
        try {
          value = field.get(cashflow);
        } catch (IllegalAccessException e) {
          // Rethrow so Flyway marks the migration as FAILED and it can be repaired + retried.
          throw new RuntimeException(
              "Failed to access field '" + fieldName + "' on FundCashflow id=" + cashflow.getId(), e
          );
        }

        CashflowFieldSingularValue cashflowFieldSingularValue = buildSingularValue(value, cashflow);

        CashflowFieldValues fieldValues = new CashflowFieldValues();
        fieldValues.setCashflowField(cashflowFields);
        fieldValues.setValues(new ArrayList<>());
        fieldValues.getValues().add(cashflowFieldSingularValue);

        cashflowFieldValues.add(fieldValues);

        // Keep the set in sync so that if two fieldNameToLabelMap entries ever resolve
        // to the same label, the second one is skipped within this run as well.
        existingFieldLabels.add(cashflowFields.getLabel());
      }
    }

    cashflowRepository.saveAll(cashflowsList);
  }

  private CashflowFieldSingularValue buildSingularValue(Object value, FundCashflow cashflow) {
    CashflowFieldSingularValue singular = new CashflowFieldSingularValue();

    if (value instanceof MultiCurrencyAmount multiCurrencyAmount) {
      singular.setAmountValue(multiCurrencyAmount);

    } else if (value instanceof Parameter parameter) {
      singular.setValue(String.valueOf(parameter.getValue()));
      singular.setFrenchValue(String.valueOf(parameter.getValue()));

    } else if (value instanceof com.africinvest.erp.domain.parameter.Currency currency) {
      singular.setValue(String.valueOf(currency.getName()));
      singular.setFrenchValue(String.valueOf(currency.getName()));

    } else if (value instanceof List<?> list && list.stream().allMatch(Document.class::isInstance)) {
      @SuppressWarnings("unchecked")
      List<Document> documents = (List<Document>) list;
      List<DocumentDto> documentDtos = documents.stream()
          .map(documentMapper::documentToDocumentDto)
          .toList();
      try {
        singular.setValue(OBJECT_MAPPER.writeValueAsString(documentDtos));
      } catch (JsonProcessingException e) {
        // Rethrow so Flyway marks the migration as FAILED and it can be repaired + retried.
        throw new RuntimeException(
            "Failed to serialize documents for FundCashflow id=" + cashflow.getId(), e
        );
      }

    } else {
      singular.setValue(value == null ? "" : String.valueOf(value));
    }

    return singular;
  }

  public String getLabelFromFieldName(String fieldName) {
    if (fieldName == null || fieldName.isEmpty()) {
      return fieldName;
    }
    String withSpaces = fieldName.replaceAll("([a-z])([A-Z])", "$1 $2");
    return withSpaces.substring(0, 1).toUpperCase() + withSpaces.substring(1);
  }
}