package com.africinvest.migration.partitions.bloc1_4;

import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CapitalizationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.shareholding.ShareholderRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_13_0__captableMigration extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final CapitalizationRepository capitalizationRepository = SpringUtility.getBean(
      CapitalizationRepository.class);
  private final CapTableRepository capTableRepository = SpringUtility.getBean(
      CapTableRepository.class);
  private final ShareholderRepository shareholderRepository = SpringUtility.getBean(
      ShareholderRepository.class);
  private final ShareholdingEventRepository shareholdingEventRepository = SpringUtility.getBean(
      ShareholdingEventRepository.class);
  ;

  @Override
  public void migrate(Context context) throws Exception {
//       List<Company> companies= companyRepository.findCompanyhavingShareholder();
// for (Company company :companies) {
//     Capitalization capitalization = new Capitalization();
//     capitalization.setCompany(company);
//     capitalization = capitalizationRepository.save(capitalization);
//     CapTable capTable = new CapTable();
//     capTable.setCapitalization(capitalization);
//     capTable.setName(company.getName());
//     capTable = capTableRepository.save(capTable);
//     List<Shareholder> shareholders = shareholderRepository.findShareholdersByCompany(company.getId());
//     for (Shareholder shareholder : shareholders) {
//         shareholder.setCapTable(capTable);
//         shareholderRepository.save(shareholder);
//     }
//     List<ShareholdingEvent> shareholdingEvents = shareholdingEventRepository.findShareholdingEventsByCompany(company.getId());
//     for (ShareholdingEvent shareholdingEvent : shareholdingEvents) {
//         shareholdingEvent.setCapTable(capTable);
//         shareholdingEventRepository.save(shareholdingEvent);
//     }
//
//
// }

  }
}
