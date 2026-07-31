package com.africinvest.erp.controller.calendar;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GoogleResponseDto {
    private String httpLink;
    private String code;
}
