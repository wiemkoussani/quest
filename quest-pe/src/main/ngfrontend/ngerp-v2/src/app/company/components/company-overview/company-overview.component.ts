import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  QueryList,
  ViewChildren,
  ViewContainerRef,
  AfterViewInit,
} from '@angular/core';
import { isNil } from 'lodash';
import {
  CompanyDetails,
  CustomSectionDetails,
  DealDetails,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { Observable, Subject, takeUntil } from 'rxjs';
import { CompanyService } from '../../services/company.service';
import { CompanyDashboardComponent } from '../company-dashboard/company-dashboard.component';
import { EditCompanyDetailsComponent } from '../edit-company-details/edit-company-details.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { DocumentsService } from '../../../documents/services/documents.service';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-company-overview',
  templateUrl: './company-overview.component.html',
  styleUrls: ['./company-overview.component.css'],
})
export class CompanyOverviewComponent implements OnInit, AfterViewInit, OnDestroy {
  @Input() data: any;
  @Input() accessRightsViewSet: any;
  @Input() customSection!: CustomSectionDetails;
  @Input() accessRightsEditSet: any;
  @Output() spinnerLoading = new EventEmitter<boolean>();
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  /*  tabs  */
  tabs = [
    { key: 'overview', label: ' ', icon: 'pi pi-home' },
    { key: 'edit', label: 'Edit company profile', icon: 'pi pi-pencil' },
  ];

  selectedElement = 0;

  @ViewChildren('tabContainer', { read: ViewContainerRef })
  tabContainers!: QueryList<ViewContainerRef>;

  /*  states  */
  canUpdateOwner = false;
  relatedTo: any;
  fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;

  private destroy$ = new Subject<void>();

  constructor(
    private cfr: ComponentFactoryResolver,
    private companyService: CompanyService,
    private moduleLoadService: ModuleLoadService,
    private documentService: DocumentsService,
    private globalMessageService: GlobalMessageService,
  ) {}

  /*  lifecyle  */
  async ngOnInit(): Promise<void> {
    this.spinnerLoading.emit(true);

    if (this.data?.id) {
      try {
        const res = await this.companyService.checkCompanyOwner(this.data.id).toPromise();
        this.canUpdateOwner = !!res?.canUpdateOwner;
      } catch (e) {
        console.error(e);
      }
    }

    this.spinnerLoading.emit(false);
  }

  ngAfterViewInit(): void {
    setTimeout(() => this.onTabChange({ index: 0 }));
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /*  the tab handler */
  onTabChange(e: any): void {
    this.selectedElement = e.index;

    const containers = this.tabContainers.toArray();
    const container = containers[e.index];
    if (!container) return;

    // Clear ALL tab containers
    containers.forEach((c) => c.clear());

    const tabKey = this.tabs[e.index].key;

    if (tabKey === 'overview') this.loadOverview(container);
    if (tabKey === 'edit') this.loadEdit(container);
  }

  /*  dashboard Overview */
  private loadOverview(container: ViewContainerRef): void {
    if (!this.data?.id) return;

    const factory = this.cfr.resolveComponentFactory(CompanyDashboardComponent);
    const ref = container.createComponent(factory);

    ref.instance.data = { ...this.data };
    ref.instance.accessRightsViewSet = this.accessRightsViewSet;
  }

  /*  edit Overview */
  private loadEdit(container: ViewContainerRef): void {
    if (!this.data?.id) return;

    this.getCompanyAtSpecificRevision(this.data.id, this.data.revisionId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((res) => this.createEditComponent(container, res));
  }

  private createEditComponent(container: ViewContainerRef, res: any): void {
    this.moduleLoadService.loadModule(EditCompanyDetailsComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(EditCompanyDetailsComponent);
      const ref = container.createComponent(factory);

      const documentSource = this.documentService.findBySectionName([], 'COMPANY.COMPANY_ITEMS.PROFILE');

      const data: any = {
        data: {
          ...this.data,
          companyId: this.data.id,
          hasUpdateAccess: this.data.hasUpdateAccess,
          canUpdateOwner: this.canUpdateOwner,
          documentSource,
          relatedToEntity: this.relatedTo,
        },
      };
      this.setComponentReadOnly(data, 'COMPANY_PROFILE');
      ref.instance.data = data;
      ref.instance.data.deal = new DealDetails();
      ref.instance.data.editCompanyProfileMode = true;
      ref.instance.data.company = new CompanyDetails();
      ref.instance.data.company.convertToCompany(res);
      ref.instance.data.isFillMandatoryMode = false;
      ref.instance.data.fromTaskOpportunity = false;
      ref.instance.data.countriesOfOperations = res.countriesOfOperations;
      ref.instance.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;

      ref.instance.closeEvent.pipe(takeUntil(this.destroy$)).subscribe(() => this.closeEvent.emit());

      ref.instance.companyUpdated.pipe(takeUntil(this.destroy$)).subscribe(() => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.COMPANY,
        );
        this.dataChangeEvent.emit('save');
        this.closeEvent.emit();
      });

      ref.instance.spinnerLoading
        .pipe(takeUntil(this.destroy$))
        .subscribe((loading) => this.spinnerLoading.emit(loading));
    });
  }

  /*  helpers  */
  private getCompanyAtSpecificRevision(id: number, revisionId?: number): Observable<any> {
    if (isNil(revisionId)) return this.companyService.getCompany(id);
    return this.companyService.getCompanyAtSpecificRevision(id, revisionId);
  }

  setComponentReadOnly(data, componentName) {
    data.audit = false;
    const revisionReadOnly = this.data?.readOnly === true;
    const accessReadOnly = this.isComponentReadOnly(componentName);

    data.isReadOnlyAccessRights = revisionReadOnly || accessReadOnly;
    data.field = 'company';
  }
  private isComponentReadOnly(componentName: string): boolean {
    return this.data?.id != null ? !this.accessRightsEditSet.includes(componentName) : false;
  }
}
