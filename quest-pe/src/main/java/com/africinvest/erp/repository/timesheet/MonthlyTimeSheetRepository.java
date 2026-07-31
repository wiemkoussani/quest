package com.africinvest.erp.repository.timesheet;

import com.africinvest.erp.domain.timeSheet.MonthlyTimeSheet;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonthlyTimeSheetRepository
    extends CrudRepository<MonthlyTimeSheet, Long>, JpaSpecificationExecutor<MonthlyTimeSheet> {

  List<MonthlyTimeSheet> findByMonthAndYearAndCollaborator(String month, int year, AIUser id);

}
