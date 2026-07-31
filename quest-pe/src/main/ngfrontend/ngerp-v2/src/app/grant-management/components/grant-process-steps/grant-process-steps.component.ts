import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { GrantOrderViewComponent } from '../grant-order-view/grant-order-view.component';
import { UnlockRequestReceptionProgressComponent } from '../unlock-request-reception-progress/unlock-request-reception-progress.component';
import { CheckListDocsProgressComponent } from '../check-list-docs-progress/check-list-docs-progress.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-grant-process-steps',
  templateUrl: './grant-process-steps.component.html',
  styleUrls: ['./grant-process-steps.component.css'],
})
export class GrantProcessStepsComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();

  @ViewChild('ViewSteps', { read: ViewContainerRef, static: true }) viewStepsContainer: ViewContainerRef;
  @ViewChild('ViewUnlockRequestProgess', { read: ViewContainerRef, static: true })
  viewUnlockRequestProgressContainer: ViewContainerRef;
  @ViewChild('ViewCheckDocsProgess', { read: ViewContainerRef, static: true })
  viewCheckDocsProgressContainer: ViewContainerRef;
  @ViewChild('ViewCheckDataProgess', { read: ViewContainerRef, static: true })
  viewDataComfirmityProgressContainer: ViewContainerRef;
  @ViewChild('ViewFinancialCheckProgess', { read: ViewContainerRef, static: true })
  viewFinancialCheckProgressContainer: ViewContainerRef;
  @ViewChild('component', { read: ViewContainerRef, static: true })
  lastReachedRank: number = -1;
  reachedSteps: ReachedStep[] = [];
  items: MenuItem[] = [];
  component: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  translateItems: any;
  currentStepsMap: any[];
  idReadOnlyModeView = false;
  isTask = false;
  constructor(private componentFactoryResolver: ComponentFactoryResolver, private translateService: TranslateService) {
    this.getTranslateItems();
  }

  ngOnInit(): void {
    this.initializeStepsLabels();
    this.initializeProcessSteps();
  }

  getTranslateItems() {
    this.translateService.get('GRANT_PROCESS').subscribe((res) => {
      this.translateItems = res;
    });
  }

  initializeStepsLabels() {
    if (this.data.benefitName == 'INFRASTRUCTURE_EXPENSES') {
      this.currentStepsMap = [
        { name: this.translateItems.UPLOAD_DOCUMENT, code: 'UPLOAD_DOCUMENT' },
        { name: this.translateItems.DATA_COMPLIANCE_VERIFICATION, code: 'DATA_VERIFICATION' },
        { name: this.translateItems.FINANCIAL_DEPARTMENT_FILE_REVIEW, code: 'FOLDER_VERIFICATION_FINANCIAL_DIRECTION' },
        { name: this.translateItems.TRANSFER_ORDER_GENERATION, code: 'TRANSFER_ORDER_GENERATION' },
        { name: this.translateItems.TRANSFER_ORDER_VALIDATION, code: 'TRANSFER_ORDER_VALIDATION' },
        { name: this.translateItems.NOTIFY_VIA_MAIL, code: 'NOTIFY' },
      ];
    } else {
      this.currentStepsMap = [
        { name: this.translateItems.RECEIVE_UNLOCK_REQUEST, code: 'RECEIVE_UNLOCK_REQUEST' },
        { name: this.translateItems.CHECKLIST_DOCUMENT_VERIFICATION, code: 'CHECKLIST_DOCUMENT_VERIFICATION' },
        { name: this.translateItems.DATA_COMPLIANCE_VERIFICATION, code: 'DATA_VERIFICATION' },
        { name: this.translateItems.FINANCIAL_DEPARTMENT_FILE_REVIEW, code: 'FOLDER_VERIFICATION_FINANCIAL_DIRECTION' },
        { name: this.translateItems.TRANSFER_ORDER_GENERATION, code: 'TRANSFER_ORDER_GENERATION' },
        { name: this.translateItems.TRANSFER_ORDER_VALIDATION, code: 'TRANSFER_ORDER_VALIDATION' },
        { name: this.translateItems.NOTIFY_VIA_MAIL, code: 'NOTIFY' },
      ];
    }
  }

  setSelectedStyleClass(rank: number) {
    this.items.map((item) => {
      if (this.items.indexOf(item) == rank) {
        item.styleClass = 'selectedMenu';
      } else {
        item.styleClass = '';
      }
    });
  }

  initializeProcessSteps() {
    let desiredUnlockRequest = this.data.unlockRequestHistory.find((item) => item.id === this.data.requestId);
    let currentStepsList: Array<any> = desiredUnlockRequest.steps;
    currentStepsList.sort((a, b) => (Number(a.id) > Number(b.id) ? 1 : -1));
    this.reachedSteps = currentStepsList.map(
      (step, index) =>
        new ReachedStep(
          index,
          index + 1,
          this.currentStepsMap[index].name,
          this.currentStepsMap[index].code,
          step.processStepStateEnum,
          [],
        ),
    );

    if (!this.hasRejectedStatus(this.reachedSteps)) {
      this.lastReachedRank = this.findLastFinishedStepIndex(this.reachedSteps) + 2;
    }
  }
  findLastFinishedStepIndex(currentStepsList: ReachedStep[]): number {
    for (let i = currentStepsList.length - 1; i >= 0; i--) {
      if (currentStepsList[i].status === 'FINISHED') {
        return i;
      }
    }
    return -1;
  }
  hasRejectedStatus(currentStepsList: ReachedStep[]): boolean {
    return currentStepsList.some((item) => item.status === 'REFUSED');
  }
  refreshCurrentItem(step: ReachedStep) {
    this.clearCurrentItem();
    if (step?.stepName == 'RECEIVE_UNLOCK_REQUEST') {
      this.insertGrantUnlockRequestProgressComponent();
    }
    if (
      step?.stepName == 'CHECKLIST_DOCUMENT_VERIFICATION' ||
      step?.stepName == 'DATA_VERIFICATION' ||
      step?.stepName == 'FOLDER_VERIFICATION_FINANCIAL_DIRECTION' ||
      step?.stepName == 'TRANSFER_ORDER_VALIDATION'
    ) {
      this.insertGranCheckListDocsProgressComponent(step.stepName);
    }
    if (step?.stepName == 'TRANSFER_ORDER_GENERATION') {
      this.insertGrantOrderViewComponent();
    }
  }

  clearCurrentItem() {
    if (this.viewStepsContainer) {
      this.viewStepsContainer.detach();
    }
    if (this.viewUnlockRequestProgressContainer) {
      this.viewUnlockRequestProgressContainer.detach();
    }
    if (this.viewCheckDocsProgressContainer) {
      this.viewCheckDocsProgressContainer.detach();
    }
  }

  insertGrantOrderViewComponent() {
    const grantStepsFactory = this.componentFactoryResolver.resolveComponentFactory(GrantOrderViewComponent);
    const grantStepsComponent = grantStepsFactory.create(this.viewStepsContainer.parentInjector);
    grantStepsComponent.instance.data = this.data;
    this.viewStepsContainer.insert(grantStepsComponent.hostView);
  }
  insertGrantUnlockRequestProgressComponent() {
    const grantStepsFactory = this.componentFactoryResolver.resolveComponentFactory(
      UnlockRequestReceptionProgressComponent,
    );
    const grantUnlockComponent = grantStepsFactory.create(this.viewUnlockRequestProgressContainer.parentInjector);
    grantUnlockComponent.instance.data = this.data;
    this.viewUnlockRequestProgressContainer.insert(grantUnlockComponent.hostView);
  }
  insertGranCheckListDocsProgressComponent(stepName: any) {
    const grantStepsFactory = this.componentFactoryResolver.resolveComponentFactory(CheckListDocsProgressComponent);
    const grantCheckDocsComponent = grantStepsFactory.create(this.viewCheckDocsProgressContainer.parentInjector);
    grantCheckDocsComponent.instance.data = { data: this.data, stepName };
    this.viewCheckDocsProgressContainer.insert(grantCheckDocsComponent.hostView);
  }
}
