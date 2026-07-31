package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.EconomicSectorsDto;
import com.africinvest.erp.service.grantmanagement.IEconomicSectorsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/grants/economic-sectors")
public class EconomicSectorsController {

  private final IEconomicSectorsService economicSectorsService;

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<EconomicSectorsDto> getEconomicSectors(@PathVariable Long id) {
    ResponseEntity<EconomicSectorsDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      EconomicSectorsDto economicSectorsDto = economicSectorsService.getEconomicSectors(id);
      return new ResponseEntity<>(economicSectorsDto, HttpStatus.OK);

    }
    return response;
  }
}

