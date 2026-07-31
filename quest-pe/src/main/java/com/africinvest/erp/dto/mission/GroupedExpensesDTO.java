package com.africinvest.erp.dto.mission;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GroupedExpensesDTO {
    private String categoryName;
    private List<ExpenseDto> expenses;
}
