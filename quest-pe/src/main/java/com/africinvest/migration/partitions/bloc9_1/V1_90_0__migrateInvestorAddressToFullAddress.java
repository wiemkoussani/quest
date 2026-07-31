package com.africinvest.migration.partitions.bloc9_1;

import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.jsoup.Jsoup;

public class V1_90_0__migrateInvestorAddressToFullAddress extends BaseJavaMigration {


  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);

  private final AddressRepository addressRepository = SpringUtility.getBean(
      AddressRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    investorRepository.findByAdressNotNull().stream().forEach(
        investor -> {
          investor.setFullAddress(addressRepository.save(new Address(
              Jsoup.parse(investor.getAdress()).text())));
        }
    );
  }
}
