package com.africinvest.migration.partitions.bloc9_3;

import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.jsoup.Jsoup;

public class V1_96_0__migrateAddressAndCountryForCompanies extends BaseJavaMigration {


  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);

  private final AddressRepository addressRepository = SpringUtility.getBean(
      AddressRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    companyRepository.findByAddressIsNotNull().stream().forEach(
        company -> {
          if (company.getFullAddress() != null) {
            if (company.getFullAddress().getAddress() == null) {
              company.getFullAddress().setAddress(Jsoup.parse(company.getAddress()).text());
            }
          } else {
            company.setFullAddress(addressRepository.save(new Address(
                Jsoup.parse(company.getAddress()).text())));
          }

        }
    );

    companyRepository.findByCountryIsNotNull().stream().forEach(
        company -> {
          if (company.getFullAddress() != null) {
            if (company.getFullAddress().getCountry() == null) {
              company.getFullAddress().setCountry(company.getCountry());
            }
          } else {
            company.setFullAddress(addressRepository.save(new Address(
                company.getCountry())));
          }

        }
    );
  }
}
