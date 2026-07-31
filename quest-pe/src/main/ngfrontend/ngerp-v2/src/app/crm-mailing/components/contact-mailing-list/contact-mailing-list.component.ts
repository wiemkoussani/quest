import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { TagParameters } from 'src/app/crm-contact/components/add-contact/add-contact.component';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { MessageService, SelectItem } from 'primeng/api';
import { PermissionService } from '../../../utils/services/permission.service';
import { ContactGrid } from 'src/app/crm-contact/models/ContactGrid';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import { Investor, PageQuery } from 'models-lib';
import { Deal } from 'src/app/pipeline/models/Deal';
import { SearchService } from 'src/app/utils/services/search.service';
import { FilterContact } from 'src/app/crm-contact/models/filterContact';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { ContactConverter } from 'src/app/crm-contact/converter/contact-converter';
import { isNil } from 'lodash';
import { fromEvent, Observable, Subject, Subscription } from 'rxjs';
import { switchMap, takeUntil, tap } from 'rxjs/operators';
import { UntypedFormBuilder } from '@angular/forms';
import { TableConfig } from 'src/app/crm-contact/crm-contacts.config';
import { TableDirective, AuditComponent, CategoriesTreeDirective, FilterService } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { ContactTypesEnum } from 'src/app/crm-contact/models/ContactTypes';
import { UploadService } from 'src/app/utils/services/upload.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { ContactLinkType } from 'src/app/crm-contact/models/contactLinkType-enum';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { DynamicCategory } from 'src/app/crm-contact/models/dynamic-category';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { Item } from 'src/app/utils/components/process-items/ordered-items.component';

@Component({
  selector: 'app-contact-mailing-list',
  templateUrl: './contact-mailing-list.component.html',
  styleUrls: ['./contact-mailing-list.component.css'],
})
export class ContactMailingListComponent extends AuditComponent implements OnInit {
  contactTypes = ContactTypesEnum;

  @ViewChild('AddActivity', { read: ViewContainerRef, static: true })
  addActivityContainerRef: ViewContainerRef;
  tableDirective: TableDirective;
  @ViewChild('filterButton', { static: true }) filterButton;
  @ViewChild(CategoriesTreeDirective)
  categoriesTreeDirective!: CategoriesTreeDirective;

  contacts: ContactGrid[] = [];
  contactsFilterForm = this.fb.group({
    firstName: '',
    lastName: '',
    employedBy: [[]],
    types: [[]],
    locations: [[]],
    relatedTo: [[]],
    relatedCompanyInvestor: [[]],
    tags: [[]],
    categories: [[]],
    investorContacts: false,
    jobTitles: [[]],
    otherJobTitle: '',
    ruleId: -1,
  });
  tagParam: TagParameters = new TagParameters();
  jobTitlesValue: any[] = [];

  defaultType: string;
  contactconverter: ContactConverter;
  types: SelectItem[];
  investorType: any;
  prospectType: any;
  portfolioCompaniesType: any;
  activityComponent: AddActivityComponent;
  isCrmContact: boolean;
  investor: Investor;
  isByInvestor: boolean;
  deal: Deal;
  company: any;
  isByDeal: boolean;
  isByCompany: boolean;
  tableUtil = new TableUtil(
    this.contactService.loadContacts,
    this.contactService.getContactsMailingTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  filterClicks: Subscription;
  contactsFilter: FilterContact;
  uploadOn: boolean = false;
  currentPage: number = 1;
  totalRecords: number;
  relatedToParam: RelatedToParameters;
  displaySearch: boolean;
  destroyed$: Subject<{}> = new Subject();
  componentName: any;
  title: string = '';
  categories: any[] = [];
  isOtherJob: boolean = false;
  selectedContacts: number[] = [];
  allSelected: boolean = false;
  allContactsIds: number[];
  allContactsIdsFromFilter: number[];
  filterActivated: boolean = false;
  checkContactList: boolean[] = [];
  selectedNodes: any;
  categorySubCategory: DynamicCategory[] = [];
  translateItems: any;
  categoryOptions: any[] = [];
  categs: any[] = [];
  selectedOptions: any[] = [];
  maxCategoryId: number = 0;

  constructor(
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private fb: UntypedFormBuilder,
    private componentFactoryResolver: ComponentFactoryResolver,
    private sanitizer: DomSanitizer,
    private contactService: ContactService,
    private windowService: WindowService,
    public searchService: SearchService,
    private uploadService: UploadService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private moduleLoadService: ModuleLoadService,
    public globalDeleteService: GlobalDeleteService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private filterService: FilterService,
    private featureToggleService: FeatureToggleService,
    private parameterStorageService: ParameterStorageService,
    private parameterService: ParametersService,
  ) {
    super(sharedService);
    this.contactconverter = new ContactConverter();
    this.relatedToParam = new RelatedToParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.initializeRelatedToParam();
    this.initializeFilter();
    this.initializeCheckContactList();
    this.contactsFilter = new FilterContact(this.contactsFilterForm.value);
    this.contactService.filter.next(this.contactsFilter);

    this.contactService.getContactParameters().subscribe((res) => {
      this.jobTitlesValue = res['jobTitles'];
    });
    this.filterClicks = fromEvent(this.filterButton.nativeElement, 'click')
      .pipe(
        tap(() => {
          let filter = this.contactsFilterForm.value;
          filter.categories = this.convertNodeToContactCategory(this.selectedOptions);
          let contactFilter = new FilterContact(filter);
          this.contactService.filter.next(contactFilter);
          this.initializeCheckContactListInFilterMode();
        }),
        switchMap(() => this.getPage()),
        tap((res) => {
          this.tableDirective.table.first = 0;
          this.tableDirective.currentPage = new PageQuery(1, 20, 0);
          this.displaySearch = false;
        }),
      )
      .subscribe();

    this.types = this.parameterStorageService.contactFilterParameters['types'];
    this.types.map((type) => {
      if (type['value'] == 'Investor') this.investorType = type;
      else if (type['value'] == 'PIPELINE') this.prospectType = type;
      else if (type['value'] == 'IN_PORTFOLIO') this.portfolioCompaniesType = type;
    });

    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });

    const links = Object.keys(ContactLinkType).filter((v) => isNaN(Number(v)));
    links.forEach((key) => {
      let linkType: string = this.getConcernedLinkType(key);
      if (linkType != null && linkType != undefined) this.categories.push({ contactLinkType: key, label: linkType });
    });
    this.initCategoriesOptions();
  }

  initializeRelatedToParam() {
    if (!isNil(this.data.relatedComponent)) {
      this.relatedToParam.relatedTo = this.data.relatedComponent;
      this.relatedToParam.id = this.data.id;
    } else {
      this.isCrmContact = true;
    }
  }
  selectContactJob(event) {
    if (event.value == 'Other') this.isOtherJob = true;
  }
  unSelectContactJob(event) {
    if (event.value == 'Other') {
      this.isOtherJob = false;
      this.contactsFilterForm.patchValue({ otherJobTitle: '' });
    }
  }
  initializeFilter() {
    if (!isNil(this.data.ruleId)) {
      this.contactsFilterForm.patchValue({ ruleId: this.data.ruleId });
    }
    if (this.data.contactType == ContactTypesEnum.INVESTORS) {
      this.contactsFilterForm.patchValue({
        types: [{ id: -1, value: 'INVESTOR', active: true }],
      });
      this.defaultType = 'INVESTOR';
    }
    if (this.data.contactType == ContactTypesEnum.PROSPECTS) {
      this.contactsFilterForm.patchValue({
        types: [{ id: -2, value: 'PIPELINE', active: true }],
      });
      this.defaultType = 'PIPELINE';
    }
    if (this.data.contactType == ContactTypesEnum.PORTFOLIO_COMPANIES) {
      this.contactsFilterForm.patchValue({
        types: [{ id: -3, value: 'IN_PORTFOLIO', active: true }],
      });
      this.defaultType = 'IN_PORTFOLIO';
    }
    if (!isNil(this.data.entity)) {
      this.contactsFilterForm.patchValue({
        relatedCompanyInvestor: [this.data.entity],
      });
    }
    if (this.data.relatedComponent == 'investor') this.contactsFilterForm.patchValue({ investorContacts: true });
    else this.contactsFilterForm.patchValue({ investorContacts: false });
  }

  getPage(): Observable<any> {
    return this.tableDirective.getPage(this.tableDirective.initialPage);
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  windowParameters(): any {
    let options: any = {};
    (options.width = 300), (options.height = 700);
    return options;
  }

  resetFilter() {
    this.categoriesTreeDirective.resetContactSelectedCatgoriesTree();
    this.categoriesTreeDirective.resetTree();
    this.contactsFilterForm.patchValue({
      firstName: '',
      lastName: '',
      employedBy: [],
      locations: [],
      jobTitles: [],
      otherJobTitle: '',
      relatedTo: [],
    });
    this.isOtherJob = false;
    if (this.data.contactType == ContactTypesEnum.CONTACTS) this.contactsFilterForm.patchValue({ types: [] });
    this.contactService.filter.next(this.contactsFilter);
    this.getPage().subscribe();
    this.initializeCheckContactList();
    this.displaySearch = false;
  }

  searchTags(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
  }

  getConcernedLinkType(linkTypeEnum: string): string {
    switch (linkTypeEnum) {
      case ContactLinkType[ContactLinkType.IS_CONTACT_OWNER]: {
        return 'Contact owner';
      }
      case ContactLinkType[ContactLinkType.INTRODUCER]: {
        return 'Introducer';
      }
      case ContactLinkType[ContactLinkType.COMPANY_MAIN_CONTACT]: {
        return 'Company main contact';
      }
      case ContactLinkType[ContactLinkType.COMPANY_SHAREHOLDER]: {
        return 'Company shareholder';
      }
      case ContactLinkType[ContactLinkType.INVESTOR_PLACEMENT_AGENT]: {
        return 'Investor placement agent';
      }
      case ContactLinkType[ContactLinkType.FUND_LEGAL_REPRESENTATIVE]: {
        return 'Fund legal representative';
      }
      case ContactLinkType[ContactLinkType.FUND_PLACEMENT_AGENT]: {
        return 'Fund placement agent';
      }
      case ContactLinkType[ContactLinkType.DEAL_STAKEHOLDER]: {
        return 'Deal stakeholder';
      }
      case ContactLinkType[ContactLinkType.SPV_AUTHORIZED_SIGNATORY]: {
        return 'Spv authorized signatory';
      }
      case ContactLinkType[ContactLinkType.SPV_DIRECTOR]: {
        return 'Spv director';
      }
      case ContactLinkType[ContactLinkType.SPV_SHAREHOLDER]: {
        return 'Spv shareholder';
      }
    }
  }

  getSelectedContactsIds() {
    let selectedContactsIds: number[] = [];
    for (let id in this.checkContactList) {
      if (this.checkContactList[id]) {
        selectedContactsIds.push(+id);
      }
    }
    return selectedContactsIds;
  }

  initializeCheckContactList() {
    this.filterActivated = false;
    this.checkContactList = [];
    this.contactService.getAllContactsIds().subscribe((res) => {
      this.allContactsIds = res;
      for (let id of this.allContactsIds) {
        this.checkContactList[id] = false;
      }
    });
  }

  initializeCheckContactListInFilterMode() {
    this.filterActivated = true;
    this.contactService.getAllContactsIdsByFilter().subscribe((res) => {
      this.allContactsIdsFromFilter = res;
      this.checkContactList = [];
      for (let id of this.allContactsIdsFromFilter) {
        this.checkContactList[id] = false;
      }
    });
  }

  allContactsSelected() {
    return this.checkContactList.every((isChecked) => isChecked);
  }

  selectAll() {
    if (this.filterActivated) {
      for (let id of this.allContactsIdsFromFilter) {
        this.checkContactList[id] = true;
      }
    } else {
      for (let id of this.allContactsIds) {
        this.checkContactList[id] = true;
      }
    }
  }

  unselectAll() {
    if (this.filterActivated) {
      for (let id of this.allContactsIdsFromFilter) {
        this.checkContactList[id] = false;
      }
    } else {
      for (let id of this.allContactsIds) {
        this.checkContactList[id] = false;
      }
    }
  }

  initCategoriesOptions() {
    this.translateService.get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL']).subscribe((res) => {
      this.translateItems = res;
    });
    this.categoryOptions = [
      {
        id: 1,
        value: 'Company Governance',
        label: 'Company Governance',
        checkable: true,
        type: 'COMMITTEE_MEMBER',
        children: [],
        isParameter: true,
      },
      {
        id: 2,
        value: 'DEAL.STAKEHOLDER',
        label: this.translateItems.DEAL.STAKEHOLDER,
        checkable: true,
        type: 'DEAL_STAKEHOLDER_ROLE',
        children: [],
        isParameter: true,
      },
      {
        id: 3,
        value: 'DEAL.DEAL_ITEMS.SHAREHOLDERS',
        label: this.translateItems.DEAL.DEAL_ITEMS.SHAREHOLDERS,
        checkable: true,
        type: 'SHAREHOLDER',
        children: [],
        isParameter: false,
      },
      {
        id: 4,
        value: 'Company key contact',
        label: 'Company key contact',
        checkable: true,
        type: 'COMPANY_KEY_CONTACT',
        children: [],
        isParameter: false,
      },
      {
        id: 5,
        value: 'Fund Governance',
        label: 'Fund Governance',
        checkable: true,
        type: 'FUND_GOVERNANCE',
        children: [],
        isParameter: false,
      },
      {
        id: 6,
        value: 'Fundraising Agent',
        label: 'Fundraising Agent',
        checkable: true,
        type: 'FUNDRAISING_AGENT',
        children: [],
        isParameter: false,
      },
      {
        id: 7,
        value: 'ESG ',
        label: 'ESG ',
        checkable: true,
        type: 'ESG',
        children: [],
        isParameter: false,
      },
      {
        id: 8,
        value: 'Investor Key Contact',
        label: 'Investor Key Contact',
        checkable: true,
        type: 'INVESTOR_KEY_CONTACT',
        children: [],
        isParameter: false,
      },
      {
        id: 9,
        value: 'Investor',
        label: 'Investor',
        checkable: true,
        type: 'INVESTOR',
        children: [],
        isParameter: false,
      },
    ];
    this.loadAllSubCategories();
    // this.categoryOptions.forEach(category=>this.getSubCategories(category))
  }
  getMaxId(items: Item[]): number | undefined {
    return items.reduce((maxId, item) => Math.max(maxId, item.id), items[0]?.id);
  }

  loadAllSubCategories() {
    this.maxCategoryId = this.getMaxId(this.categoryOptions);
    // Collect unique category types that are parameters
    const types = this.categoryOptions
      .filter((category) => category.isParameter)
      .map((category) => category.type)
      .filter((value, index, self) => self.indexOf(value) === index);

    if (types.length > 0) {
      this.parameterService.getContactFilterParametersByTypes(types).subscribe((responses) => {
        this.categoryOptions.forEach((category) => {
          if (category.isParameter) {
            const paramsForCategory = responses.filter((response) => response.type === category.type);
            if (paramsForCategory) {
              this.processSubCategories(paramsForCategory, category);
            }
          }
        });
        this.categs = this.toTreeCategory();
      });
    }
  }
  processSubCategories(param, category) {
    const children = param.map((param) => ({
      id: ++this.maxCategoryId,
      value: param.value,
      label: param.value,
      checkable: true,
    }));
    category.children = children;
    if (category.type === 'DEAL_STAKEHOLDER_ROLE') {
      category.children.unshift(
        {
          id: ++this.maxCategoryId,
          value: 'LINKS.DEAL_SOURCE',
          label: this.translateItems.LINKS.DEAL_SOURCE,
          checkable: true,
        },
        {
          id: ++this.maxCategoryId,
          value: 'FUND.AUDITOR',
          label: this.translateItems.FUND.AUDITOR,
          checkable: true,
        },
      );
    }
  }

  toTreeCategory() {
    let categories: any[] = [];
    this.categoryOptions.map((categ) => {
      let parent: any = { label: '' };
      if (categ.children.length == 0) {
        parent.id = categ.id;
        parent.label = categ.label;
        parent.data = '';
        parent.value = categ.value;
        parent.checkable = true;
      } else {
        parent = this.getChildFolders(categ);
        parent.id = categ.id;
        parent.label = categ.label;
        parent.data = '';
        parent.value = categ.value;
        parent.checkable = true;
      }
      categories.push(parent);
    });
    return categories;
  }
  getChildFolders(categ) {
    let parent: any = { label: '' };
    parent.children = [];
    categ.children.map((child) => {
      let childF: any = { label: '' };

      childF.id = child.id;
      childF.label = child.label;
      childF.data = '';
      childF.checkable = true;
      childF.value = child.value;
      parent.children.push(childF);
    });
    return parent;
  }

  convertNodeToContactCategory(categorySubCategory) {
    let categoriesToFilterWith = [];
    if (categorySubCategory)
      categorySubCategory.forEach((node) => {
        if (node && !node.parent) {
          if (!this.isParentCategoryExist(categoriesToFilterWith, node.value)) {
            let category: DynamicCategory = new DynamicCategory();
            category.category = node.value;
            categoriesToFilterWith.push(category);
          }
        } else if (node && node.parent) {
          this.addOrUpdateSubCategory(categoriesToFilterWith, node.parent.value, node.value);
        }
      });
    return categoriesToFilterWith;
  }
  isParentCategoryExist(categorySubCategory, parentLabel) {
    return categorySubCategory.some((category) => category.category === parentLabel);
  }

  addOrUpdateSubCategory(categorySubCategory, parentLabel, subLabel) {
    let existingCategory: DynamicCategory = categorySubCategory.find((category) => category.category === parentLabel);
    if (existingCategory) {
      // If subcategory already exists, don't add it again
      if (!existingCategory.subCategory.includes(subLabel)) {
        existingCategory.subCategory.push(subLabel);
      }
    } else {
      // If parent category doesn't exist, create new and add subcategory
      let newCategory = new DynamicCategory();
      newCategory.category = parentLabel;
      newCategory.subCategory = [subLabel];
      categorySubCategory.push(newCategory);
    }
  }
}

export class RelatedToParameters {
  relatedTo: any;
  id: number;
}
