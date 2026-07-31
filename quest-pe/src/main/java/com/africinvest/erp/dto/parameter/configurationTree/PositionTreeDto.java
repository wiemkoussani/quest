package com.africinvest.erp.dto.parameter.configurationTree;


import com.africinvest.erp.dto.position.PositionFieldsDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class PositionTreeDto {
    private ArrayList<PositionFieldsDto> positionFields;
}
