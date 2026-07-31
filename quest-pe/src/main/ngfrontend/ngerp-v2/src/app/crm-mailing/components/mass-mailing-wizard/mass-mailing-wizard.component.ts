import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  Input,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { Window, ConfirmationDialogService } from 'window-lib';
import { ContactMailingListComponent } from '../contact-mailing-list/contact-mailing-list.component';
import { TemplateListComponent } from '../template-list/template-list.component';
import { MailConfigComponent } from '../mail-config/mail-config.component';

@Component({
  selector: 'app-mass-mailing-wizard',
  templateUrl: './mass-mailing-wizard.component.html',
  styleUrls: ['./mass-mailing-wizard.component.css'],
})
export class MassMailingWizardComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true })
  container: ViewContainerRef;
  steps: any;
  active = 0;
  currentComponent: ComponentRef<any>;
  @Input() data: any;
  componentStepList: {
    component: any;
    componentRef: ComponentRef<{}>;
    label: string;
    initiated: boolean;
  }[] = [];

  constructor(
    private cfr: ComponentFactoryResolver,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
  ) {
    super();
    this.componentStepList = [];
  }

  ngOnInit() {
    this.componentStepList.push({
      component: ContactMailingListComponent,
      componentRef: null,
      label: 'Mailing Contact List',
      initiated: false,
    });
    this.componentStepList.push({
      component: TemplateListComponent,
      componentRef: null,
      label: 'Template List',
      initiated: false,
    });
    this.componentStepList.push({
      component: MailConfigComponent,
      componentRef: null,
      label: 'Mail Config',
      initiated: false,
    });
    this.steps = this.componentStepList;
  }

  ngAfterViewInit() {
    this.currentComponent = this.inject(this.componentStepList[this.active]);
  }

  inject(step: {
    component: any;
    componentRef: ComponentRef<{}>;
    label: string;
    initiated: boolean;
  }): ComponentRef<{}> {
    if (this.container != undefined) {
      this.container.detach();
      if (step.initiated) {
        const component: ComponentRef<any> = step.componentRef;
        this.container.insert(component.hostView);
        return component;
      }
      const factory = this.cfr.resolveComponentFactory(step.component);
      const component: ComponentRef<any> = factory.create(this.container.parentInjector);
      component.instance.data = this.data;
      this.container.insert(component.hostView);
      step.initiated = true;
      step.componentRef = component;
      return component;
    }
  }

  stepChangedHandler(step: any) {
    // this.currentComponent = this.inject(step);
    // this.active = this.componentStepList.indexOf(step);
  }

  previous() {
    if (this.currentComponent.componentType == MailConfigComponent) {
      this.active--;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
    } else if (this.currentComponent.componentType == TemplateListComponent) {
      this.active--;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
    }
  }

  next() {
    if (this.currentComponent.componentType == ContactMailingListComponent) {
      this.data.contactIds = this.currentComponent.instance.getSelectedContactsIds();
      this.active++;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
      this.data.readOnly = true;
    } else if (this.currentComponent.componentType == TemplateListComponent) {
      this.data.templateId = this.currentComponent.instance.selectInWizard();
      this.active++;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
      this.currentComponent.instance.initializeConfig();
    }
  }

  closeWindow() {
    this.closeEvent.emit();
  }

  sendEmail() {
    if (this.currentComponent.instance.subject) {
      this.confirmationDialogService
        .displayConfirmModal(
          `Are you sure you want to send this email '${this.currentComponent.instance.template?.name}' to ${this.currentComponent.instance.contactString} ?`,
        )
        .subscribe(() => {
          this.currentComponent.instance.sendEmail();
          this.closeEvent.emit();
        });
    }
  }

  disableNext() {
    if (
      (this.currentComponent?.componentType == ContactMailingListComponent &&
        this.currentComponent?.instance?.checkContactList?.every((isChecked) => !isChecked)) ||
      (this.currentComponent?.componentType == TemplateListComponent &&
        this.currentComponent?.instance?.selectedTemplateId == null)
    ) {
      return true;
    }
    return false;
  }
}
