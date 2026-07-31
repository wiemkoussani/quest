import {
  Component,
  OnInit,
  ViewChild,
  Input,
  ViewContainerRef,
  ComponentFactoryResolver,
  AfterViewInit,
  ViewChildren,
  QueryList,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { PlannedProcessComponent } from './planned-process/planned-process.component';
import { ExtraProcessComponent } from './extra-process/extra-process.component';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-deal-process',
  templateUrl: './deal-process.component.html',
  styleUrls: ['./deal-process.component.css'],
})
export class DealProcessComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChildren('plannedProcessComponent', { read: ViewContainerRef }) plannedComponentRef: QueryList<ViewContainerRef>;
  @ViewChildren('extraProcessComponent', { read: ViewContainerRef }) extraComponentRef: QueryList<ViewContainerRef>;
  @Input() deal: { id: number; name: string };
  tabIndexToInsertComponentMethod: Map<number, any> = new Map();
  isMcp: boolean = false;
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.tabIndexToInsertComponentMethod.set(0, this.insertPlannedProcessComponent);
    this.tabIndexToInsertComponentMethod.set(1, this.insertExtraProcessComponent);
  }

  ngAfterViewInit(): void {
    this.tabIndexToInsertComponentMethod.get(0)();
  }
  onTabChange(event) {
    this.tabIndexToInsertComponentMethod.get(event.index)();
  }
  insertPlannedProcessComponent = () => {
    this.plannedComponentRef.get(0).detach();
    const plannedProcessFactory = this.componentFactoryResolver.resolveComponentFactory(PlannedProcessComponent);
    const plannedProcessComponent = plannedProcessFactory.create(this.plannedComponentRef.get(0).parentInjector);
    plannedProcessComponent.instance.deal = this.deal;
    plannedProcessComponent.instance.data = this.data;
    this.plannedComponentRef.get(0).insert(plannedProcessComponent.hostView);
  };
  insertExtraProcessComponent = () => {
    this.extraComponentRef.get(0).detach();
    const extraProcessFactory = this.componentFactoryResolver.resolveComponentFactory(ExtraProcessComponent);
    const extraProcessComponent = extraProcessFactory.create(this.extraComponentRef.get(0).parentInjector);
    extraProcessComponent.instance.deal = this.deal;
    extraProcessComponent.instance.data = this.data;
    this.extraComponentRef.get(0).insert(extraProcessComponent.hostView);
  };
}
