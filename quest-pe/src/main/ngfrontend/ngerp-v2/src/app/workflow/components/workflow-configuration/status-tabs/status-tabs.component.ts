import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { StatusComponent } from '../../../../status/components/status/status.component';
import { CompanyStatusComponent } from '../../company-status/company-status.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-status-tabs',
  templateUrl: './status-tabs.component.html',
  styleUrls: ['./status-tabs.component.css'],
})
export class StatusTabsComponent extends Window implements OnInit {
  @ViewChild('dealStatusContainerRef', { read: ViewContainerRef, static: true })
  dealStatusContainerRef: ViewContainerRef;
  @ViewChild('dealStatusDeprecatedContainerRef', { read: ViewContainerRef, static: true })
  dealStatusDeprecatedContainerRef: ViewContainerRef;
  @ViewChild('companyStatusContainerRef', { read: ViewContainerRef, static: true })
  companyStatusContainerRef: ViewContainerRef;
  @ViewChild('statusParametersContainerRef', { read: ViewContainerRef, static: true })
  statusParametersContainerRef: ViewContainerRef;
  customWorkflowId: number;
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
  ) {
    super();
  }

  ngOnInit() {
    this.onTabChange({ index: 0 });
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.dealStatusDeprecatedContainerRef.clear();
        this.moduleLoadService.loadModule(StatusComponent).then(() => {
          const factory = this.componentFactoryResolver.resolveComponentFactory(StatusComponent);
          const componentRef = factory.create(this.dealStatusDeprecatedContainerRef.parentInjector);
          componentRef.instance.customWorkflowId = this.customWorkflowId;
          componentRef.instance.closeEvent.subscribe(() => {
            this.closeEvent.emit();
          });
          this.dealStatusDeprecatedContainerRef.insert(componentRef.hostView);
        });
        break;
      }
    }
  }
}
