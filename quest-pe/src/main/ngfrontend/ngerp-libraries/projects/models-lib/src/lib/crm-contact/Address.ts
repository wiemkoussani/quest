import { Parameter } from '../utils/parameter';
import { Location } from '../utils/location';
import { Contact } from './Contact';

export class Address {
  id: number;
  address: string;
  type: Parameter;
  city: string;
  country: Location;
  state: string;
  zip: string;
  contact: Contact;
  governorate: any;
  delegation: any;

  constructor() {
    /*this.address = "";
        this.type = new Parameter();
        this.city = "";
        this.country = new Location();
        this.state = "";
        this.zipCode = 0;*/
  }
}
