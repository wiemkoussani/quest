package com.africinvest.erp.repository.timesheet;

import com.africinvest.erp.domain.timeSheet.DailyTimeSheet;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface TimeSheetRepository extends CrudRepository<DailyTimeSheet, Long>,
    JpaRepository<DailyTimeSheet, Long> {

  List<DailyTimeSheet> findByMonthAndYearAndCollaboratorOrderByDateAsc(String month, int year,
      AIUser id);

  @Query("select DailyTimeSheet from DailyTimeSheet as DailyTimeSheet  where DailyTimeSheet.date >=?1 and DailyTimeSheet.date <=?2 and DailyTimeSheet.collaborator = ?3 order by DailyTimeSheet.date ASC ")
  List<DailyTimeSheet> findTimeSheetToExport(Date startDate, Date endDate, AIUser id);

}
