package com.africinvest.migration.partitions.bloc98;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.MainTermsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_452_0__removeDealMainTermsDuplication extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final MainTermsRepository mainTermsRepository = SpringUtility.getBean(
      MainTermsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<Deal> deals = dealRepository.findAll();

    deals.stream().forEach(deal -> {
      List<MainTerm> mainTerms = deal.getMainTerms();
      Map<Long, List<MainTerm>> groupedByParam = mainTerms.stream()
          .collect(Collectors.groupingBy(
              mainTerm -> mainTerm.getMainTermParameter().getId()
          ));

      List<MainTerm> toDelete = new ArrayList<>();

      groupedByParam.forEach((typeId, terms) -> {
        if (terms.size() > 1) {
          terms.sort((a1, a2) -> a2.getId().compareTo(a1.getId()));
          toDelete.addAll(terms.subList(1, terms.size()));
        }
      });

      toDelete.forEach(term -> mainTermsRepository.deleteById(term.getId()));

    });
  }
}
