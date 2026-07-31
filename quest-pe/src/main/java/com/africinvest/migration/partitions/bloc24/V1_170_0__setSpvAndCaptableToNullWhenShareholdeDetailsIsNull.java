package com.africinvest.migration.partitions.bloc24;

import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_170_0__setSpvAndCaptableToNullWhenShareholdeDetailsIsNull extends
    BaseJavaMigration {


  private final ShareholderRepository shareholderRepository = SpringUtility.getBean(
      ShareholderRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Shareholder> shareholderList = new ArrayList<>();
    shareholderRepository.findAll().forEach(
        shareholder -> {
          if (shareholder.getShareholderDetails() == null) {
            shareholder.setSpv(null);
            shareholder.setCapTable(null);
            shareholderList.add(shareholder);
          }
        }
    );
    shareholderRepository.saveAll(shareholderList);

  }
}
