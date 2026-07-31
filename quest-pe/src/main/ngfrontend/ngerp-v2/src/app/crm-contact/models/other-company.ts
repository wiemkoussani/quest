import { ContactInfo, AfricInvestEntityDto } from 'models-lib';
import { isNil } from 'lodash';

export class OtherCompany {
  id: number;
  name: string;
  countries: any[] = [];
  type: any = {};
  countCountrie: number;
  countryNames = [];
  telephones: ContactInfo[] = [];
  parentGroup: AfricInvestEntityDto;
  parentGroupType: string;
  email: string;
  address: string;
  constructor() {}

  convert(otherCompany) {
    let f: string = 'er';
    f.toLowerCase();
    this.id = otherCompany.id;
    this.name = otherCompany.name;
    this.countries = otherCompany.countries;
    this.type = otherCompany.type;
    this.telephones = otherCompany.telephones;
    this.parentGroup = otherCompany.parentGroup;
    this.email = otherCompany.email;
    this.address = otherCompany.address;
    if (!isNil(otherCompany.parentGroup))
      this.parentGroupType = (
        otherCompany.parentGroup.type[0].toUpperCase() + otherCompany.parentGroup.type.slice(1).toLowerCase()
      ).replace('_', ' ');
    otherCompany.countries.map((country) => this.countryNames.push(country.name));
  }
}
