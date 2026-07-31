import { Component, ComponentFactoryResolver, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import {
  AfricinvestEntity,
  Contact,
  CustomForm,
  CustomFormVisibilityMap,
  CustomTabView,
  Document,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { AutoComplete } from 'primeng/autocomplete';
import { noop, Observable } from 'rxjs';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { CustomFormVisibilityService } from 'src/app/custom-form/services/custom-form-visiblity.service';
import { FundProfileService } from 'src/app/fund/services/fund-profile.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { isNil } from 'lodash';
import { AuditComponent, ImgUtilsService, SearchableEntityEnum } from 'utils-lib';
import { ConfirmationDialogService, INTRO_CONFIG_CONTACT, WindowService } from 'window-lib';
import { StaticCategory } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/crm-contact/StaticCategory';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { SearchService } from '../../../utils/services/search.service';
import { AddContactCategoryComponent } from '../add-contact-category/add-contact-category.component';
import { CONTACTS_CATEGORY_CONFIG } from '../../../contacts/contacts-config';
@Component({
  selector: 'app-contact-main-information',
  templateUrl: './contact-main-information.component.html',
  styleUrls: ['./contact-main-information.component.css'],
})
export class ContactMainInformationComponent extends AuditComponent implements OnInit {
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  contact: Contact = new Contact();
  submitted = false;
  linkedTo: any[];
  pictureMode: boolean = true;
  businessCardPicture: string | ArrayBuffer;
  profilePicture: string | ArrayBuffer;
  businessCardDoc: Document;
  profilePictureDoc: Document;
  isDuplicatedFullName: any;
  searchEntitiesForContactOwner: SearchableEntityEnum[] = [SearchableEntityEnum.USER];
  searchEntitiesForContactUser: SearchableEntityEnum[] = [SearchableEntityEnum.USER, SearchableEntityEnum.CONTACT];
  searchEntitiesForCompany: SearchableEntityEnum[] = [SearchableEntityEnum.COMPANY];
  tagParam: TagParameters = new TagParameters();
  jobTitlesValue: any[] = [];
  nationalities: any[] = [];
  officesInCharge: any[] = [];
  addedTags: number;
  validCustomFields: boolean = true;
  isOtherJob: boolean = false;
  originalFullName: any = null;
  customForm: CustomForm;
  linksAndCategories: StaticCategory[] = [];
  customFormVisibilityMap: CustomFormVisibilityMap = new CustomFormVisibilityMap();
  customTabView: CustomTabView;
  imageEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private contactService: ContactService,
    public searchService: SearchService,
    private windowService: WindowService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private fundService: FundProfileService,
    private formBuilderService: FormBuilderService,
    private notificationService: NotificationService,
    private imgUtilsService: ImgUtilsService,
    private customFormVisibilityService: CustomFormVisibilityService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.initializeCustomFields();
    await this.initializeContact();
    this.getContactParameters();
    console.log(this.data);
  }

  async initializeContact() {
    if (this.data.id != null) {
      await this.getContactInformation();
    } else {
      this.initializeNewContact();
    }
  }

  async getContactInformation() {
    this.getContactById(this.data.id, this.data.revisionId)
      .toPromise()
      .then((res) => {
        this.contact = res;
        this.constructNameFields(this.contact);
        this.linksAndCategories = this.formatContactCategories([...this.contact.categories]);

        this.originalFullName = {
          firstName: this.contact.firstName.toLowerCase(),
          lastName: this.contact.lastName.toLowerCase(),
        };
        this.getPictureOrCard();
        if (this.contact.otherJobTitle != null) this.isOtherJob = true;

        this.getLinkedToValue();
      });
  }

  formatContactCategories(data: any[]) {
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

  initializeNewContact() {
    let currentUser = this.notificationService.user;
    currentUser.name = `${currentUser.firstName} ${currentUser.lastName}`;
    this.contact.contactOwner = [currentUser];
  }

  getContactParameters() {
    this.contactService.getContactParameters().subscribe((res) => {
      this.linkedTo = res['linkedTo'];
      this.jobTitlesValue = res['jobTitles'];
      this.nationalities = res['nationalities'];
      this.officesInCharge = res['offices'];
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

  selectContactJob(event) {
    if (event.value == 'Other') this.isOtherJob = true;
    else {
      this.isOtherJob = false;
      this.contact.otherJobTitle = null;
    }
  }

  validSave(): boolean {
    return (
      !(this.contact.firstName == '') &&
      !isNil(this.contact.firstName) &&
      !(this.contact.lastName == '') &&
      !isNil(this.contact.lastName) &&
      this.validCustomFields
    );
  }

  saveContact(invalidForm: boolean) {
    this.submitted = true;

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

    if (this.contact.id == null) {
      this.contact.category = 'OTHER';
    }
    if (this.isStringValue(this.contact.office) && this.isEmptyString(this.contact.office)) {
      this.contact.office = null;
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

        this.contact.id = res.id;
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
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

  isStringValue(value) {
    return typeof value === 'string' || value instanceof String;
  }

  isEmptyString(value: String) {
    return value.trim() == '';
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
          this.autoComplete.inputEL.nativeElement.value = '';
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

  cancel() {
    this.closeEvent.emit();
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
    this.profilePictureDoc.documentSource = this.data?.documentSource;
    this.contact.profilePicture = this.profilePictureDoc;
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      const groupedResults = [
        {
          label: SearchableEntityEnum.TAG,
          items: [...aux],
        },
      ];
      this.tagParam.filteredTag = groupedResults[0].items.length > 0 ? groupedResults : [];
    });
    this.tagParam.newTag = event.query;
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
      });
    });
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

    this.customFormVisibilityService.getUpdatedCustomFormVisibilityMapBuCustomTabViewId(
      this.customTabView.id,
      contact,
      (res) => (this.customFormVisibilityMap = res),
    );
  }
}

export class TagParameters {
  tag: any;
  filteredTag: any[] = [];
  newTag: string;
}
