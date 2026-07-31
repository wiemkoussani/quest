package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PromoterDto {

  private Long id;
  @NotBlank
  private String firstName;
  @NotBlank
  private String lastName;
  private List<AddressDto> addresses = new ArrayList<>();
  private String mainPhone;
  private Long cinPassport;
  private ParameterDto nationality;

}
