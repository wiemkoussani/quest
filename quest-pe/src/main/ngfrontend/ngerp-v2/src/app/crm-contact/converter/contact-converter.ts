import { ContactName, Contact } from 'models-lib';
import { ContactGrid } from '../models/ContactGrid';

export class ContactConverter {
  constructor() {}
  toContactName(contact: Contact): ContactName {
    let contactName = new ContactName();
    if (contact.id != null) contactName.id = contact.id;
    if (contact.firstName != null) {
      contactName.firstName = contact.firstName;
      contactName.name = contact.firstName;
    }
    if (contact.lastName != null) {
      contactName.lastName = contact.lastName;
      contactName.name += ` ${contact.lastName}`;
    }
    if (contact.mainMail != null) contactName.mainMail = contact.mainMail.value;

    return contactName;
  }

  toContactGrid(contact: any): ContactGrid {
    let contactGrid = new ContactGrid();
    if (contact.id != null) contactGrid.id = contact.id;
    if (contact.firstName != null) {
      contactGrid.firstName = contact.firstName;
    }
    if (contact.lastName != null) {
      contactGrid.lastName = contact.lastName;
    }
    if (contact.mainMail != null) contactGrid.email = contact.mainMail;
    if (contact.employedBy != null) contactGrid.employee = contact.employedBy;
    if (contact.type != null) contactGrid.type = contact.type;
    if (contact.permissionLevel != null) contactGrid.permissionLevel = contact.permissionLevel;
    return contactGrid;
  }
}
