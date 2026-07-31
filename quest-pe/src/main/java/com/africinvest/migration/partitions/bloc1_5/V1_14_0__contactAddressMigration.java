package com.africinvest.migration.partitions.bloc1_5;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_14_0__contactAddressMigration extends BaseJavaMigration {

  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);
  private final AddressRepository addressRepository = SpringUtility.getBean(
      AddressRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Contact> contacts = contactRepository.findContactsHavingCountries();
    for (Contact contact : contacts) {
      for (Location country : contact.getCountries()) {
        Address address = new Address();
        address.setContact(contact);
        address.setAddress(contact.getAddress());
        address.setCountry(country);
        addressRepository.save(address);
      }
    }

  }
}
