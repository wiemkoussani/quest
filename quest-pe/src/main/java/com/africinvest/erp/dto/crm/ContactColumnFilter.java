package com.africinvest.erp.dto.crm;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactColumnFilter {

  List<ContactNameDto> contactOwner;

  List<AfricinvestEntityDto> employee;

  List<String> firstName;

  List<String> jobTitles;

  List<String> lastName;

  List<String> mails;

  List<String> phones;

  List<String> types;

  public ContactColumnFilter() {
    this.contactOwner = new ArrayList<ContactNameDto>();
    this.employee = new ArrayList<AfricinvestEntityDto>();
    this.firstName = new ArrayList<String>();
    this.jobTitles = new ArrayList<String>();
    this.lastName = new ArrayList<String>();
    this.mails = new ArrayList<String>();
    this.phones = new ArrayList<String>();
    this.types = new ArrayList<String>();

  }
}
