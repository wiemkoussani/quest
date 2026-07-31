export class IPAddressRestrictionConfiguration {
  id: number;
  strategy: any;
  selectedAddress: string[];

  constructor() {
    this.selectedAddress = [];
  }
}
