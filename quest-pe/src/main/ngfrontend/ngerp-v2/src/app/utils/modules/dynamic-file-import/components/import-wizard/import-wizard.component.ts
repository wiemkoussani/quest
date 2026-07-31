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
import { ImportMatchingComponent } from '../import-matching/import-matching.component';
import { ImportPreviewComponent } from '../import-preview/import-preview.component';
import { ImportValidationComponent } from '../import-validation/import-validation.component';
import { Window, ConfirmationDialogService } from 'window-lib';
import { DynamicImportData } from '../../models/dynamicImportData';
import { DynamicImportService } from '../../services/dynamic-import.service';

@Component({
  selector: 'app-import-wizard',
  templateUrl: './import-wizard.component.html',
  styleUrls: ['./import-wizard.component.css'],
})
export class ImportWizardComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  steps: any;
  active = 0;
  currentComponent: ComponentRef<any>;
  componentStepList: { component: any; componentRef: ComponentRef<{}>; label: string; initiated: boolean }[] = [];
  isMatchingChanged: boolean = false;
  closing: boolean = false;

  constructor(
    private cfr: ComponentFactoryResolver,
    private confirmationDialogService: ConfirmationDialogService,
    private dynamicImportService: DynamicImportService,
    private translateService: TranslateService,
  ) {
    super();
    this.componentStepList = [];
  }

  ngOnInit() {
    if (this.data.type !== 'NOTICE' && this.data.type !== 'SHAREHOLDING') {
      this.componentStepList.push({
        component: ImportMatchingComponent,
        componentRef: null,
        label: 'Import Matching',
        initiated: false,
      });
    }
    this.componentStepList.push({
      component: ImportPreviewComponent,
      componentRef: null,
      label: 'Import Preview',
      initiated: false,
    });
    this.componentStepList.push({
      component: ImportValidationComponent,
      componentRef: null,
      label: 'Import Validation',
      initiated: false,
    });
    this.steps = this.componentStepList;
  }

  ngAfterViewInit() {
    setTimeout(() => {
      this.currentComponent = this.inject(this.componentStepList[this.active]);
      if (this.data.type && this.data.type === 'NOTICE') {
        this.currentComponent.instance.getNoticeTemplateFromFile();
      } else if (this.data.type && this.data.type === 'SHAREHOLDING') {
        this.currentComponent.instance.getShareHoldingTemplate();
      }
    }, 500);
  }

  previous() {
    if (this.currentComponent.componentType == ImportValidationComponent) {
      this.active--;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
      this.currentComponent.instance.downloadTemplate();
    } else if (this.currentComponent.componentType == ImportPreviewComponent) {
      this.currentComponent.instance.saveTemplateFromWorkbook().then((value) => {
        this.active--;
        this.currentComponent = this.inject(this.componentStepList[this.active]);
      });
    } else {
      this.active--;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
    }
  }

  next() {
    if (this.currentComponent.componentType == ImportMatchingComponent) {
      if (!this.currentComponent.instance.isMatchingCorrect()) {
        this.confirmationDialogService.displayAlertModal(
          'Matching incorrect ! All selected fields must have a matching field.',
        );
        return;
      }
      this.doMatching();
      this.active++;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
      this.currentComponent.instance.getTemplate(this.isMatchingChanged);
    } else if (this.currentComponent.componentType == ImportPreviewComponent) {
      this.currentComponent.instance.saveTemplateFromWorkbook().then((value) => {
        this.active++;
        this.currentComponent = this.inject(this.componentStepList[this.active]);
        this.currentComponent.instance.getEntities();
      });
    } else {
      this.active++;
      this.currentComponent = this.inject(this.componentStepList[this.active]);
    }
  }

  doMatching() {
    this.currentComponent.instance.getMatchingInfo();
    this.isMatchingChanged = this.currentComponent.instance.getMatchingChanged();
    this.currentComponent.instance.setMatchingChanged();
  }

  save() {
    this.currentComponent.instance.openSaveWindow().then((close) => {
      if (close) {
        this.closing = true;
        this.dataChangeEvent.emit(true);
        this.closeEvent.emit();
      }
    });
  }

  stepChangedHandler(step: any) {
    // this.currentComponent = this.inject(step);
    // this.active = this.componentStepList.indexOf(step);
  }

  inject(step: {
    component: any;
    componentRef: ComponentRef<{}>;
    label: string;
    initiated: boolean;
  }): ComponentRef<{}> {
    if (this.container != undefined) {
      // this.container.clear();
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

  closeWindow() {
    if (this.data.taskId == -1) {
      this.deleteImportFiles(this.data.fileId, this.data.templateId);
    }
    this.closing = true;
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }

  deleteImportFiles(fileId: number, templateId: number) {
    this.dynamicImportService.deleteImportFiles(fileId, templateId).subscribe(
      (res) => {},
      (err) => {},
    );
  }

  ngOnDestroy() {
    if (!this.closing) {
      if (this.data.taskId == -1) {
        this.deleteImportFiles(this.data.fileId, this.data.templateId);
      }
      this.dataChangeEvent.emit(true);
      this.closeEvent.emit();
    }
  }
}
