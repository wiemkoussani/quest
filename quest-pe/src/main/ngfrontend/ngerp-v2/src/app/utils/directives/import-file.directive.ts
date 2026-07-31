import {
  Directive,
  ViewContainerRef,
  ComponentFactoryResolver,
  Input,
  NgModule,
  Output,
  EventEmitter,
} from '@angular/core';
import { ImportFileComponent } from '../components/import-file/import-file.component';
import { ImportService } from '../services/import.service';
import { WindowService, WindowConfigService } from 'window-lib';
import { DynamicImportService } from '../modules/dynamic-file-import/services/dynamic-import.service';

@Directive({
  selector: '[appImportFile]',
})
export class ImportFileDirective {
  @Output() refresh: EventEmitter<any> = new EventEmitter<any>();
  importFileComponent: ImportFileComponent;
  importService: ImportService;
  dynamicImportService: DynamicImportService;
  windowService: WindowService;
  windowConfigService: WindowConfigService;

  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    this.importFileComponent = new ImportFileComponent(
      this.importService,
      this.windowService,
      this.windowConfigService,
    );
    const importFileFactory = this.cfr.resolveComponentFactory(ImportFileComponent);
    const importFileComponentRef = this.container.createComponent(importFileFactory);
    this.importFileComponent = importFileComponentRef.instance;
    this.importFileComponent.refresh.subscribe((res) => {
      this.refresh.emit(true);
    });
  }

  @Input() set type(type) {
    console.log(type);
    this.importFileComponent.type = type;
  }

  @Input() set dynamic(dynamic) {
    console.log(dynamic);
    this.importFileComponent.isDynamic = dynamic;
  }

  @Input() set data(data) {
    console.log(data);
    this.importFileComponent.shareHoldingData = data;
  }

  @Input() set category(cat) {
    console.log(cat);
    this.importFileComponent.category = cat;
  }

  @Input() set companyId(id) {
    console.log(id);
    this.importFileComponent.companyId = id;
  }

  @Input() set filter(filter) {
    console.log(filter);
    this.importFileComponent.filter = filter;
  }
}

@NgModule({
  declarations: [ImportFileDirective],
  exports: [ImportFileDirective],
})
export class ImportFileDirectiveModule {}
