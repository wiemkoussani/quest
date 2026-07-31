package com.africinvest.erp.repository.ai.reporting;

import com.africinvest.erp.domain.ai.reporting.SavedReport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavedReportRepository extends JpaRepository<SavedReport, Long> {

  List<SavedReport> findByUser_IdOrderByUpdatedAtDesc(Long userId);

  Optional<SavedReport> findByIdAndUser_Id(Long id, Long userId);
}
