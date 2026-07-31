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
  ViewContainerRef,
} from '@angular/core';

import { MailComponent } from '../../../utils/components/mail/mail.component';
import { AddSummarizedContactComponent } from '../../../utils/components/add-summarized-contact/add-summarized-contact.component';
import {
  Address,
  AfricinvestEntity,
  Contact,
  ContactInfo,
  CustomForm,
  CustomFormVisibilityMap,
  Document,
  SubModuleScopeEnum,
  WindowDisplayConfiguration,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ContactActivitesComponent } from '../../../crm-activity/components/contact-activites/contact-activites.component';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';

import {
  ConfirmationDialogService,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_MEDIA,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../utils/components/add-summarized-contact/summarized-contact.config';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { Table } from 'primeng/table';
import { noop, Observable } from 'rxjs';
import { UploadService } from 'src/app/utils/services/upload.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SendEmailComponent } from '../send-email/send-email.component';
import { AuditComponent, LARGE, SearchableEntityEnum, SMALL, ImgUtilsService } from 'utils-lib';
import { UsersService } from 'src/app/user-management/services/users.services';
import { FundProfileService } from 'src/app/fund/services/fund-profile.service';
import { AutoComplete } from 'primeng/autocomplete';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { DocumentsService } from '../../../documents/services/documents.service';
import { OtherPhonesComponent } from '../other-phones/other-phones.component';
import { OtherEmailsComponent } from '../other-emails/other-emails.component';
import { OtherAddressesComponent } from '../other-addresses/other-addresses.component';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { AddContactCategoryComponent } from '../add-contact-category/add-contact-category.component';
import { StaticCategory } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/crm-contact/StaticCategory';
import { CustomFormVisibilityService } from 'src/app/custom-form/services/custom-form-visiblity.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CONTACTS_CATEGORY_CONFIG } from '../../../contacts/contacts-config';

@Component({
  selector: 'app-add-contact',
  templateUrl: './add-contact.component.html',
  styleUrls: ['./add-contact.component.css'],
  providers: [CustomFormVisibilityService],
})
export class AddContactComponent extends AuditComponent implements OnInit {
  @ViewChild('rt', { static: false }) table: Table;
  @ViewChild('email', { read: ViewContainerRef, static: true })
  emailContainerRef: ViewContainerRef;
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  windowDisplayConfig: WindowDisplayConfiguration;
  contact: Contact = new Contact();
  emailComponent: MailComponent;
  activitiesComponent: ContactActivitesComponent;
  submitted = false;
  filterWord: string;
  linkedTo: any[];
  infoDetails: any;
  profilePics: any[] = [];
  imageToShow: string | ArrayBuffer;
  pictureMode: boolean = true;
  businessCardPicture: string | ArrayBuffer;
  profilePicture: string | ArrayBuffer;
  businessCardDoc: Document;
  profilePictureDoc: Document;
  showLinkedInSection: boolean;
  contactCategories: string[] = [];
  linkedInLink: string;
  isDuplicatedFullName: any;
  componentName: any;
  currentUser: AfricinvestEntity;
  searchEntitiesForContactOwner: SearchableEntityEnum[] = [SearchableEntityEnum.USER];
  searchEntitiesForContactUser: SearchableEntityEnum[] = [SearchableEntityEnum.USER, SearchableEntityEnum.CONTACT];
  searchEntitiesForCompany: SearchableEntityEnum[] = [SearchableEntityEnum.COMPANY];

  tag: string;
  tagParam: TagParameters = new TagParameters();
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
  jobTitlesValue: any[] = [];
  nationalities: any[] = [];
  mainEmail: ContactInfo = new ContactInfo('EMAIL', '');
  mainPhone: ContactInfo = new ContactInfo('PHONE', '');
  emailsToSave: ContactInfo[] = [];
  phonesToSave: ContactInfo[] = [];
  address: Address = new Address();
  addressesToSave: any[] = [];
  officesInCharge: any[] = [];
  contactInfo: Contact;
  addedTags: number;
  alreadyExists: Boolean = false;
  validCustomFields: boolean = true;
  isOtherJob: boolean = false;
  otherPhonesExist: boolean = false;
  otherEmailsExist: boolean = false;
  otherAddressesExist: boolean = false;
  emailRegex = /^[a-z0-9._%+-À-ÖØ-öø-ÿ]+@[a-z0-9.-À-ÖØ-öø-ÿ]+\.[a-z]{2,4}$/i;
  isEmailValid: boolean = true;
  deletedPhones: number[] = [];
  deletedEmails: number[] = [];
  originalFullName: any = null;
  originalMainEmail: string = null;

  showEmail: boolean = true;
  showPhones: boolean = true;

  customForm: CustomForm;
  linksAndCategories: StaticCategory[] = [];
  customFormVisibilityMap: CustomFormVisibilityMap = new CustomFormVisibilityMap();
  emailTitle: any;
  phoneTitle: any;
  detailsTitle: any;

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
    this.windowDisplayConfig = new WindowDisplayConfiguration();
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
          this.createEmailComponent(this.contact);
          this.linksAndCategories = this.processData([...this.contact.categories]);

          this.originalFullName = {
            firstName: this.contact.firstName.toLowerCase(),
            lastName: this.contact.lastName.toLowerCase(),
          };
          this.setMainInfos(this.contact);
          this.setCurentContactInfo(this.contact);
          this.setProfilePicture(this.contact);

          this.infoDetails = {
            hasPrivate: this.contact.hasPrivatePhone,
            hasMain: this.contact.hasMainPhone,
            contactId: this.contact.id,
          };
          this.getPictureOrCard();
          if (this.contact.otherJobTitle != null) this.isOtherJob = true;

          this.getLinkedToValue();
        });
    } else {
      let currentUser = this.notificationService.user;
      currentUser.name = `${currentUser.firstName} ${currentUser.lastName}`;
      this.contact.contactOwner = [currentUser];
      this.createEmailComponent(this.contact);
    }
    this.contactService.getContactParameters().subscribe((res) => {
      this.linkedTo = res['linkedTo'];
      this.emailTypes = res['emailTypes'];
      this.phoneTypes = res['phoneTypes'];
      this.addressTypes = res['addressTypes'];
      this.jobTitlesValue = res['jobTitles'];
      this.nationalities = res['nationalities'];
      this.officesInCharge = res['offices'];
      res['regions'].forEach((region) => {
        region.subRegions.forEach((subRegion) => {
          subRegion.countries.forEach((country) => {
            if (country.active) {
              this.countriesName.push(country);
            }
          });
        });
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
    this.formBuilderService.getCustomForm(SubModuleScopeEnum.CONTACT_PROFILE, this.getContactId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: SubModuleScopeEnum.CONTACT_PROFILE,
          fieldSets: [],
        };
      },
    );
  }

  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactById(id);
    }
    return this.contactService.getContactByIdAtSpecificRevision(id, revisionId);
  }

  selectContactJob(event) {
    if (event.value == 'Other') this.isOtherJob = true;
    else {
      this.isOtherJob = false;
      this.contact.otherJobTitle = null;
    }
    //   this.contact.jobTitle={active : true,id :null,sortRank :100,type : "CONTACT_JOB", value:""}
  }

  validSave(): boolean {
    return (
      !(this.contact.firstName == '') &&
      !isNil(this.contact.firstName) &&
      !(this.contact.lastName == '') &&
      !isNil(this.contact.lastName) &&
      this.validateKYCDescriptions() &&
      !this.alreadyExists &&
      this.isEmailValid &&
      this.validCustomFields
    );
  }

  saveContact(invalidForm: boolean) {
    this.emailsToSave = [];
    this.addressesToSave = [];
    this.phonesToSave = [];
    this.submitted = true;
    this.validateEmail(this.mainEmail.value);
    if (!this.validSave()) {
      return;
    }

    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection",',
        'Code Injection',
      );
      return;
    }

    // this.saveProfilePictureAndBusinessCard();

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
    this.linksAndCategories.forEach((elem) => {
      const category: StaticCategory = new StaticCategory();
      category.id = elem.id;
      category.dynamic = elem.dynamic;
      category.value = elem.value;
      category.subCategories = elem.subCategories.filter((subCategory) => !subCategory.dynamic);
      if (!elem.dynamic || category.subCategories.length > 0) {
        this.contact.categories.push(category);
      }
    });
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

  async setProfilePicture(contact: any) {
    if (contact.profilePicture != null) {
      this.profilePics.push(contact.profilePicture);
    }
  }

  transformTagToTagObject(event) {
    if (this.tagParam.newTag) {
      if (isNil(this.tagParam.tag)) {
        if (
          this.tagParam.newTag.startsWith('#') &&
          !this.tagParam.filteredTag.find((el) => el.name == this.tagParam.newTag) &&
          !this.contact.tags.find((el) => el.name == this.tagParam.newTag)
        ) {
          let item = new AfricinvestEntity();
          item.name = this.tagParam.newTag;
          item.type = 'TAG';
          this.contact.tags.push(item);
          this.tagParam.newTag = null;
          if (this.contact.tags.length - this.addedTags > 1) this.contact.tags.pop();
          this.addedTags = this.contact.tags.length;
          this.autoComplete.multiInputEl.nativeElement.value = '';
        }
      }
    }
  }

  unSelectTag(event) {
    if (event.id == this.tagParam.tag.id) {
      let tbl: any[] = [];
      let tag = this.tagParam.tag;
      tag.type = this.tagParam.tag.type;
      tbl.push(tag);
      this.contact.tags.map((entry) => {
        tbl.push(entry);
      });
      this.contact.tags = [];
      this.contact.tags = [...tbl];
    }
  }

  onSelectEmployedBy(event) {
    this.contact.employedBy = event;
    this.contact.parentGroup = this.contact.employedBy.parentGroup;
    this.contact.type = this.contact.employedBy.subType;
    this.updateVisibilityMap();
  }

  onUnSelectEmployedBy() {
    this.contact.parentGroup = null;
    this.contact.employedBy = null;
    this.contact.type = null;
    this.updateVisibilityMap();
  }

  getPictureOrCard() {
    if (this.contact.profilePicture != null) {
      let reader = new FileReader();
      reader.addEventListener(
        'load',
        () => {
          this.profilePicture = reader.result;
        },
        false,
      );
      this.imgUtilsService.getProfilePictureFromService(this.contact.profilePicture.id, reader);
    }
    if (this.contact.businessCard != null) {
      let reader = new FileReader();
      reader.addEventListener(
        'load',
        () => {
          this.businessCardPicture = reader.result;
        },
        false,
      );
      this.imgUtilsService.getProfilePictureFromService(this.contact.businessCard.id, reader);
    }
  }

  onUnselectContactOwner(event?: any) {
    this.contact.contactOwner.splice(this.contact.contactOwner.indexOf(event), 0);

    this.getLinkedToValue();
  }

  onSelectContactOwner(event?: any) {
    this.getLinkedToValue();
  }

  getLinkedToValue() {
    this.contact.linkedTo = [];
    this.fundService
      .getFundsByUserFundTeamBelong(this.contact.contactOwner.map((owner) => owner.id))
      .subscribe((res) => {
        this.contact.linkedTo = res;
      });
  }

  createEmailComponent(contact: any) {
    if (this.emailContainerRef != undefined) {
      this.emailContainerRef.detach();
      const emailFactory = this.componentFactoryResolver.resolveComponentFactory(MailComponent);
      const emailComponentRef = this.emailContainerRef.createComponent(emailFactory);
      this.emailComponent = emailComponentRef.instance;
      this.emailComponent.emails = [];
      if (this.data != null) {
        this.emailComponent.myemails = contact.emails;
        this.emailComponent.hasPrivate = contact.hasPrivateEmail;
        this.emailComponent.hasMain = contact.hasMainEmail;
        this.emailComponent.contactId = contact.id;
      }

      this.emailComponent.required = false;
    }
  }

  validateKYCDescriptions() {
    return this.validatePep() && this.validateReputation();
  }

  validatePep() {
    let validPep: boolean;
    if (
      (this.contact.pep && !isNil(this.contact.pepDescription) && this.contact.pepDescription.length > 0) ||
      !this.contact.pep
    ) {
      validPep = true;
    } else {
      validPep = false;
    }
    return validPep;
  }

  validateReputation() {
    let validReputation: boolean;
    if (
      (this.contact.haveReputationIssues &&
        !isNil(this.contact.issuesDescription) &&
        this.contact.issuesDescription.length > 0) ||
      !this.contact.haveReputationIssues
    ) {
      validReputation = true;
    } else {
      validReputation = false;
    }
    return validReputation;
  }

  validateFullNameExistence(firstName: string, lastName: string) {
    if (this.originalFullName != null) {
      if (
        this.originalFullName.firstName === firstName.toLowerCase() &&
        this.originalFullName.lastName === lastName.toLowerCase()
      ) {
        this.isDuplicatedFullName = false;
        return;
      }
    }
    let fullName = {
      firstName,
      lastName,
    };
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

  firstNameChanged(event) {
    !isNil(event) && event.length > 0 ? this.validateFullNameExistence(event, this.contact.lastName) : noop();
  }

  lastNameChanged(event) {
    !isNil(event) && event.length > 0 ? this.validateFullNameExistence(this.contact.firstName, event) : noop();
  }

  closeWindow() {
    this.closeEvent.emit('close');
  }

  clearItem(field: string) {
    if (field == 'EmployedBy') {
      this.contact.employedBy = null;
    }
  }

  viewHistory(relation?) {
    const title = 'Revisions';
    const data = {
      entity: relation,
      entityName: EntityEnum.CONTACT_RELATION,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  sendEmails() {
    const windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.sendEmail;

    this.windowService
      .openWindowDeprecated(
        SendEmailComponent,
        this.contact,
        this.windowConfigService.createConfig(windowConf, this.componentName.SEND_EMAIL),
      )
      .then(() => {});
  }

  cancel() {
    this.closeEvent.emit();
  }

  addContact(field) {
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        null,
        this.windowConfigService.createConfig(SUMMARIZED_CONTACT_CONFIG, this.componentName.ADD_CONTACT),
      )
      .then((window) => {
        window.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully",',
            'Success',
          );
          let entry: any = {};
          entry = {
            id: contact.id,
            name: `${contact.firstName} ${contact.lastName}`,
            type: 'CONTACT',
          };
          switch (field) {
            case 'introducers': {
              this.contact.introducers.push(entry);
              break;
            }
            case 'contactOwner': {
              this.contact.contactOwner = entry;
              break;
            }
            default: {
              break;
            }
          }
        });
      });
  }

  addOtherCompany(field) {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        {
          category: { category: 'OTHER', value: 'Other' },
          isQuickAddOtherCompany: true,
        },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((otherCompanyWindow) => {
        otherCompanyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully",',
            'Success',
          );
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.contact[field] = entry;
        });
      });
  }

  changeKYCDescriptions(field) {
    switch (field) {
      case 'ReputationIssue': {
        if (!this.contact.haveReputationIssues) this.contact.issuesDescription = '';
        break;
      }
      case 'PEP': {
        if (!this.contact.pep) this.contact.pepDescription = '';
        break;
      }
      default: {
        break;
      }
    }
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

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.contact.relations;
      this.table.totalRecords = this.contact.relations.length;
    }
  }

  handleProfileView() {
    this.pictureMode = !this.pictureMode;
  }

  handleContactBusinessCard(event) {
    this.businessCardPicture = event?.croppedImage;
    this.businessCardDoc = event?.imageDto;
    this.contact.businessCard = this.businessCardDoc;
  }

  handleContactProfilePicture(event) {
    this.profilePicture = event?.croppedImage;
    this.profilePictureDoc = event?.imageDto;
    this.contact.profilePicture = this.profilePictureDoc;
  }

  showLinkSection() {
    this.showLinkedInSection = true;
    this.linkedInLink = this.contact.linkedInLink != null ? this.contact.linkedInLink : '';
  }

  saveLink() {
    this.contact.linkedInLink =
      this.linkedInLink.length != 0
        ? this.linkedInLink.startsWith('http://') || this.linkedInLink.startsWith('https://')
          ? this.linkedInLink
          : `http://${this.linkedInLink}`
        : null;
    //this.contact.linkedInLink = this.linkedInLink.length != 0 ? this.linkedInLink : null;
    this.showLinkedInSection = false;
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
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
      readOnly: this.data.readOnly,
      addressTypes: this.addressTypes,
      countriesName: this.countriesName,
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

  openContactCategoryWindow() {
    let windowConf = { ...CONTACTS_CATEGORY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.manageContactCategory;
    this.windowService.openWindow(AddContactCategoryComponent, this.linksAndCategories, windowConf).then((instance) => {
      instance.onDataChange.subscribe((res) => {
        this.addContactCategory(res.category, res.subCategory);
        this.updateVisibilityMap();
        //this.mergeLinksAndCategories(this.contact);
      });
    });
  }

  deleteCategory(category: StaticCategory) {
    this.linksAndCategories = this.linksAndCategories.filter((el) => el.value !== category.value);
    // this.originalLinksAndCategories = this.originalLinksAndCategories.filter(el => el.value !== category.value);
    this.updateVisibilityMap();
  }

  deleteSubCategory(category: StaticCategory, index: number) {
    if (category.subCategories.length > 0) {
      category.subCategories.splice(index, 1);
    }
    if (category.subCategories.length == 0) {
      this.linksAndCategories = this.linksAndCategories.filter((el) => el.value !== category.value);
      // this.originalLinksAndCategories = this.originalLinksAndCategories.filter(el => el.value !== category.value);
    }
    this.updateVisibilityMap();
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

    this.customFormVisibilityService.getUpdatedCustomFormVisibilityMap(
      SubModuleScopeEnum.CONTACT_PROFILE,
      contact,
      (res) => (this.customFormVisibilityMap = res),
    );
  }

  private addContactCategory(categoryValue: string, subCategory: string) {
    for (const category of this.linksAndCategories) {
      if (category.value === categoryValue) {
        if (category.subCategories == null) {
          category.subCategories = [];
        } else if (subCategory != null) {
          let staticSubCategory = category.subCategories.find((elem) => elem.value === subCategory);
          if (staticSubCategory == null) {
            category.subCategories.push({
              dynamic: false,
              value: subCategory,
            });
          }
        }
        return;
      }
    }
    const staticCategory: StaticCategory = new StaticCategory();
    staticCategory.value = categoryValue;
    staticCategory.dynamic = false;
    if (subCategory != null) {
      staticCategory.subCategories.push({
        dynamic: false,
        value: subCategory,
      });
    }
    this.linksAndCategories.push(staticCategory);
    this.linksAndCategories = [...this.linksAndCategories];
  }
}

export class TagParameters {
  tag: any;
  filteredTag: any[] = [];
  newTag: string;
}
