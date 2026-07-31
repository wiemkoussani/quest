import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_DOCUMENT,
  INTRO_CONFIG_FUNDRAISING,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { ADD_DOCUMENT_CONFIG, AuditComponent } from 'utils-lib';
import { AddDocumentHistoryComponent } from '../add-document-history/add-document-history.component';
import { DocumentHistoryService } from '../../services/document-history.service';
import saveAs from 'save-as';
import { DocumentHistoryParameters } from '../../models/document-history-parameters';
import { Document, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { DatePipe } from '@angular/common';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-document-history',
  templateUrl: './document-history.component.html',
  styleUrls: ['./document-history.component.css'],
})
export class DocumentHistoryComponent extends Window implements OnInit {
  @Input() company;
  @Input() isShareholderDocument: boolean;

  documents: Document[];
  documentHistoryParameters: DocumentHistoryParameters;
  isAffiliateMode: boolean;
  isAffiliate: boolean;
  componentName: any;

  constructor(
    private translateService: TranslateService,
    private documentHistoryService: DocumentHistoryService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public datepipe: DatePipe,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.documentHistoryParameters = new DocumentHistoryParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    console.log(this.company);
    this.loadDocuments();
  }

  addDocument() {
    this.editDocument();
  }

  editDocument(item?: Document) {
    let windowConf = { ...ADD_DOCUMENT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let title = item != null ? this.componentName.EDIT_DOCUMENT : this.componentName.ADD_DOCUMENT;
    let data: any;
    data = {
      company: this.company,
      document: item,
      isShareholderDocument: this.isShareholderDocument,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };
    this.windowService
      .openWindowDeprecated(AddDocumentHistoryComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.loadDocuments();
        });
      });
  }
  viewHistory(document?: Document) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: document, entityName: 'Document' };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  setAffiliateMode(isAffiliateMode: boolean) {
    this.isAffiliateMode = isAffiliateMode;
  }

  loadDocuments() {
    (this.isShareholderDocument
      ? this.documentHistoryService.getShareholderDocuments(this.company.id)
      : this.documentHistoryService.getAffiliateDocuments(this.company.id)
    ).subscribe((res) => {
      this.documents = [...res];
      this.getMaxDate();
      this.getFilteredDates(this.documentHistoryParameters.allDates);
      this.filterDocumentsByDate();
    });
  }

  getMaxDate() {
    this.documentHistoryParameters.allDates = [];
    this.documents.map((doc) => {
      if (doc.docDate != null) {
        this.documentHistoryParameters.allDates.push(doc.docDate.setHours(0, 0, 0, 0));
      }
    });
    let list = [...this.documentHistoryParameters.allDates];
    this.documentHistoryParameters.selectedDate = list.sort().pop();
    this.documentHistoryParameters.maxDate = this.documentHistoryParameters.selectedDate;
  }

  getFilteredDates(dates: any) {
    let filteredDates: number[] = [];
    this.documentHistoryParameters.documentsDates = [];
    filteredDates = dates.sort().filter((x, i, a) => x && a.indexOf(x) === i);
    filteredDates.map((date) => {
      let label: string;
      label = new Date(date).toLocaleString().split(',')[0];
      label = this.datepipe.transform(date, 'dd/MM/yyyy');
      this.documentHistoryParameters.documentsDates.push({ label, value: date });
    });
  }

  filterDocumentsByDate() {
    this.documentHistoryParameters.filteredDocuments = [];
    this.documents.map((doc) => {
      if (
        doc.docDate != null &&
        (doc.docDate.setHours(0, 0, 0, 0) < this.documentHistoryParameters.selectedDate ||
          doc.docDate.setHours(0, 0, 0, 0) === this.documentHistoryParameters.selectedDate)
      ) {
        this.documentHistoryParameters.filteredDocuments.push(doc);
      }
    });
  }

  showFilteredDates() {
    this.documentHistoryParameters.filterOn = !this.documentHistoryParameters.filterOn;
  }

  deleteDocument(documentId: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this document?').subscribe(() => {
      this.documentHistoryService.removeDocumentById(documentId).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.DOCUMENT,
        );
        this.loadDocuments();
      });
    });
  }
  downloadFile(fileId, fileName) {
    this.documentHistoryService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
    });
  }
}
