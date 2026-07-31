import { Component, Input, OnInit } from '@angular/core';
import { DocumentPreviewComponent } from 'utils-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Document } from 'models-lib';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { WindowConfigService, WindowService, Window } from 'window-lib';
import { saveAs } from 'file-saver';
import { DocumentValidation } from '../../models/DocumentValidation';
import { GrantStepValidationService } from '../../services/grant-step-validation.service';
import { GrantTask } from '../../models/GrantTask';
import { trigger, state, style, animate, transition } from '@angular/animations';

@Component({
  selector: 'app-grant-documents-verification-checklist',
  templateUrl: './grant-documents-verification-checklist.component.html',
  styleUrls: ['./grant-documents-verification-checklist.component.css'],
  animations: [
    trigger('fadeInOut', [
      state(
        'void',
        style({
          height: '0',
          opacity: '0',
        }),
      ),
      transition('void <=> *', animate('300ms ease-in-out')),
    ]),
  ],
})
export class GrantDocumentsVerificationChecklistComponent extends Window implements OnInit {
  documents: Document[] = [];
  documentValidations: DocumentValidation[] = [];
  comment = '';
  reasonOfRejection = '';
  value = { response: '' };
  displayComment = false;
  showOverviewFields = false;
  response: string[] = [];
  grantTask: GrantTask;
  stepId: number;
  rejection = false;
  taskProcessable = true;

  responseIconList = {
    VALIDATED: 'fa fa-check response-item',
    REJECTED: 'fa fa-times response-item',
    ON_GOING: 'fa fa-refresh response-item',
  };
  responseClassMap = {
    VALIDATED: 'check',
    REJECTED: 'times',
    ON_GOING: 'refresh',
  };
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private documentsService: DocumentsService,
    private grantStepValidationService: GrantStepValidationService,
  ) {
    super();
    this.value = {
      response: 'null',
    };
  }

  ngOnInit(): void {
    this.initializeDocumentsStatus();
  }

  showResponse(event, overlaypanel: OverlayPanel, itemLabel: string) {
    overlaypanel.toggle(event);
  }

  responseResult(response: string, documentId: number, overlaypanel?: OverlayPanel) {
    overlaypanel.hide();
    this.response[documentId] = response;
    this.isAnyRejected();
  }

  viewFile(item) {
    this.windowService
      .openWindow(
        DocumentPreviewComponent,
        { id: item.id, name: item.name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          'Preview',
        ),
      )
      .then(() => {});
  }

  downloadFile(item) {
    this.documentsService.downloadFile(item.id).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, item.name);
    });
  }

  submit() {
    if (this.isTaskProcessable()) {
      for (let document of this.documents) {
        let documentValidation: DocumentValidation = {
          document,
          validationStatus: this.response[document.id],
        };
        this.documentValidations.push(documentValidation);
      }
      this.grantTask.documentValidation = this.documentValidations;
      this.grantStepValidationService
        .saveDocumentsValidation(this.grantTask, this.stepId, this.comment, this.reasonOfRejection)
        .subscribe(() => {
          this.dataChangeEvent.emit();
        });
      this.closeEvent.emit();
    }
  }

  initializeDocumentsStatus() {
    if (this.data !== null) {
      this.documents = this.data.documents;
      this.grantTask = this.data.grantTask;
      this.stepId = this.data.idStep;
      if (this.grantTask.documentValidation.length > 0) {
        for (const documentValidation of this.grantTask.documentValidation) {
          this.response[documentValidation.document.id] = documentValidation.validationStatus;
        }
      } else {
        for (const document of this.documents) {
          this.response[document.id] = 'ON_GOING';
        }
      }
    }
  }

  isAnyRejected() {
    this.rejection = this.response.some((item) => item === 'REJECTED');
  }

  isTaskProcessable() {
    if (this.taskProcessable) {
      this.taskProcessable = false;
      return true;
    }
    return false;
  }
}
