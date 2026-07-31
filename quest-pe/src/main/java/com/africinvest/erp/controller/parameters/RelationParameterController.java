package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.parameter.BidirectionalRelationParameterDto;
import com.africinvest.erp.service.Parameter.IParameterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters/relations")
public class RelationParameterController {

  private final IParameterService parameterService;


  @GetMapping(value = "/bidirectional-relations")
  public ResponseEntity<List<BidirectionalRelationParameterDto>> getBidirectionalRelationParameters() {
    return new ResponseEntity<>(
        parameterService.getBidirectionalRelationParameters(),
        HttpStatus.OK
    );
  }
}
