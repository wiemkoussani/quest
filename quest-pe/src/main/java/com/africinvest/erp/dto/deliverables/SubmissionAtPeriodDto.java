package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmissionAtPeriodDto {

  private String submission;
  private Period period;
  private Date consultationDate;
}
