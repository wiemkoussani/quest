package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.document.Document;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

public interface FundDocumentRepository extends CrudRepository<Document, Long>,
    JpaSpecificationExecutor<Document> {

  List<Document> findFundDocumentsByAfricinvestEntity_Id(Long id);
}
