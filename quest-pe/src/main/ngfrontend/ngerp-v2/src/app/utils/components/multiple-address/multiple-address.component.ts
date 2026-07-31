import { I } from '@angular/cdk/keycodes';
import { Component, Input, OnInit } from '@angular/core';
import { LARGE } from 'utils-lib';
import { Address } from 'models-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { initializeConfiguration } from '../../config/app-initializer';
import { SearchService } from '../../services/search.service';
import { OtherAddressesComponent } from '../other-addresses/other-addresses.component';
import { WindowConfigService, WindowService, INTRO_CONFIG_FUNDRAISING, INTRO_CONFIG_CONTACT } from 'window-lib';
import { REVISIONS_LIST_CONFIG } from '../../config/audits.config';

@Component({
  selector: 'app-multiple-address',
  templateUrl: './multiple-address.component.html',
  styleUrls: ['./multiple-address.component.css'],
})
export class MultipleAddressComponent implements OnInit {
  @Input() data: any;

  address: Address = new Address();
  currentUserAddress: any[] = [];
  addresses: Address[] = [];

  addressTypes: any[] = [];
  countriesName: any[] = [];
  otherAddresses: any;
  otherAddressesExist: boolean;

  constructor(
    private contactService: ContactService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.getParameters();
    this.initializeAddress();
  }

  initializeAddress() {
    this.currentUserAddress = this.data.currentUserAddress;
    if (this.currentUserAddress.length > 0) this.address = this.currentUserAddress[0];
    this.addresses = this.currentUserAddress;
  }
  getParameters() {
    this.contactService.getContactParameters().subscribe((res) => {
      this.addressTypes = res['addressTypes'];
      res['regions'].forEach((region) => {        
        if (region.active) {
          if (region.subRegions.length != 0) {
            region.subRegions.forEach((subRegion) => {
              if (subRegion.active) {
                if (subRegion.countries.length != 0) {
                  subRegion.countries.forEach((country) => {
                    if (country.active) {
                      this.countriesName.push(country);
                    }
                  });
                }
              }
            });
          }
        } 
      });      
      let sortedCountriesNames = this.sortByPropertyName(this.countriesName, 'name');
      this.countriesName = sortedCountriesNames;
    });
  }
  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.localeCompare(bValue);
      }

      return 0;
    });
  }
  addOtherAddresses() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addAddress;
    let otherAddresses = [];

    for (const address of this.currentUserAddress) {
      if (address != this.address) otherAddresses.push(address);
    }

    let data = {
      otherAddresses,
      readOnly: this.data.readOnly,
    };
    let window: any;
    this.windowService
      .openWindow(OtherAddressesComponent, data, this.windowConfigService.createConfig(windowConf, 'Other Details'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.addresses = [];
          this.otherAddresses = res.addresses;
          this.currentUserAddress = this.otherAddresses;
          if (res.addresses[0] != undefined && this.address.address == undefined) this.address = res.addresses[0];
          this.otherAddressesExist = true;
          this.addresses.push(this.address);
          this.otherAddresses.map((addr) => this.addresses.push(addr));

          window.close();
        });
      });
  }

  getOtherAddressesCount() {
    if (this.currentUserAddress.length > 1) {
      return this.currentUserAddress.length - 1;
    }
    return 0;
  }
}
