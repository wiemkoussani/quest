import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';

import { MailComponent } from '../../../utils/components/mail/mail.component';
import {
  Address,
  Contact,
  ContactInfo,
  CustomForm,
  CustomFormVisibilityMap,
  CustomTabView,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  SubModuleScopeEnum,
} from 'models-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ContactActivitesComponent } from '../../../crm-activity/components/contact-activites/contact-activites.component';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';

import {
  ConfirmationDialogService,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_MEDIA,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { Observable } from 'rxjs';
import { UploadService } from 'src/app/utils/services/upload.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SendEmailComponent } from '../send-email/send-email.component';
import { AuditComponent, LARGE, SMALL, ImgUtilsService } from 'utils-lib';
import { UsersService } from 'src/app/user-management/services/users.services';
import { FundProfileService } from 'src/app/fund/services/fund-profile.service';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { DocumentsService } from '../../../documents/services/documents.service';
import { OtherPhonesComponent } from '../other-phones/other-phones.component';
import { OtherEmailsComponent } from '../other-emails/other-emails.component';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { StaticCategory } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/crm-contact/StaticCategory';
import { CustomFormVisibilityService } from 'src/app/custom-form/services/custom-form-visiblity.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CustomInputComponent } from 'international-phone-number-input-wgh';
import { OtherAddressesComponent } from '../other-addresses/other-addresses.component';

@Component({
  selector: 'app-contact-other-details',
  templateUrl: './contact-other-details.component.html',
  styleUrls: ['./contact-other-details.component.css'],
})
export class ContactOtherDetailsComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  contact: Contact = new Contact();
  emailComponent: MailComponent;
  activitiesComponent: ContactActivitesComponent;
  submitted = false;
  linkedTo: any[];
  showLinkedInSection: boolean;
  linkedInLink: string;

  componentName: any;
  emailTypes: any[] = [];
  phoneTypes: any[] = [];
  addressTypes: any[] = [];
  currentContactEmail: ContactInfo[] = [];
  currentContactPhone: ContactInfo[] = [];
  otherEmails: ContactInfo[] = [];
  otherAddresses = [];
  otherPhones: ContactInfo[] = [];
  currentUserAddress: any[] = [];
  countriesName: any[] = [];
  mainEmail: ContactInfo = new ContactInfo('EMAIL', '');
  mainPhone: ContactInfo = new ContactInfo('PHONE', '');
  emailsToSave: ContactInfo[] = [];
  phonesToSave: ContactInfo[] = [];
  address: Address = new Address();
  addressesToSave: any[] = [];
  alreadyExists: Boolean = false;
  validCustomFields: boolean = true;
  otherPhonesExist: boolean = false;
  otherEmailsExist: boolean = false;
  otherAddressesExist: boolean = false;
  emailRegex = /^[a-z0-9._%+-À-ÖØ-öø-ÿ]+@[a-z0-9.-À-ÖØ-öø-ÿ]+\.[a-z]{2,}$/i;
  isEmailValid: boolean = true;
  deletedPhones: number[] = [];
  deletedEmails: number[] = [];
  originalMainEmail: string = null;

  showEmail: boolean = true;
  showPhones: boolean = true;

  customForm: CustomForm;

  linksAndCategories: StaticCategory[] = [];
  customFormVisibilityMap: CustomFormVisibilityMap = new CustomFormVisibilityMap();
  emailTitle: any;
  phoneTitle: any;
  detailsTitle: any;
  addInstagramLink: boolean = false;
  instagramLink: string;
  customTabView: CustomTabView;
  @ViewChild('phoneInput', { static: false }) phoneInput!: CustomInputComponent;

  constructor(
    private usersService: UsersService,
    private translateService: TranslateService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private contactService: ContactService,
    private moduleLoadService: ModuleLoadService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    private uploadService: UploadService,
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private confirmationDialogService: ConfirmationDialogService,
    private fundService: FundProfileService,
    private formBuilderService: FormBuilderService,
    private documentService: DocumentsService,
    private notificationService: NotificationService,
    public permissionService: PermissionService,
    private imgUtilsService: ImgUtilsService,
    private customFormVisibilityService: CustomFormVisibilityService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });

    this.translateService.get('OTHER_EMAILS').subscribe((res) => {
      this.emailTitle = res;
    });
    this.translateService.get('OTHER_PHONES').subscribe((res) => {
      this.phoneTitle = res;
    });
    this.translateService.get('OTHER_ADDRESSES').subscribe((res) => {
      this.detailsTitle = res;
    });
  }
  processData(data: any[]) {
    const grouped = new Map();

    // Group by value
    data.forEach((item) => {
      if (!grouped.has(item.value)) {
        grouped.set(item.value, []);
      }
      grouped.get(item.value).push(item);
    });

    const result = [];
    // Process each value group
    grouped.forEach((items, value) => {
      const allSubcategories = new Map();

      // Aggregate all subcategories and decide dynamic status
      items.forEach((item) => {
        item.subCategories.forEach((subCategory) => {
          if (!allSubcategories.has(subCategory.value) || subCategory.dynamic) {
            allSubcategories.set(subCategory.value, subCategory.dynamic);
          }
        });
      });

      // Construct the new item
      const newItem = {
        value,
        subCategories: Array.from(allSubcategories).map(([value, dynamic]) => ({
          value,
          dynamic,
        })),
        dynamic: Array.from(allSubcategories.values()).some((dyn) => dyn === true),
      };

      result.push(newItem);
    });

    return result;
  }
  async ngOnInit() {
    this.initializeCustomFields();

    let operations = await this.permissionService.getCurrentOperations().toPromise();
    this.showEmail = operations.filter((role) => role.operation == 'showPrivateEmail').length > 0;
    this.showPhones = operations.filter((role) => role.operation == 'showPrivatePhone').length > 0;
    if (this.data.id != null) {
      this.getContactById(this.data.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.contact = res;
          this.constructNameFields(this.contact);
          this.linksAndCategories = this.processData([...this.contact.categories]);
          this.setMainInfos(this.contact);
          this.setCurentContactInfo(this.contact);

          this.getLinkedToValue();
        });
    } else {
      let currentUser = this.notificationService.user;
      currentUser.name = `${currentUser.firstName} ${currentUser.lastName}`;
      this.contact.contactOwner = [currentUser];
    }
    this.contactService.getContactParameters().subscribe((res) => {
      this.linkedTo = res['linkedTo'];
      this.emailTypes = res['emailTypes'];
      this.phoneTypes = res['phoneTypes'];
      this.addressTypes = res['addressTypes'];
      // this.nationalities = res["nationalities"]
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
  initializeCustomFields() {
    if (this.customTabView.id != null) {
      this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.getContactId()).subscribe(
        (customForm: CustomForm) => {
          this.customForm = customForm;
        },
        (err) => {
          this.customForm = {
            id: null,
            entityScope: null,
            fieldSets: [],
          };
        },
      );
    }
  }

  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactById(id);
    }
    return this.contactService.getContactByIdAtSpecificRevision(id, revisionId);
  }

  validSave(): boolean {
    return !this.alreadyExists && this.isEmailValid && this.validCustomFields;
  }

  validatePhoneNumber(mainphone) {
    this.phoneInput.getPhoneOnly();
    console.log(this.phoneInput.phoneNumberOnly);
    if (
      isNil(this.phoneInput.phoneNumberOnly) ||
      this.phoneInput?.phoneNumberInput?.nativeElement?.value.trim() == ''
    ) {
      this.mainPhone.value = null;
    }
  }
  saveContact() {
    this.emailsToSave = [];
    this.addressesToSave = [];
    this.phonesToSave = [];
    this.submitted = true;
    this.validateEmail(this.mainEmail.value);
    this.validatePhoneNumber(this.mainPhone.value);

    if (!this.validSave()) {
      return;
    }

    if (this.mainEmail.value != '' && this.mainEmail.value) {
      this.mainEmail.main = true;
      this.emailsToSave.push(this.mainEmail);
    }
    if (this.mainPhone.value != '' && this.mainPhone.value) {
      this.mainPhone.main = true;
      this.phonesToSave.push(this.mainPhone);
    }
    if (
      (this.address.address != '' && this.address.address != undefined) ||
      this.address.type != undefined ||
      this.address.country != undefined ||
      (this.address.state != undefined && this.address.state != '') ||
      (this.address.city != undefined && this.address.city != '')
    )
      this.addressesToSave.push(this.address);
    if (this.otherPhonesExist) {
      for (const otherPhone of this.otherPhones) {
        otherPhone.infoType = 'PHONE';
        this.phonesToSave.push(otherPhone);
      }
    } else if (this.currentContactPhone.length > 0) {
      for (const currentPhones of this.currentContactPhone) {
        if (this.mainPhone.id != currentPhones.id) {
          this.phonesToSave.push(currentPhones);
        }
      }
    }
    if (this.otherEmailsExist) {
      for (const otherEmail of this.otherEmails) {
        if (this.mainEmail.id != otherEmail.id) {
          otherEmail.infoType = 'EMAIL';
          this.emailsToSave.push(otherEmail);
        }
      }
    } else if (this.currentContactEmail.length > 0) {
      for (const currentEmails of this.currentContactEmail) {
        if (this.mainEmail.id != currentEmails.id) {
          this.emailsToSave.push(currentEmails);
        }
      }
    }
    if (this.otherAddressesExist) {
      for (const otherAddress of this.otherAddresses) {
        if (otherAddress != this.address) this.addressesToSave.push(otherAddress);
      }
    } else if (this.currentUserAddress.length > 0) {
      for (const currentAddress of this.currentUserAddress) {
        if (this.address.id != currentAddress.id) {
          this.addressesToSave.push(currentAddress);
        }
      }
    }
    if (this.mainEmail.value == '' && this.getMainEmail(this.contact) != null) {
      this.contact.deletedInfos.push(this.getMainEmail(this.contact).id);
      if (this.emailsToSave.length > 0) {
        this.emailsToSave[0].main = true;
      }
    }
    if (this.mainPhone.value == '' && this.getMainPhone(this.contact) != null) {
      this.contact.deletedInfos.push(this.getMainPhone(this.contact).id);
      if (this.phonesToSave.length > 0) {
        this.phonesToSave[0].main = true;
      }
    }
    this.contact.infos = [...this.phonesToSave, ...this.emailsToSave];

    this.contact.addresses = this.addressesToSave;
    if (this.deletedEmails != undefined) {
      this.deletedEmails.forEach((deletedEmail) => {
        this.contact.deletedInfos.push(deletedEmail);
      });
    }
    if (this.deletedPhones != undefined) {
      this.deletedPhones.forEach((deletedPhone) => {
        this.contact.deletedInfos.push(deletedPhone);
      });
    }

    if (this.contact.id == null) {
      this.contact.category = 'OTHER';
    }
    this.contact.categories = [];
    this.contactService.saveContact(this.contact).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.CONTACT,
        );
        if (this.data != null && this.data.closeable == true) {
          this.closeWindow();
        }
        this.contact.id = res.id;
        this.dataChangeEvent.emit(res);
        this.closeWindow();
      },
      (error) => {
        if (error.status == 400)
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Mail already exist',
          );
      },
    );
  }

  async setMainInfos(contact: any) {
    this.getMainEmail(contact);
    this.getMainPhone(contact);
  }

  async setCurentContactInfo(contact: any) {
    for (const info of contact.infos) {
      if (info.infoType == 'EMAIL') this.currentContactEmail.push(info);
    }
    for (const info of contact.infos) {
      if (info.infoType == 'PHONE') this.currentContactPhone.push(info);
    }
    let addr: any = contact.addresses;
    if (addr.length > 0) this.address = addr[0];
    else this.address = new Address();
    this.currentUserAddress = addr;
  }

  getLinkedToValue() {
    this.contact.linkedTo = [];
    this.fundService
      .getFundsByUserFundTeamBelong(this.contact.contactOwner.map((owner) => owner.id))
      .subscribe((res) => {
        this.contact.linkedTo = res;
      });
  }

  closeWindow() {
    this.closeEvent.emit('close');
  }

  clearItem(field: string) {
    if (field == 'EmployedBy') {
      this.contact.employedBy = null;
    }
  }

  sendEmails() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.sendEmail;

    this.windowService
      .openWindowDeprecated(
        SendEmailComponent,
        this.contact,
        this.windowConfigService.createConfig(windowConf, this.componentName.SEND_EMAIL),
      )
      .then((inst) => {
        inst.onDataChange.subscribe(() => {});
      });
  }

  cancel() {
    this.closeEvent.emit();
  }

  addActivity() {
    this.activitiesComponent.addActivity();
  }

  constructNameFields(contact) {
    contact.activities.map((activity) => {
      activity.externalParticipants.map((user) => {
        user.name = `${user.firstName} ${user.lastName}`;
      });
      activity.internalParticipants.map((user) => {
        user.name = `${user.firstName} ${user.lastName}`;
      });
    });
    contact.deletedInfos = [];
  }

  validateEmail(event) {
    this.mainEmail.value = event;
    if (this.originalMainEmail != null && this.originalMainEmail === this.mainEmail.value) {
      this.alreadyExists = false;
      this.validateEmailRegex(this.mainEmail.value);
      return;
    }
    if (this.mainEmail.value != null) {
      if (this.mainEmail.value.length > 0) {
        this.contactService.testMailValidation(this.mainEmail.value).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
        this.validateEmailRegex(this.mainEmail.value);
      } else {
        this.isEmailValid = true;
      }
    }
  }

  validateEmailRegex(email: string) {
    this.isEmailValid = this.emailRegex.test(email);
  }

  getMainEmail(contact: Contact): any {
    let mainEmail;
    for (let info of contact.infos) {
      if (info.infoType === 'EMAIL' && info.main === true) {
        mainEmail = info;
        this.originalMainEmail = mainEmail.value;
        this.mainEmail = info;
      }
    }
    return mainEmail;
  }
  getMainPhone(contact: Contact): any {
    let mainPhone;
    for (let info of contact.infos) {
      if (info.infoType === 'PHONE' && info.main === true) {
        mainPhone = info;
        this.mainPhone = info;
      }
    }
    return mainPhone;
  }
  addOtherEmails() {
    let data = {
      otherEmails: this.currentContactEmail.slice(1),
      contact: this.contact,
      readOnly: this.data.readOnly,
      emailTypes: this.emailTypes,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      entity: 'other',
      field: 'other',
    };

    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addEmail;
    let window: any;
    this.windowService
      .openWindow(OtherEmailsComponent, data, this.windowConfigService.createConfig(windowConf, this.emailTitle.TITLE))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          //when there is no main mail initially, extract the 1st mail as the main mail
          if (this.mainEmail.value === '' && res.emails.length > 0) {
            this.mainEmail.id = res.emails[0].id;
            this.mainEmail.value = res.emails[0].value;
            this.mainEmail.type = res.emails[0].type;
            this.otherEmails = res.emails.slice(1);
            this.currentContactEmail = res.emails;
          } else {
            this.otherEmails = res.emails;
            this.currentContactEmail = [];
            this.currentContactEmail.unshift(this.mainEmail, ...this.otherEmails);
          }

          this.deletedEmails = res.deletedEmails;
          this.otherEmailsExist = true;
          window.close();
        });
      });
  }

  addOtherPhones() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addPhone;

    let data = {
      otherPhones: this.currentContactPhone.slice(1),
      contact: this.contact,
      readOnly: this.data.readOnly,
      phoneTypes: this.phoneTypes,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      entity: 'other',
      field: 'other',
    };
    let window: any;
    this.windowService
      .openWindow(OtherPhonesComponent, data, this.windowConfigService.createConfig(windowConf, this.phoneTitle.TITLE))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          if (this.mainPhone.value === '') {
            this.mainPhone.value = res.phones[0].value;
            this.mainPhone.id = res.phones[0].id;
            this.mainPhone.type = res.phones[0].type;
            this.otherPhones = res.phones.slice(1);
            this.currentContactPhone = res.phones;
          } else {
            this.otherPhones = res.phones;
            this.currentContactPhone = [];
            this.currentContactPhone.unshift(this.mainPhone, ...this.otherPhones);
          }

          this.deletedPhones = res.deletedPhones;
          this.otherPhonesExist = true;
          window.close();
        });
      });
  }

  addOtherAddresses() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addAddress;
    let data = {
      otherAddresses: this.currentUserAddress.slice(1),
      contact: this.contact,
      readOnly: this.data?.readOnly,
      addressTypes: this.addressTypes,
      countriesName: this.countriesName,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      entity: 'other',
      field: 'other',
    };
    let window: any;
    this.windowService
      .openWindow(
        OtherAddressesComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.detailsTitle.TITLE),
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          if (res.addresses[0] != undefined && this.address.address == undefined) {
            this.address = res.addresses[0];
            this.otherAddresses = res.addresses.slice(1);
            this.currentUserAddress = res.addresses;
          } else {
            this.otherAddresses = res.addresses;
            this.currentUserAddress = [];
            this.currentUserAddress.unshift(this.address, ...this.otherAddresses);
          }

          this.otherAddressesExist = true;
          window.close();
        });
      });
  }
  getContactId(): number | null {
    return this.data != null ? this.data.id : null;
  }

  isPromoter() {
    if (this.contact?.jobTitle !== null) {
      return this.contact?.jobTitle?.value === 'Promoteur';
    }
    return false;
  }
  updateVisibilityMap() {
    let contact = new Contact();
    contact.submittedForm = this.contact.submittedForm;
    contact.employedBy = this.contact.employedBy;

    contact.categories = [];
    this.linksAndCategories.forEach((elem) => {
      const category: StaticCategory = new StaticCategory();
      category.id = null;
      category.dynamic = elem.dynamic;
      category.value = elem.value;
      category.subCategories = elem.subCategories;
      if (category.subCategories.length > 0) {
        contact.categories.push(category);
      }
    });

    this.customFormVisibilityService.getUpdatedCustomFormVisibilityMapBuCustomTabViewId(
      this.customTabView.id,
      contact,
      (res) => (this.customFormVisibilityMap = res),
    );
  }

  showLinkSection(linkType: 'instagram' | 'linkedin') {
    if (linkType === 'instagram') {
      this.addInstagramLink = true;
      this.instagramLink = this.contact.instagramLink ?? '';
    } else if (linkType === 'linkedin') {
      this.showLinkedInSection = true;
      this.linkedInLink = this.contact.linkedInLink ?? '';
    }
  }

  saveLink(linkType: 'instagram' | 'linkedin') {
    const linkValue = linkType === 'instagram' ? this.instagramLink : this.linkedInLink;
    const updatedLink =
      linkValue.length !== 0
        ? linkValue.startsWith('http://') || linkValue.startsWith('https://')
          ? linkValue
          : `http://${linkValue}`
        : null;

    if (linkType === 'instagram') {
      this.contact.instagramLink = updatedLink;
      this.addInstagramLink = false;
    } else if (linkType === 'linkedin') {
      this.contact.linkedInLink = updatedLink;
      this.showLinkedInSection = false;
    }
  }

  getContactOtherEmailsCount() {
    if (this.currentContactEmail.length > 1) {
      return this.currentContactEmail.length - 1;
    }
    return 0;
  }

  getContactOtherPhonesCount() {
    if (this.currentContactPhone.length > 1) {
      return this.currentContactPhone.length - 1;
    }
    return 0;
  }

  getContactOtherAddressesCount() {
    if (this.currentUserAddress.length > 1) {
      return this.currentUserAddress.length - 1;
    }
    return 0;
  }
}
