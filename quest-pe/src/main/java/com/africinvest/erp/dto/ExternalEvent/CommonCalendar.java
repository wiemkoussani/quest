package com.africinvest.erp.dto.ExternalEvent;

import lombok.Data;

@Data
public class CommonCalendar {

    private String id;
    private String name;
    private String provider;

    public CommonCalendar() {
    }

    public CommonCalendar(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public CommonCalendar(String id, String name, String provider) {
        this.id = id;
        this.name = name;
        this.provider = provider;
    }
}
