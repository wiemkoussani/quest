package com.africinvest.migration.partitions.bloc20;

import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.Date;
import java.util.List;

public class V1_156_0__updateKeyDateWithWrongValues extends
    BaseJavaMigration {


  private final CompanyKeyDateRepository companyKeyDateRepository = SpringUtility.getBean(
      CompanyKeyDateRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    int year = 1970;
    List<CompanyKeyDate> keyDates = companyKeyDateRepository.findAll();

    keyDates.stream().filter(companyKeyDate -> companyKeyDate.getCompany() != null
        && companyKeyDate.getDate() != null
        && companyKeyDate.getDate().getYear() == (new Date(year).getYear())).forEach(companyKeyDate -> companyKeyDate.setDate(null));
    companyKeyDateRepository.saveAll(keyDates);

  }
}
