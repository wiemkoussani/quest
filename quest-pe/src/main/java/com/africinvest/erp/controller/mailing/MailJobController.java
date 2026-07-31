package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.dto.mailing.MailJobDto;
import com.africinvest.erp.service.mailing.IMailJobService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mail-jobs")
public class MailJobController {

  private final IMailJobService mailJobService;


  @GetMapping(value = "/{id}")
  public ResponseEntity<MailJobDto> getMailJobById(@PathVariable Long id) {
    MailJobDto mailJobDto = mailJobService.getMailJobById(id);
    return new ResponseEntity<>(mailJobDto, HttpStatus.OK);
  }

  @GetMapping(value = "/all")
  public ResponseEntity<List<MailJobDto>> getAllMailJobs() {
    List<MailJobDto> mailJobDtoList = mailJobService.getAllMailJobs();
    return new ResponseEntity<>(mailJobDtoList, HttpStatus.OK);
  }

  @PostMapping(value = "/progress")
  public ResponseEntity<List<MailJobDto>> updateProgressAndStatus(@RequestBody List<Long> jobIds) {
    List<MailJobDto> mailJobDtoList = mailJobService.updateProgressAndStatus(jobIds);
    return new ResponseEntity<>(mailJobDtoList, HttpStatus.OK);
  }
}
