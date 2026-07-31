package com.africinvest.erp.dto.importExcel.capTable;

import com.africinvest.erp.dto.shareholding.AddNewOperationDto;
import com.africinvest.erp.dto.shareholding.CapTableDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CapTableAndOperations {

  CapTableDTO capTable;

  List<AddNewOperationDto> operations;
}
