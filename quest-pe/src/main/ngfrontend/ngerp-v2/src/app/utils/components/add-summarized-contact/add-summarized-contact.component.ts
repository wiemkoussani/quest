import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MailComponent } from 'src/app/utils/components/mail/mail.component';
import { AddCompanyComponent } from 'src/app/utils/components/add-company/add-company.component';
import { InvestorsService } from '../../../investors/services/investors.service';
import { Address, Investor, Location, NotificationStatusEnum, ContactInfo } from 'models-lib';
import { Contact } from '../../../investors/models/Contact';
import { isNil } from 'lodash';
import { ADD_COMPANY_CONFIG } from '../add-company/company.config';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_COMPANY } from 'window-lib';
import { noop } from 'rxjs';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { CustomSearchEntityEnum } from 'utils-lib';
import { GlobalMessageService } from '../../services/global-message.service';
import { NotificationService } from '../../services/notification.service';

@Component({
  selector: 'add-summarized-contact',
  templateUrl: 'add-summarized-contact.component.html',
  styleUrls: ['add-summarized-contact.component.css'],
})
export class AddSummarizedContactComponent implements OnInit {
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() error: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  data: any;

  investor: Investor;
  newContact: Contact = new Contact();
  contact: any;
  selectedEmployer: any;
  filteredEmployers: any[] = [''];
  emailComponent: MailComponent;
  showJobTitle: boolean;
  isFakeContact: boolean = false;
  addCompanyComponent: AddCompanyComponent = new AddCompanyComponent();
  submitted = false;
  componentName: any;
  isDuplicatedFullName: any;
  email: string;
  alreadyExists: boolean;
  emailRegex = /^[a-z0-9._%+-À-ÖØ-öø-ÿ]+@[a-z0-9.-À-ÖØ-öø-ÿ]+\.[a-z]{2,}$/i;
  isEmailValid: boolean = true;
  contactCategory: any;
  searchEntitiesForCompany: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY];
  searchEntitiesForContactOwner: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private contactService: ContactService,
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private notificationService: NotificationService,
    private investorsService?: InvestorsService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private windowService?: WindowService,
    private windowConfigService?: WindowConfigService,
    private featureToggleService?: FeatureToggleService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  phone: string;
  country: Location;

  countriesName: any[] = [];

  ngOnInit(): void {
    this.initEmployedByParam();
    this.getContactOwner();
    this.getCountriesParameters();
  }

  initEmployedByParam() {
    if (this.data?.employedBy) {
      this.newContact.employedBy = this.data.employedBy;
    }
  }

  getContactOwner() {
    let currentUser = this.notificationService.user;
    currentUser.name = `${currentUser.firstName} ${currentUser.lastName}`;
    this.newContact.contactOwner = [currentUser];
  }

  filter(event) {
    this.investorsService.searchEmployers(event.query.toLowerCase()).subscribe((res) => {
      this.filteredEmployers = [];
      res.map((e) => {
        let entry: any = {};
        entry.displayName = e.name;
        entry.original = e;
        this.filteredEmployers.push(entry);
      });
    });
  }

  validateEmail() {
    if (this.newContact.mainMail != null && this.newContact.mainMail.length > 0) {
      this.validateEmailRegex(this.newContact.mainMail);
      this.contactService.testMailValidation(this.newContact.mainMail).subscribe((res) => {
        this.alreadyExists = res.alreadyExists;
      });
    }
  }

  validateEmailRegex(email: string) {
    this.isEmailValid = this.emailRegex.test(email);
  }

  addCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((companyWindow) => {
        companyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry.displayName = company.name;
          entry.original = {};
          entry.original.id = company.id;
          entry.original.name = company.name;
          entry.original.type = 'COMPANY';
          entry.original.category = 'OTHER';
          this.selectedEmployer = entry;
        });
      });
  }

  validSave(): boolean {
    return (
      this.newContact.firstName != null && this.newContact.lastName != null && !this.alreadyExists && this.isEmailValid
    );
  }

  onSubmit(invalidForm: boolean) {
    this.submitted = true;
    this.validateEmail();
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    // if (this.selectedEmployer != null && this.selectedEmployer.original != null) {
    //     this.newContact.employedBy = this.selectedEmployer.original;
    // } else {
    //     this.newContact.employedBy = null;
    // }
    if (!isNil(this.contactCategory)) {
      this.newContact.category = this.contactCategory.category;
    }
    this.newContact.infos.push(this.setContactInfo('EMAIL'));
    if (this.phone !== null) {
      this.newContact.infos.push(this.setContactInfo('PHONE'));
    }
    this.setCountry();
    this.investorsService.addContact(this.newContact).subscribe(
      (contact) => {
        let displayedContact: any = { id: contact.id, employee: this.newContact.employedBy, ...this.newContact };
        !this.isFakeContact
          ? (displayedContact.type = this.newContact.employedBy != null ? this.newContact.employedBy.status : null)
          : noop();
        if (!isNil(displayedContact.employee) && displayedContact.employee.investorEntity?.name) {
          displayedContact.employee.name = displayedContact.employee.institutionName;
        }
        this.dataChangeEvent.emit(displayedContact);
        this.closeEvent.emit();
      },
      (error1) => {
        this.error.emit('error');
      },
    );
  }
  firstNameChanged(event) {
    !isNil(this.newContact.lastName) && this.newContact.lastName.length > 0
      ? this.validateFullNameExistence()
      : noop();
  }

  lastNameChanged(event) {
    !isNil(this.newContact.firstName) && this.newContact.firstName.length > 0
      ? this.validateFullNameExistence()
      : noop();
  }
  validateFullNameExistence() {
    let fullName = { firstName: this.newContact.firstName, lastName: this.newContact.lastName };
    this.contactService.checkContactFullNameExistence(fullName).subscribe((res) => {
      this.isDuplicatedFullName = res.exist;
      if (this.isDuplicatedFullName) {
        let contactOwners = '';
        res.contactOwners.map((owner) => (contactOwners = contactOwners.concat(`${owner.name},`)));
        contactOwners.length > 0 ? (contactOwners = contactOwners.slice(0, contactOwners.length - 1)) : noop;
        this.confirmationDialogService.displayAlertModal(
          `This contact is already exist!${res.contactOwners.length > 0 ? ` Created by:${contactOwners}` : ''}`,
        );
      }
    });
  }

  setContactInfo(infoType: string) {
    let contactInfo = new ContactInfo();
    if (infoType === 'PHONE') {
      contactInfo.value = this.phone;
    } else if (infoType === 'EMAIL') {
      contactInfo.value = this.newContact.mainMail;
    }
    contactInfo.infoType = infoType;
    contactInfo.main = true;
    return contactInfo;
  }

  getCountriesParameters() {
    this.contactService.getContactParameters().subscribe((res) => {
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
      this.countriesName.sort((a, b) => a.name.localeCompare(b.name));
    });
  }

  setCountry() {
    if (this.country !== null) {
      let address = new Address();
      address.country = this.country;
      this.newContact.addresses = [address];
    }
  }

  onUnselectContactOwner(event?: any) {
    this.contact.contactOwner.splice(this.contact.contactOwner.indexOf(event), 0);
  }
}
