package com.africinvest.migration.partitions.bloc76;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_366_0__linkDocumentToInvestorAndUpdateVehicleSubTpe extends BaseJavaMigration {

  private final InvestorVehicleRepository investorVehicleRepository = SpringUtility.getBean(InvestorVehicleRepository.class);
  private final InvestorRepository investorRepository = SpringUtility.getBean(InvestorRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    updateVehicle();
  }

  public void updateVehicle() {
    List<InvestorVehicle> investorVehicles = investorVehicleRepository.findAll();
    investorVehicleRepository.findAll().forEach(vehicle -> {
      vehicle.setEntitySubType("Vehicle");
      List<Document> documentList = vehicle.getDocuments();
      documentList.forEach(document -> {
        document.setInvestor(vehicle);
      });
      documentRepository.saveAll(documentList);
    });
    investorVehicleRepository.saveAll(investorVehicles);
  }

  public void updateInvestor() {
    List<Investor> investor = investorRepository.findAll();
    investorVehicleRepository.findAll().forEach(vehicle -> {
      List<Document> documentList = vehicle.getDocuments();
      documentList.forEach(document -> {
        document.setInvestor(vehicle);
      });
      documentRepository.saveAll(documentList);
    });
    investorRepository.saveAll(investor);
  }
}