import { TableColumn } from 'models-lib';

export class TableColumnOtherAddressService {
  public static getTableColumnOtherAddress() {
    return [
      new TableColumn('Address', 'address', 'address'),
      new TableColumn('City', 'city', 'city'),
      new TableColumn('State', 'state', 'state'),
      new TableColumn('Country', 'country.name', 'country'),
      new TableColumn('Zip Code', 'zip', 'zip'),
      new TableColumn('Type', 'type.value', 'type'),
    ];
  }
}
