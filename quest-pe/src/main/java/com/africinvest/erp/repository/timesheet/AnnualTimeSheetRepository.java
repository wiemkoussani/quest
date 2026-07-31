package com.africinvest.erp.repository.timesheet;

import com.africinvest.erp.domain.timeSheet.AnnualTimeSheet;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnualTimeSheetRepository extends CrudRepository<AnnualTimeSheet, Long> {

  List<AnnualTimeSheet> findByYearAndCollaborator(int year, AIUser user);

}
