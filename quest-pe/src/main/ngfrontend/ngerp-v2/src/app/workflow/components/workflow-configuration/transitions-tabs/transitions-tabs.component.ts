import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TransitionsComponent } from '../../transitions/transitions.component';
import { ValidatorsComponent } from '../../validators/validators.component';
import { MondatoryFieldsComponent } from '../../mondatory-fields/mondatory-fields.component';
import { ProcessComponent } from '../../process/process.component';
import { Window } from 'window-lib';

@Component({
  selector: 'app-transitions-tabs',
  templateUrl: './transitions-tabs.component.html',
  styleUrls: ['./transitions-tabs.component.css'],
})
export class TransitionsTabsComponent extends Window implements OnInit {
  @ViewChild('transitionsContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  transitionsContainerRef: ViewContainerRef;
  @ViewChild('validatorsContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  validatorsContainerRef: ViewContainerRef;
  @ViewChild('processContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  processContainerRef: ViewContainerRef;
  customWorkflowId: number;
  data: any = null;
  workflowDefinitionId: number;
  isWorkflowOverwriteMode: boolean = false;
  @Output() closeEvent = new EventEmitter();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit() {
    this.isWorkflowOverwriteMode = this.data != null;
    if (this.isWorkflowOverwriteMode) {
      this.workflowDefinitionId = this.data.workflowDefinitionId;
      this.customWorkflowId = this.data.customWorkflowId;
    }
    this.onTabChange({ index: 0 });
  }

  onTabChange(event: any) {
    switch (event.index) {
      case 0: {
        this.transitionsContainerRef.clear();
        const factory = this.componentFactoryResolver.resolveComponentFactory(TransitionsComponent);
        const componentRef = factory.create(this.transitionsContainerRef.parentInjector);
        componentRef.instance.customWorkflowId = this.customWorkflowId;
        componentRef.instance.workflowDefinitionId = this.workflowDefinitionId;
        componentRef.instance.isWorkflowOverwriteMode = this.isWorkflowOverwriteMode;
        componentRef.instance.data = this.data;
        componentRef.instance.closeEvent.subscribe(() => this.closeEvent.emit());
        this.transitionsContainerRef.insert(componentRef.hostView);
        break;
      }
      case 1: {
        this.validatorsContainerRef.clear();
        const factory = this.componentFactoryResolver.resolveComponentFactory(ValidatorsComponent);
        const componentRef = factory.create(this.validatorsContainerRef.parentInjector);
        componentRef.instance.customWorkflowId = this.customWorkflowId;
        componentRef.instance.workflowDefinitionId = this.workflowDefinitionId;
        componentRef.instance.isWorkflowOverwriteMode = this.isWorkflowOverwriteMode;
        componentRef.instance.data = this.data;
        componentRef.instance.closeEvent.subscribe(() => this.closeEvent.emit());
        this.validatorsContainerRef.insert(componentRef.hostView);
        break;
      }
      case 2: {
        this.processContainerRef.clear();
        const factory = this.componentFactoryResolver.resolveComponentFactory(ProcessComponent);
        const componentRef = factory.create(this.processContainerRef.parentInjector);
        componentRef.instance.customWorkflowId = this.customWorkflowId;
        componentRef.instance.workflowDefinitionId = this.workflowDefinitionId;
        componentRef.instance.isWorkflowOverwriteMode = this.isWorkflowOverwriteMode;
        componentRef.instance.data = this.data;
        componentRef.instance.closeEvent.subscribe(() => this.closeEvent.emit());
        this.processContainerRef.insert(componentRef.hostView);
        break;
      }
    }
  }
}
