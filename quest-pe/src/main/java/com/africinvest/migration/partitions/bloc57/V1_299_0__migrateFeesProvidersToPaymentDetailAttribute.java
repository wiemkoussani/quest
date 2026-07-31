package com.africinvest.migration.partitions.bloc57;

import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fees.PaymentDetail;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.fees.PaymentDetailRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class V1_299_0__migrateFeesProvidersToPaymentDetailAttribute extends BaseJavaMigration {

  private final FeesRepository feesRepository = SpringUtility.getBean(
      FeesRepository.class);

  private final PaymentDetailRepository paymentDetailRepository = SpringUtility.getBean(
      PaymentDetailRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Fees> fees = feesRepository.findAll();

    Map<Fees, List<PaymentDetail>> feesToPaymentDetailsMap = new HashMap<>();

    for (Fees fee : fees) {
      List<PaymentDetail> paymentDetails = createPaymentDetailsForFee(fee);
      feesToPaymentDetailsMap.put(fee, paymentDetails);
    }

    List<PaymentDetail> allPaymentDetails = new ArrayList<>();
    feesToPaymentDetailsMap.values().forEach(allPaymentDetails::addAll);
    paymentDetailRepository.saveAll(allPaymentDetails);

    feesToPaymentDetailsMap.forEach((fee, paymentDetails) -> {
      fee.setPaymentDetails(paymentDetails);
      feesRepository.save(fee);
    });
  }

  private List<PaymentDetail> createPaymentDetailsForFee(Fees fee) {
    List<PaymentDetail> paymentDetails = new ArrayList<>();

    fee.getProviders().forEach(provider -> {
      PaymentDetail paymentDetail = new PaymentDetail();
      paymentDetail.setProvider(provider);
      paymentDetail.setAmount(0.0);
      paymentDetails.add(paymentDetail);
    });

    return paymentDetails;
  }
}