package com.africinvest.erp.dto.crm;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ContactVisibleColumnsDTO {
    private List<String> visibleColumns;
    private List<Map<String, Object>> rows;
}