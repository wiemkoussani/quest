package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.dto.mailing.MassMailInfoDto;
import com.africinvest.erp.service.mailing.IMailJobService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mass-mail-display")
public class MassMailingDisplayController {

  private final IMailJobService mailJobService;


  @GetMapping(value = "/jobs/{id}")
  public ResponseEntity<List<MassMailInfoDto>> getAllMassMailInfoByJob(@PathVariable Long id) {
    List<MassMailInfoDto> mailInfoDtoList = mailJobService.getAllMassMailInfoByJob(id);
    return new ResponseEntity<>(mailInfoDtoList, HttpStatus.OK);
  }

}
