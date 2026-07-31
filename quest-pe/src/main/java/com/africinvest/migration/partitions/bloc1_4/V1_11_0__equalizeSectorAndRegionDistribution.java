package com.africinvest.migration.partitions.bloc1_4;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_11_0__equalizeSectorAndRegionDistribution extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final LocationParticipationRepository locationParticipationRepository = SpringUtility.getBean(
      LocationParticipationRepository.class);
  private final GICSParticipationRepository gicsParticipationRepository = SpringUtility.getBean(
      GICSParticipationRepository.class);

  private final MailConfigurationRepository mailConfigurationRepository = SpringUtility.getBean(
      MailConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Company> companyList = companyRepository.findAll();
    companyList.forEach(c -> {
      if (c.getCountriesParticipationOfOperations() != null) {
        c.getCountriesParticipationOfOperations().forEach(p -> {
          p.setPercent((float) (10000 / c.getCountriesParticipationOfOperations().size()) / 100);
        });
        locationParticipationRepository.saveAll(c.getCountriesParticipationOfOperations());
      }
      if (c.getSectorsParticipation() != null) {
        c.getSectorsParticipation().forEach(p -> {
          p.setPercent((float) (10000 / c.getSectorsParticipation().size()) / 100);
        });
        gicsParticipationRepository.saveAll(c.getSectorsParticipation());
      }
    });

    MailConfiguration mailConfiguration = new MailConfiguration();
    mailConfiguration.setId(1L);
    mailConfiguration.setDomain("Outlook");
    mailConfiguration.setHost("smtp-mail.outlook.com");
    mailConfiguration.setPort(587);
    mailConfiguration.setProtocol("smtp");

    MailConfiguration mailConfiguration1 = new MailConfiguration();
    mailConfiguration1.setId(2L);
    mailConfiguration1.setDomain("OVH");
    mailConfiguration1.setHost("ssl0.ovh.net");
    mailConfiguration1.setPort(997);
    mailConfiguration1.setProtocol("smtp");

    List<MailConfiguration> mailConfigurations = new ArrayList<>();
    mailConfigurations.add(mailConfiguration);
    mailConfigurations.add(mailConfiguration1);
    mailConfigurationRepository.saveAll(mailConfigurations);
  }
}
