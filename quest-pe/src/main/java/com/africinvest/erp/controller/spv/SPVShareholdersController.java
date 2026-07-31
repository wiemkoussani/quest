package com.africinvest.erp.controller.spv;

import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.spv.ShareholderSPVDto;
import com.africinvest.erp.service.spv.ISPVShareholdersService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/shareholders")
public class SPVShareholdersController {

  private final ISPVShareholdersService spvShareholdersService;


  @PostMapping(value = "/{spvId}")
  public ResponseEntity<ShareholderDto> saveSpvShareholder(@PathVariable Long spvId,
      @RequestBody ShareholderSPVDto shareholderDto) {
    return new ResponseEntity<>(
        spvShareholdersService.saveSpvShareholding(spvId, shareholderDto.getShareholder(),
            shareholderDto.getShareholdersToDelete()), HttpStatus.CREATED);
  }

  @GetMapping(value = "/{spvId}")
  public ResponseEntity<List<ShareholderDto>> getSpvShareholders(@PathVariable Long spvId) {
    return new ResponseEntity<>(spvShareholdersService.getSpvShareholders(spvId),
        HttpStatus.OK);
  }


}
