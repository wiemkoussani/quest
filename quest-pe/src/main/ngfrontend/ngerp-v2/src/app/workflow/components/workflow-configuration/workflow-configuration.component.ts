import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  Input,
  OnDestroy,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { StatusTabsComponent } from './status-tabs/status-tabs.component';
import { TransitionsTabsComponent } from './transitions-tabs/transitions-tabs.component';
import { TeamsComponent } from '../teams/teams.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { WorkflowService } from '../../services/workflow.service';
import { DealLifeCycleStepsComponent } from '../../../pipeline/components/deal-life-cycle-steps/deal-life-cycle-steps.component';
import { Subscription } from 'rxjs';
import { FollowOnWorkflowComponent } from './follow-on-workflow/follow-on-workflow.component';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { ParametersConfigurationComponent } from 'src/app/parameters/components/component-configuration-tabs/parameters-configuration/parameters-configuration.component';

@Component({
  selector: 'app-workflow-configuration',
  templateUrl: './workflow-configuration.component.html',
  styleUrls: ['./workflow-configuration.component.css'],
})
export class WorkflowConfigurationComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() data;
  @Output() closeEvent;
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @ViewChild('lifeCycleStepContainerRef', { read: ViewContainerRef, static: true }) lifeCycleStepContainerRef;
  asideItems: MenuItem[] = [];
  private subscription: Subscription = new Subscription();
  public workflowStatusInformation: any = { version: '' };
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
    private cfr: ComponentFactoryResolver,
    private workflowService: WorkflowService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    let translateData;
    translateService.get('WORKFLOW.WORKFLOW_ITEMS').subscribe((res) => {
      translateData = res;
    });
    this.asideItems = [
      {
        label: translateData.TEAMS,
        icon: '',
        command: (event) => {
          this.onTabChange(0);
        },
      },
      {
        label: translateData.STATUS,
        icon: '',
        command: (event) => {
          this.onTabChange(1);
        },
      },
      {
        label: 'Transitions',
        icon: '',
        command: (event) => {
          this.onTabChange(2);
        },
      },
      {
        label: 'FollowOn',
        icon: '',
        command: (event) => {
          this.onTabChange(3);
        },
      },
      {
        label: 'Mandatory Fields And Visibility',
        icon: '',
        command: (event) => {
          this.onTabChange(4);
        },
      },
    ];
  }

  ngOnInit() {
    this.reloadDealLifeCycleStepsComponent();
    this.onTabChange(0);
    this.subscription.add(
      this.workflowService.$workflowVersionChange.subscribe(() => {
        this.reloadDealLifeCycleStepsComponent();
      }),
    );
  }
  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }
  private reloadDealLifeCycleStepsComponent() {
    this.workflowService.getLastDefinitionByCustomWorkflow(this.data).subscribe((res) => {
      this.workflowStatusInformation = res;
      this.lifeCycleStepContainerRef.clear();
      const statusStepsComponent = this.cfr
        .resolveComponentFactory(DealLifeCycleStepsComponent)
        .create(this.lifeCycleStepContainerRef.parentInjector);
      statusStepsComponent.instance.isPreviewMode = true;
      statusStepsComponent.instance.workflowDetails = {
        requestedStatus: null,
        dynamicLifeCycle: { workflowDefinition: res, workflowInstance: { currentStatus: { label: null } } },
      };
      this.lifeCycleStepContainerRef.insert(statusStepsComponent.hostView);
    });
  }
  private onTabChange(number: number) {
    this.container.clear();
    switch (number) {
      case 0: {
        const factory = this.componentFactoryResolver.resolveComponentFactory(TeamsComponent);
        const componentRef = factory.create(this.container.parentInjector);
        componentRef.instance.customWorkflowId = this.data;
        this.container.insert(componentRef.hostView);
        componentRef.instance.closeEvent.subscribe(() => {
          this.closeEvent.emit();
        });
        break;
      }
      case 1: {
        const factory = this.componentFactoryResolver.resolveComponentFactory(StatusTabsComponent);
        const componentRef = factory.create(this.container.parentInjector);
        componentRef.instance.customWorkflowId = this.data;
        this.container.insert(componentRef.hostView);
        componentRef.instance.closeEvent.subscribe(() => {
          this.closeEvent.emit();
        });
        break;
      }
      case 2: {
        const factory = this.componentFactoryResolver.resolveComponentFactory(TransitionsTabsComponent);
        const componentRef = factory.create(this.container.parentInjector);
        componentRef.instance.customWorkflowId = this.data;
        this.container.insert(componentRef.hostView);
        componentRef.instance.closeEvent.subscribe(() => {
          this.closeEvent.emit();
        });
        break;
      }
      case 3: {
        this.moduleLoadService.loadModule(FollowOnWorkflowComponent).then(() => {
          const factory = this.componentFactoryResolver.resolveComponentFactory(FollowOnWorkflowComponent);
          const componentRef = factory.create(this.container.parentInjector);
          componentRef.instance.customWorkflowId = this.data;
          this.container.insert(componentRef.hostView);
          componentRef.instance.closeEvent.subscribe(() => {
            this.closeEvent.emit();
          });
        });
        break;
      }
      case 4: {
        this.moduleLoadService.loadModule(ParametersConfigurationComponent).then(() => {
          const factory = this.componentFactoryResolver.resolveComponentFactory(ParametersConfigurationComponent);
          const componentRef = factory.create(this.container.parentInjector);
          componentRef.instance.overview = { type: 'overview' };
          componentRef.instance.data = { isOverview: true, customWorkflowId: this.data };
          this.container.insert(componentRef.hostView);
          componentRef.instance.closeEvent.subscribe(() => {
            this.closeEvent.emit();
          });
        });
        break;
      }
    }
  }
  setSelectedStyleClass(rank: number) {
    this.asideItems.map((item) => {
      this.asideItems.indexOf(item) == rank ? (item.styleClass = 'selectedMenu') : (item.styleClass = '');
    });
  }
}
