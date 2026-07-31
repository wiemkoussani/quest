package com.africinvest.migration.partitions.bloc98;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_451_0__removeDealIcApprovalDuplication extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final IcApprovalRepository icApprovalRepository = SpringUtility.getBean(
      IcApprovalRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<Deal> deals = dealRepository.findAll();

    deals.stream().forEach(deal -> {
      List<IcApproval> icApprovals = deal.getIcApprovals();
      Map<Long, List<IcApproval>> groupedByType = icApprovals.stream()
          .collect(Collectors.groupingBy(
              icApproval -> icApproval.getIcApprovalInstrumentType().getId()
          ));

      List<IcApproval> toDelete = new ArrayList<>();

      groupedByType.forEach((typeId, approvals) -> {
        if (approvals.size() > 1) {

          approvals.sort((a1, a2) -> a2.getId().compareTo(a1.getId()));
          toDelete.addAll(approvals.subList(1, approvals.size()));
        }
      });

      toDelete.forEach(icApproval -> icApprovalRepository.deleteById(icApproval.getId()));

    });
  }
}
