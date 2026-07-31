import { VIEW_DOCUMENT_VERSIONS } from './../../view-document-versions.config';
import { Component, ElementRef, Inject, Input, OnInit, Renderer2, ViewChild, AfterViewInit } from '@angular/core';
import {
  ADD_DOCUMENT_CONFIG,
  ADD_DOCUMENT_CONFIG_GED,
  AddDocumentComponent,
  AppConstants,
  AuditComponent,
  DocumentPreviewComponent,
  RelatedToParameters,
  TableDirective,
} from 'utils-lib';
import { DocumentsService } from '../../services/documents.service';
import saveAs from 'save-as';
import { UntypedFormBuilder, NgForm } from '@angular/forms';
import { Document, NotificationStatusEnum, NotificationTypeEnum, EntityEnum, DocumentLinkedToEnum } from 'models-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_DOCUMENT,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil, isUndefined } from 'lodash';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { DocumentViewVersionsComponent } from '../../document-view-versions/document-view-versions.component';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DocumentsFilter } from '../../models/documentsFilter';
import { TableConfig } from 'chat-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { SearchService } from 'src/app/utils/services/search.service';
import { noop, Subject } from 'rxjs';
import { UploadService } from '../../../utils/services/upload.service';

const URL = `${AppConstants.BASE_URL}/files/upload`;

@Component({
  selector: 'app-documents',
  templateUrl: './documents-list.component.html',
  styleUrls: ['./documents-list.component.css'],
})
export class DocumentsListComponent extends AuditComponent implements OnInit, AfterViewInit {
  public DocumentLinkedToEnum = DocumentLinkedToEnum;
  @Input() africinvestEntity: any;
  @Input() data: any;
  @Input() dataVal: any;
  @Input() validation: any;
  @Input() documentLinkedToEnums: DocumentLinkedToEnum[] = [];
  @Input() hasUpdateAccess: boolean = true;
  documents: Document[] = [];
  isSubmitted: boolean = false;

  dealId: number;
  destroyed$: Subject<{}> = new Subject();

  readOnly: boolean = false;
  componentName: any;
  deleteThis: string;
  revisionId;
  items: any[];
  viewMode: boolean = false;

  @ViewChild('inputForm', { static: true }) inputForm: NgForm;
  @ViewChild('categories') categoriesTreeDirective;

  tableDirective: TableDirective;
  filter: DocumentsFilter;
  documentFilterForm: any = this.fb.group({
    funds: [[]],
    years: [[]],
    relatedToList: [[]],
    categories: [[]],
  });
  tableUtil;
  filterElement: boolean = false;
  startYearFilter: number = new Date().getFullYear();
  numberYearFilter: number = 10;
  yearsFilter: number[] = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  relatedToParam: RelatedToParameters;

  constructor(
    private fb: UntypedFormBuilder,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public documentsService: DocumentsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
    public featureToggleService: FeatureToggleService,
    protected uploadService: UploadService,
    public auditsService: AuditsService,
    public searchService: SearchService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.deleteThis = res.DELETE_THIS;
    });
    this.relatedToParam = new RelatedToParameters();
  }

  ngOnInit() {
    this.initData();
    this.resetFilterValues();
    this.initFilter();
    this.initButtons();
    if (!isNil(this.data) && !isNil(this.data?.viewMode)) {
      this.viewMode = this.data.viewMode;
    }
    this.loadDocuments();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
  }

  initData() {
    this.data = this.data || {};
    this.documentLinkedToEnums = Array.from(
      new Set([...(this.data.documentLinkedToEnums || []), ...(this.documentLinkedToEnums || [])]),
    );
  }

  resetFilterValues() {
    this.documentsService.filter.next(new DocumentsFilter());
  }

  ngAfterViewInit() {
    super.ngAfterViewInit();
  }

  AddDocuments() {
    this.editDocument();
  }

  initFilter() {
    this.filter = new DocumentsFilter();
  }

  loadDocuments() {
    if (!this.viewMode) {
      this.documents = [];
      let observable: any;
      if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CAP_TABLE)) {
        observable = this.getCaptableDocument();
      } else {
        if (
          this.documentLinkedToEnums.includes(DocumentLinkedToEnum.TASK) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION_REQUEST) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.GRANT) &&
          this.data.documents
        ) {
          this.documents = this.data.documents;
        } else if (
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.DEAL) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CONTACT) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION_REQUEST) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION) &&
          !this.documentLinkedToEnums.includes(DocumentLinkedToEnum.GRANT)
        ) {
          this.getDocumentByFundId();
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CONTACT)) {
          this.getContactDocument(this.africinvestEntity.id, this.africinvestEntity.revisionId);
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION_REQUEST)) {
          this.getMissionRequestDocument(this.data.id);
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.GRANT)) {
          this.getGrantDocument(this.africinvestEntity.id);
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION)) {
          this.getMissionDocument(this.data.id);
        } else {
          if (this.dealId != null) {
            this.getDocumentsByCompanyIdAndDealId(
              this.africinvestEntity.id,
              this.documentLinkedToEnums.includes(DocumentLinkedToEnum.ESG),
              this.dealId,
              this.revisionId,
            );
          } else {
            this.getDocumentsByCompanyId(
              this.africinvestEntity.id,
              this.revisionId,
              this.documentLinkedToEnums.includes(DocumentLinkedToEnum.ESG),
            );
          }
        }
      }
      if (observable) {
        observable.subscribe((res: Document[]) => {
          this.documents = res;
          this.initButtons();
        });
      }
    } else {
      this.documents = this.data.documents;
      this.initButtons();
    }
  }

  getDocumentsByCompanyIdAndDealId(companyId: Number, isEsgDocument: boolean, dealId: number, revisionId: number) {
    this.toggleFilter('dealDocument');
    if (isNil(revisionId)) {
      this.documentsService.companyId = companyId;
      this.documentsService.esgRelated = isEsgDocument;
      this.documentsService.dealId = dealId;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByCompanyIdAndDealId,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    } else {
      this.documentsService.companyId = companyId;
      this.documentsService.esgRelated = isEsgDocument;
      this.documentsService.dealId = dealId;
      this.documentsService.revisionId = revisionId;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByCompanyIdAndDealIdAtSpecificRevision,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    }
  }
  toggleFilter(key: string): void {
    // Reset all filters to false
    this.filter.linkedToEnums = [];
    // Set the selected filter to true based on the key
    switch (key) {
      case 'contactDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.CONTACT);
        break;
      case 'companyDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.COMPANY);
        break;
      case 'fundDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.FUND);
        break;
      case 'dealDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.DEAL);
        break;
      case 'missionDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.MISSION);
        break;
      case 'missionRequestDocument':
        this.filter.linkedToEnums.push(DocumentLinkedToEnum.MISSION_REQUEST);
        break;
      default:
        this.filter.linkedToEnums = [];
        break;
    }
    this.documentsService.filter.next(this.filter);
  }

  getContactDocument(id, revisionId) {
    this.toggleFilter('contactDocument');
    if (isNil(revisionId)) {
      this.documentsService.contactId = id;
      this.tableUtil = new TableUtil(
        this.documentsService.getContactDocuments,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    } else {
      this.documentsService.revisionId = revisionId;
      this.documentsService.contactId = id;
      this.tableUtil = new TableUtil(
        this.documentsService.getContactDocumentsAtSpecificRevision,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    }
  }

  getMissionRequestDocument(id) {
    this.toggleFilter('missionRequestDocument');
    this.documentsService.missionRequestId = id;
    this.tableUtil = new TableUtil(
      this.documentsService.getMissionRequestDocuments,
      this.documentsService.getDocumentsTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  getMissionDocument(id) {
    this.toggleFilter('missionDocument');
    this.documentsService.missionId = id;
    this.tableUtil = new TableUtil(
      this.documentsService.getMissionDocuments,
      this.documentsService.getDocumentsTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  getGrantDocument(id) {
    this.documentsService.grantId = id;
    this.tableUtil = new TableUtil(
      this.documentsService.getGrantDocuments,
      this.documentsService.getGrantDocumentsTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  getDocumentsByCompanyId(id, revisionId, esgRelated) {
    this.toggleFilter('companyDocument');
    if (this.readOnly) {
      this.documentsService.companyId = id;
      this.documentsService.esgRelated = esgRelated;
      this.documentsService.revisionId = revisionId;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByCompanyIdAtSpecificRevision,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    } else {
      this.documentsService.companyId = id;
      this.documentsService.esgRelated = esgRelated;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByCompanyId,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    }
  }

  getCaptableDocument() {
    if (this.readOnly) {
      this.documentsService.capId = this.africinvestEntity.id;
      this.documentsService.revisionId = this.revisionId;
      this.tableUtil = new TableUtil(
        this.documentsService.getCapTableDocumentsByCompanyIdAtSpecificRevision,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    } else {
      this.documentsService.capId = this.africinvestEntity.id;
      this.tableUtil = new TableUtil(
        this.documentsService.getCapTableDocumentsByCompanyId,
        this.documentsService.getDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    }
  }

  getDocumentByFundId() {
    this.toggleFilter('fundDocument');
    console.log(this.revisionId);
    if (this.readOnly) {
      this.documentsService.fundId = this.africinvestEntity.id;
      this.documentsService.revisionId = this.revisionId;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByFundIdAtSpecificRevision,
        this.documentsService.getFundDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    } else {
      this.documentsService.fundId = this.africinvestEntity.id;
      this.tableUtil = new TableUtil(
        this.documentsService.getDocumentsByFundId,
        this.documentsService.getFundDocumentsTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
    }
  }

  viewHistory(document?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: document, entityName: 'Document' };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  deleteDocument(documentId: number) {
    this.confirmationDialogService.displayConfirmModal(`${this.deleteThis} document?`).subscribe(() => {
      if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CAP_TABLE)) {
        this.documentsService.deleteCaptableDocument(this.africinvestEntity.id, documentId).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.DOCUMENT,
          );
          this.tableDirective.reloadPage();
        });
      } else {
        this.documentsService.removeDocumentById(documentId).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.DOCUMENT,
          );
          this.tableDirective.reloadPage();
        });
      }
    });
  }

  viewFile(item) {
    let document = this.getLastVersion(item);
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id: document.id, name: document.name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          'Preview',
        ),
      )
      .then((editWindow) => {});
  }

  getDocVersions(file: Document, index: number) {
    let windowConf = { ...VIEW_DOCUMENT_VERSIONS };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.documentVersions;
    let data = { readOnly: this.readOnly, file, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindowDeprecated(
        DocumentViewVersionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Document versions'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          res.parentDocument = file.parentDocument;
        });
      });
  }

  onPageChange(event) {
    this.loadDocuments();
  }

  downloadFile(item) {
    let document = this.getLastVersion(item);
    this.documentsService.downloadFile(document.id).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, document.name);
    });
  }

  getLastVersion(file: any): any {
    if (file.versions == null || file.versions.length == 0) {
      return file;
    }
    let length = file.versions.length;
    let lastVersion = file.versions[length - 1];
    return lastVersion;
  }

  editDocument(item?: Document) {
    let windowConf = item != null ? { ...ADD_DOCUMENT_CONFIG } : { ...ADD_DOCUMENT_CONFIG_GED };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let translateData;
    this.translateService.get('DOCUMENT').subscribe((res) => {
      translateData = res;
    });
    let title = item != null ? translateData.EDIT_DOCUMENT : translateData.ADD_DOCUMENT;
    let data: any;
    data = {
      relatedTo: this.africinvestEntity,
      relatedToEntity: this.data?.relatedToEntity,
      document: item,
      dealId: this.dealId,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      isFullDetailsGedMode: true,
      documentLinkedToEnums: this.documentLinkedToEnums,
      documentSource: this.data?.documentSource,
    };
    this.windowService
      .openWindow(AddDocumentComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  editDblClickEventHandler(doc: Document) {
    this.hasUpdateOperationAccess() ? this.editDocument(doc) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  async initButtons() {
    this.items = [];
    if (this.documents.length !== 0) {
      this.items.push({
        tooltipOptions: {
          tooltipLabel: 'Download all',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'pi pi-download',
        command: () => {
          this.downloadAll();
        },
      });
    }
  }

  downloadAll() {
    this.documents.map((d) => {
      this.uploadService.downloadFile(d.id).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, d.name);
      });
    });
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Documents had been downloaded',
      'Success',
    );
  }
  showFilter() {
    this.filterElement = !this.filterElement;
  }

  resetFilter() {
    this.categoriesTreeDirective.resetTree();
    this.documentFilterForm.relatedToList = [];
    this.documentFilterForm.years = [];
    this.documentFilterForm.categories = [];
    this.documentFilterForm.funds = [];
    this.filter.years = [];
    this.filter.categories = [];
    this.filter.funds = [];
    this.filter.relatedToList = [];
  }

  filterAll() {
    this.documentsService.filter.next(this.filter);
    this.tableDirective.reloadPage();
  }

  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.startYearFilter -= this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      this.leftButtonVisible = true;
      if (this.yearsFilter.includes(1972)) this.rightButtonVisible = false;
    }
  }

  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.startYearFilter += this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      if (this.startYearFilter == new Date().getFullYear()) this.leftButtonVisible = false;
      if (!this.rightButtonVisible) this.rightButtonVisible = true;
    }
  }

  generateYearsFilter(startYear: number, arrLength: number): number[] {
    let res: number[] = [];
    let y = startYear;
    for (let i = 0; i < arrLength; i++) {
      res.push(y);
      y--;
    }
    return res;
  }

  closeSideBar() {
    this.filterElement = false;
  }

  addDateFilters(event) {
    this.filter.years = this.documentFilterForm.years;
  }

  filterTable() {
    this.filter.categories = [];
    this.documentFilterForm.categories.forEach((element) => {
      this.filter.categories.push(element.id);
    });
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundInvestorsCompaniesOtherCompaniesContactsTagsFunds(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.relatedToParam.filteredRelatedTo = [...aux];
    });
    this.relatedToParam.newTag = event.query;
  }

  selectRelatedTo(event) {
    this.filter.relatedToList = [];
    this.documentFilterForm.relatedToList.forEach((element) => {
      this.filter.relatedToList.push(element.id);
    });
  }
}
