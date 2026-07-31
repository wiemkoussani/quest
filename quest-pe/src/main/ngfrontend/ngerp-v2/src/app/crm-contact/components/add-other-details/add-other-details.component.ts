import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Address, Parameter } from 'models-lib';
import { ContactService } from '../../services/contact.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-add-other-details',
  templateUrl: './add-other-details.component.html',
  styleUrls: ['./add-other-details.component.css'],
})
export class AddOtherDetailsComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  address: Address = new Address();
  phone: Phone = new Phone();
  email: Email = new Email();
  originalEmail: string = null;
  emailTypes: any[] = [];
  phoneTypes: any[] = [];
  addressTypes: any[] = [];
  countryName = '';
  countriesName: any[] = [];
  alreadyExists: boolean = false;
  constructor(
    private contactService: ContactService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.getParameters();
    if (this.data.info == null) {
      this.address = new Address();
      this.phone = new Phone();
      this.email = new Email();
    } else {
      if (this.data.label == 'Address') {
        this.address = this.data.info;
        if (this.address.country != undefined) this.countryName = this.address.country.name;
      } else if (this.data.label == 'Phone') {
        this.phone = this.data.info;
      } else {
        this.email = this.data.info;
        this.originalEmail = this.email.value;
      }
    }
  }
  validSaveInfo() {
    if (this.data.label == 'Address') return !isNil(this.address.address);
    if (this.data.label == 'Phone') return !isNil(this.phone.value);
    if (this.data.label == 'Email') return !isNil(this.email.value);
  }
  saveInfo(email: any, address: any, phone: any) {
    if (!this.validSaveInfo()) {
      return;
    }
    if (this.alreadyExists == false) {
      if (phone.value != undefined) {
        this.data.info = phone;
      } else if (email.value != undefined) {
        this.data.info = new Email();
        if (email.id != undefined) this.data.info.id = email.id;
        if (email.type != undefined) this.data.info.type = email.type;
        else this.data.info.type = null;
        this.data.info.value = email.value;
      } else if (address.address != '') {
        this.data.info = new Address();
        if (address.id != undefined) this.data.info.id = address.id;
        if (address.address != undefined) this.data.info.address = address.address;
        else this.data.info.address = null;
        if (address.city != undefined) this.data.info.city = address.city;
        else this.data.info.city = null;
        if (address.country != undefined) this.data.info.country = address.country;
        else this.data.info.country = null;
        if (address.state != undefined) this.data.info.state = address.state;
        else this.data.info.state = null;
        if (address.zip != undefined) this.data.info.zip = address.zip;
        else this.data.info.zip = null;
        if (address.type != undefined) this.data.info.type = address.type;
        else this.data.info.type = null;
      }
      this.dataChangeEvent.emit(this.data);
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  getParameters() {
    this.contactService.getContactParameters().subscribe((res) => {
      this.emailTypes = res['emailTypes'];
      this.phoneTypes = res['phoneTypes'];
      this.addressTypes = res['addressTypes'];
    });
    this.contactService.getCountries().subscribe((res) => {
      for (let i = 0; i < res.length; i++) {
        this.countriesName.push(res[i]);
      }
    });
  }
  validateEmail() {
    if (this.originalEmail != null && this.originalEmail === this.email.value) {
      this.alreadyExists = false;
      return;
    }

    if (this.email.value != null) {
      if (this.email.value.length > 0) {
        this.contactService.testMailValidation(this.email.value).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
      }
    }
  }
}

export class Phone {
  type: Parameter;
  value: string;

  Constructor() {}
}

export class Email {
  type: Parameter;
  value: string;

  Constructor() {}
}
