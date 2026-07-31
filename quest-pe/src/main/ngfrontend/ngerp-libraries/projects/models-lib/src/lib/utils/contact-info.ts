import { Parameter } from './parameter';
export class ContactInfo {
  id: number;
  value: string;
  exclusive: boolean;
  main: boolean;
  type: Parameter;
  infoType: string;

  constructor(infoType?: string, value?: string) {
    this.value = value;
    this.infoType = infoType;
  }
}
