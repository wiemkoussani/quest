package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.dto.mailing.MailInfoDto;
import com.africinvest.erp.service.mailing.IMailSendingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mass-mail-sender")
public class MassMailSenderController {

  private final IMailSendingService mailSender;
  private final TaskScheduler taskScheduler;


  @PostMapping()
  public @ResponseBody ResponseEntity<Boolean> sendEmail(@RequestBody MailInfoDto mailInfo) {

    if (mailInfo.getTime() == null) {
      Long jobId = this.mailSender.saveMailInfo(mailInfo);
      this.mailSender.launchJob(jobId);

    } else {
      Date launchDateTime = new Date(mailInfo.getTime());
      taskScheduler.schedule(() -> {
        Long jobId = this.mailSender.saveMailInfo(mailInfo);
        this.mailSender.launchJob(jobId);
      }, launchDateTime);
    }
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
