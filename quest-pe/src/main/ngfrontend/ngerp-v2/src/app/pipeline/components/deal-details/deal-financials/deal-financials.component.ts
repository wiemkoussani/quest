import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CompanyMetricsComponent } from '../../../../deliverables/components/company-metrics/company-metrics.component';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { MenuItem } from 'primeng/api';
import { MenuItemConfig } from '../../../../utils/models/menu-item-config';
import { TranslateService } from '@ngx-translate/core';
import { CustomSectionDetails, CustomTabView } from 'models-lib';
import { CustomDynamicTabViewComponent } from 'form-builder-lib';
import { Util } from 'window-lib';

@Component({
  selector: 'app-deal-financials',
  templateUrl: './deal-financials.component.html',
  styleUrls: ['./deal-financials.component.css'],
})
export class DealFinancialsComponent extends AuditComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @Output() submittedFormUpdated = new EventEmitter();

  customSection: CustomSectionDetails;
  hasUpdateAccess: boolean = true;
  items: MenuItem[] = [];
  translateData: any;
  selectedElement: number = 0;

  constructor(
    private moduleLoadService: ModuleLoadService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private componentFactoryResolver: ComponentFactoryResolver,
    private translateService?: TranslateService,
  ) {
    super(sharedService);
    translateService.get('METRICS').subscribe((res) => {
      this.translateData = res;
    });
  }

  async ngOnInit(): Promise<void> {
    await this.initButtons();
    this.insertCompanyMetricsComponent();
  }

  private addDynamicCustomTabViews() {
    for (let tabView of this.customSection.customTabViews) {
      if (tabView.isDynamicTabView)
        this.items.push(
          new MenuItemConfig('', tabView.tabViewName, false, true, false, '', () =>
            this.createCustomDynamicTabView(tabView),
          ),
        );
    }
  }

  async createCustomDynamicTabView(tabView: CustomTabView) {
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const dynamicTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomDynamicTabViewComponent);
    const customDynamicTabViewComponent: ComponentRef<CustomDynamicTabViewComponent> = dynamicTabViewFactory.create(
      this.container.parentInjector,
    );
    customDynamicTabViewComponent.instance.data = {
      ...Util.copy(this.data.deal),
      readOnly: this.data.readOnly || !this.hasUpdateAccess,
      audit: this.data.audit,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      customSectionName: this.customSection.sectionName,
      field: this.data.field,
    };
    customDynamicTabViewComponent.instance.customTabView = tabView;
    customDynamicTabViewComponent.instance.submittedFormUpdated.subscribe((submittedForm) => {
      this.data.deal.submittedForm = submittedForm;
      this.submittedFormUpdated.emit(submittedForm);
    });
    this.container.insert(customDynamicTabViewComponent.hostView);
  }
  async initButtons() {
    this.items = [
      new MenuItemConfig('', this.translateData.LIST, false, true, false, '', () =>
        this.insertCompanyMetricsComponent(),
      ),
    ];
    this.addDynamicCustomTabViews();
  }
  insertCompanyMetricsComponent() {
    this.moduleLoadService.loadModule(CompanyMetricsComponent).then(() => {
      this.container.clear();
      const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyMetricsComponent);
      const metricListComponent = metricListFactory.create(this.container.parentInjector);
      this.data.isDisabledHeader = this.items.length > 1;
      metricListComponent.instance.data = this.data;
      metricListComponent.instance.data.relatedTo = 'Financials';
      metricListComponent.instance.selectedCategory = 'Financial';
      metricListComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      metricListComponent.instance.viewInitialized.subscribe(() => {
        metricListComponent.instance.showExcelAndTableMode('excelMode');
      });
      this.container.insert(metricListComponent.hostView);
    });
  }
  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
}
