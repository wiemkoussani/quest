package com.africinvest.migration.partitions.bloc9_4;

import com.africinvest.erp.domain.esg.APSItem;
import com.africinvest.erp.domain.esg.APSValuation;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_104_0__migrateDataFromAPSToAPSValuationInFicheESG extends BaseJavaMigration {

  private final FicheESGRepository ficheESGRepository = SpringUtility.getBean(
      FicheESGRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<FicheESG> ficheESGList = (List<FicheESG>) ficheESGRepository.findAll();
    for (FicheESG fiche : ficheESGList) {
      if (fiche.getAps() != null) {
        fiche.setApsValuation(new APSValuation());

        fiche.getApsValuation().setIndigenousPeoples(
            new APSItem(fiche.getAps().getIndigenousPeoples(), "", "")
        );

        fiche.getApsValuation().setCulturalHeritage(
            new APSItem(fiche.getAps().getCulturalHeritage(), "", "")
        );

        fiche.getApsValuation().setBioConvAndSustNatResMan(
            new APSItem(fiche.getAps().getBioConvAndSustNatResMan(), "", "")
        );

        fiche.getApsValuation().setCommHealthSafeSec(
            new APSItem(fiche.getAps().getCommHealthSafeSec(), "", "")
        );

        fiche.getApsValuation().setPollPrevent(
            new APSItem(fiche.getAps().getPollPrevent(), "", "")
        );

        fiche.getApsValuation().setLabAndworkCond(
            new APSItem(fiche.getAps().getLabAndworkCond(), "", "")
        );

        fiche.getApsValuation().setLandAquiAndInvolReset(
            new APSItem(fiche.getAps().getLandAquiAndInvolReset(), "", "")
        );

        fiche.getApsValuation().setSocialAndEnvirAssess(
            new APSItem(fiche.getAps().getSocialAndEnvirAssess(), "", "")
        );
      }
    }
    ficheESGRepository.saveAll(ficheESGList);
  }
}
