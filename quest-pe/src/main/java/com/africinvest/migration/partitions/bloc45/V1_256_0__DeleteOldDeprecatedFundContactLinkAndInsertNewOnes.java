package com.africinvest.migration.partitions.bloc45;

import com.africinvest.erp.converters.mappers.FundContactsMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Fund.IFundContactsService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_256_0__DeleteOldDeprecatedFundContactLinkAndInsertNewOnes
    extends BaseJavaMigration {

  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);

  private final DynamicLinkRepository dynamicLinkRepository =
      SpringUtility.getBean(DynamicLinkRepository.class);

  private final IFundContactsService fundContactsService =
      SpringUtility.getBean(IFundContactsService.class);
  private final FundContactsMapper fundContactsMapper =
      SpringUtility.getBean(FundContactsMapper.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<String> newTypeIdentifiers =
        List.of(
            "LinkTypeEnum.AC_MEMBER.Contact",
            "LinkTypeEnum.FUNDRAISING.Contact",
            "LinkTypeEnum.MONITORING.Contact",
            "LinkTypeEnum.SIGNATORY.Contact",
            "LinkTypeEnum.ADMINISTRATION.Contact",
            "LinkTypeEnum.LEGAL.Contact",
            "LinkTypeEnum.CAPITAL_CALLS.Contact",
            "LinkTypeEnum.PROXY_AC_MEMBER.Contact");
    List<String> previousTypeIdentifiers =
        List.of(
            "LinkTypeEnum.AC_MEMBER.",
            "LinkTypeEnum.FUNDRAISING",
            "LinkTypeEnum.MONITORING",
            "LinkTypeEnum.SIGNATORY",
            "LinkTypeEnum.ADMINISTRATION",
            "LinkTypeEnum.LEGAL",
            "LinkTypeEnum.CAPITAL_CALLS",
            "LinkTypeEnum.PROXY_AC_MEMBER");

    dynamicLinkRepository.deleteAllByTypeIdentifierIn(previousTypeIdentifiers);
    dynamicLinkRepository.deleteAllByTypeIdentifierIn(newTypeIdentifiers);

    List<Fund> investors = fundRepository.findAll();
    saveNewDynamicLinks(investors);
  }

  private void saveNewDynamicLinks(List<Fund> investors) {
    investors.forEach(
        fund ->
            fund.getFundContacts()
                .forEach(
                    fundContacts -> {
                      FundContactsDto fundContactsDto =
                          fundContactsMapper.fundContactsToFundContactsDto(fundContacts);
                      fundContactsService.createDynamicLinkForFundContacts(
                          fundContacts, fundContactsDto, fund);
                    }));
  }
}
