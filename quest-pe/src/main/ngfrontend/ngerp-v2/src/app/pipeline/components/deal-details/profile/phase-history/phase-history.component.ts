import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { PhaseHistoryService } from '../../../../services/phase-history.service';
import { isNil } from 'lodash';
import { WorkflowDealComponent } from '../../../../../utils/components/workflow-deal/workflow-deal.component';
import { WorkflowDetailsComponent } from '../workflow-details/workflow-details.component';
import { StatusGroup } from '../../../../../workflow/models/status-group';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-phase-history',
  templateUrl: './phase-history.component.html',
  styleUrls: ['./phase-history.component.css'],
})
export class PhaseHistoryComponent extends AuditComponent implements OnInit {
  @ViewChild('ongoingWkDetails', { read: ViewContainerRef, static: true })
  ongoingWkDetailsContainerRef: ViewContainerRef;
  @ViewChild('validatedWkDetails', { read: ViewContainerRef, static: true })
  validatedWkDetailsContainerRef: ViewContainerRef;

  statusList: Map<String, Object>;
  items: any[];

  constructor(
    private phaseHistoryService: PhaseHistoryService,
    private componentFactoryResolver: ComponentFactoryResolver,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.statusList = new Map<string, Object>();
    this.items = [];
  }

  ngOnInit() {
    this.phaseHistoryService.getDealHistory(this.data.dealId).subscribe((res) => {
      this.initStatusListMapFromStatusDefinition(res.statusGroup);
      this.statusList.forEach((value: boolean, key: string) => {
        if (!isNil(res.history[key])) {
          value['date'] = new Date(res.history[key]);
        }
        this.items.push(value);
      });
    });
    this.injectOngoingWorkflowDetailsComponent();
    this.injectValidatedWorkflowDetailsComponent();

    /*  this.phaseHistoryService.getDealWorkflowDetails(this.data.dealId).subscribe(
           res=>{
             console.log(res);
           }
         ) */
  }

  private initStatusListMapFromStatusDefinition(statusGroup: StatusGroup) {
    statusGroup.status.map((status) => this.statusList.set(status.label, { date: null, label: status.label }));
    console.log({ statusList: this.statusList });
  }

  injectOngoingWorkflowDetailsComponent = () => {
    this.ongoingWkDetailsContainerRef.clear();
    const wkFactory = this.componentFactoryResolver.resolveComponentFactory(WorkflowDetailsComponent);
    const wkComponentRef = this.ongoingWkDetailsContainerRef.createComponent(wkFactory);
    wkComponentRef.instance.data = this.data;
    wkComponentRef.instance.validated = false;
  };
  injectValidatedWorkflowDetailsComponent = () => {
    this.validatedWkDetailsContainerRef.clear();
    const wkFactory = this.componentFactoryResolver.resolveComponentFactory(WorkflowDetailsComponent);
    const wkComponentRef = this.validatedWkDetailsContainerRef.createComponent(wkFactory);
    wkComponentRef.instance.data = this.data;
    wkComponentRef.instance.validated = true;
  };
}
