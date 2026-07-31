import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { GrantPdfInfoEntryComponent } from '../grant-pdf-info-entry/grant-pdf-info-entry.component';
import { GrantPdfReviewComponent } from '../grant-pdf-review/grant-pdf-review.component';
import { GrantPdfValidationComponent } from '../grant-pdf-validation/grant-pdf-validation.component';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GrantStepValidationService } from '../../services/grant-step-validation.service';
import { GrantTask } from '../../models/GrantTask';
import { GrantOrderServiceService } from '../../services/grant-order-service.service';

@Component({
  selector: 'app-grant-order',
  templateUrl: './grant-order.component.html',
  styleUrls: ['./grant-order.component.css'],
})
export class GrantOrderComponent extends AuditComponent implements OnInit {
  constructor(
    private grantOrderService: GrantOrderServiceService,
    sharedService: SharedAuditService,
    private grantStepValidationService: GrantStepValidationService,
  ) {
    super(sharedService);
  }

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  @ViewChild('pdfInfoEntry') pdfInfoEntryComponent: GrantPdfInfoEntryComponent;
  @ViewChild('pdfReview') pdfReviewComponent: GrantPdfReviewComponent;
  @ViewChild('pdfValidation') pdfValidationComponent: GrantPdfValidationComponent;

  grantTask: GrantTask;
  stepId: number;
  grantToOrderInfo: any;
  dataFromPdfInfoEntry: any;
  returnedScope: any;
  private valid = false;
  steps: any = [
    { label: 'Saisie des Informations requise' },
    { label: 'Prévisualisation du document' },
    { label: 'Valldation du document' },
  ];
  selectedStepIndex: number = 0;
  taskProcessable = true;

  updateDataFromPdfInfoEntry(data: any) {
    this.dataFromPdfInfoEntry = data;
  }

  ngOnInit(): void {
    this.initializeDatas();
  }

  initializeDatas() {
    this.grantToOrderInfo = this.data;
    this.grantTask = this.data.task.grantTask;
    this.stepId = this.data.task.idStep;
  }

  next() {
    if (this.selectedStepIndex == 0) {
      this.valid = this.pdfInfoEntryComponent.validateData();
      if (this.valid) {
        this.selectedStepIndex++;
        this.grantOrderService.setFormData(this.dataFromPdfInfoEntry);
      }
    } else if (this.selectedStepIndex > 0) {
      this.selectedStepIndex++;
    }
  }
  back() {
    this.selectedStepIndex--;
    if (this.selectedStepIndex == 0) {
      this.returnedScope = this.grantOrderService.getFormData();
    }
  }

  submit() {
    if (this.isTaskProcessable()) {
      if (this.selectedStepIndex == 2) {
        this.pdfValidationComponent.convetToPDF().subscribe((error) => {
          this.grantStepValidationService.saveOrderGeneration(this.grantTask, this.stepId).subscribe(() => {
            this.dataChangeEvent.emit();
          });
        });
        this.closeEvent.emit();
      }
    }
  }

  isTaskProcessable() {
    if (this.taskProcessable) {
      this.taskProcessable = false;
      return true;
    }
    return false;
  }
}
