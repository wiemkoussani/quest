import { Component, ComponentFactoryResolver, OnInit, ViewChild } from '@angular/core';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { InvestorVehicleDTO } from '../../models/investor-vehicle-dto';
import { INVESTOR_DETAILS_CONFIG, TableConfig, VEHICLE_CONFIG } from '../../investors.config';
import { ContentUtil, FilterService, TableDirective } from 'utils-lib';
import { TableUtil } from '../../../utils/models/table-util';
import { Observable, Subject } from 'rxjs';
import { UntypedFormBuilder } from '@angular/forms';
import { InvestorsService } from '../../services/investors.service';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  PageQuery,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

import { InvestorVehicleFilter } from '../../models/investor-vehicle-filter';
import { AddVehicleComponent } from '../investor-details/funds/add-vehicule/add-vehicle.component';
import { InvestorDetailsComponent } from '../investor-details/investor-details.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { UsersService } from '../../../user-management/services/users.services';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { takeUntil } from 'rxjs/operators';
import { isNil } from 'lodash';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TranslateService } from '@ngx-translate/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-investor-vehicles',
  templateUrl: './investor-vehicles.component.html',
  styleUrls: ['./investor-vehicles.component.css'],
})
export class InvestorVehiclesComponent extends Window implements OnInit {
  @ViewChild('countryTreeComponent') countryTreeComponent!: CountryTreeComponent;
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;

  tableDirective: TableDirective;
  investorVehiclesList: InvestorVehicleDTO[] = [];
  addDisabled: boolean = false;
  investorTypes: any[] = [];
  parentInvestors: any[] = [];
  displaySearch: boolean = false;
  filterForm = this.fb.group({
    types: [[]],
    locations: [[]],
    parentInvestors: [[]],
    ruleId: -1,
    applyAccessRights: true,
  });
  investorVehicleFilter: InvestorVehicleFilter;
  tableUtil = new TableUtil(
    this.investorsService.loadInvestorVehicles,
    this.investorsService.getInvestorVehiclesTableColumns,
    TableConfig.vehicleConverter,
    TableConfig.getVehicleFieldMapping(),
  );
  uploadOn: boolean = false;
  ID: string;
  destroyed$: Subject<{}> = new Subject();
  addVehicleComponent: DynamicWindowComponent;
  items: any;
  vehicleTemplates: TableColumn[] = [];
  translateData;
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'types', isPresent: false, value: 'Types', content: [], field: 'value' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'name' },
    { name: 'parentInvestors', isPresent: false, value: 'Parent Investors', content: [], field: 'name' },
  ];
  currentSavedSearchName = '';
  protected readonly ContentUtil = ContentUtil;

  constructor(
    private fb: UntypedFormBuilder,
    private filterCalculatorService: FilterCalculatorService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    public investorsService: InvestorsService,
    private windowService: WindowService,
    private resolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    public globalDeleteService: GlobalDeleteService,
    public featureToggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translateService: TranslateService,
    private userService: UsersService,
    private accessRightService: AccessRightsService,
    private scrollUpService: ScrollUpService,
  ) {
    super();
    this.ID = this.generateID();
    this.getTranslation();
  }

  ngOnInit(): void {
    this.vehicleTemplates = TableConfig.getInvestorVehiclesTableColumns(this.translateService);
    this.initButtons();
    this.initializeFilter();
    this.investorsService.getInvestorFundsVehiclesParameters().subscribe((res) => {
      this.investorTypes = res.vehicleType;
      this.parentInvestors = res.investors;
    });
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
  }

  getTranslation() {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.translateData = res;
    });
  }

  onFilterClick() {
    this.updateQTableFilter(new InvestorVehicleFilter(this.filterForm.value));
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  initializeFilter() {
    if (!isNil(this.data.ruleId)) {
      this.filterForm.patchValue({ ruleId: this.data.ruleId });
      this.filterForm.patchValue({ applyAccessRights: this.data.applyAccessRights });
    }
    this.investorVehicleFilter = new InvestorVehicleFilter(this.filterForm.value);
    this.investorsService.investorVehiclesFilter.next(new InvestorVehicleFilter(this.filterForm.value));
  }

  onResetFilter() {
    this.cleanForm();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
    this.updateQTableFilter(this.investorVehicleFilter);
    this.closeFilterSideBar();
    this.reloadTable();
  }

  addInvestorVehicle() {
    let windowConf = { ...VEHICLE_CONFIG };
    let owners: any[] = [];
    this.userService.getCurrentUser().subscribe((res) => {
      owners.push(res);
      windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addVehicle;
      this.windowService
        .openWindowDeprecated(AddVehicleComponent, { isGlobal: true, owners }, windowConf)
        .then((addWindow) => {
          this.addVehicleComponent = addWindow;
          addWindow.onClose.subscribe(() => {
            this.tableDirective.reloadPage();
          });
        });
    });
  }

  async editInvestorVehicle(investor) {
    await this.setInvestorVehicleAccessRightsPermissions(investor);
    if (investor.permissionLevel > 1) {
      this.openInvestorDetailsWindow(investor);
    } else {
      return this.confirmationDialogService.displayAlertModal(this.translateData.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  async setInvestorVehicleAccessRightsPermissions(investor) {
    if (!investor.permissionLevel || investor.permissionLevel == 0) {
      await this.getPrivilegeSets(investor.id)
        .toPromise()
        .then((res) => {
          investor.permissionLevel = res.level;
          investor.viewSet = res.viewSet;
          investor.editSet = res.editSet;
        });
    }
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('vehicle', id);
  }

  openInvestorDetailsWindow(investorVehicle: InvestorVehicleDTO) {
    let windowConf = { ...INVESTOR_DETAILS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.editInvestor;
    this.windowService
      .openWindowDeprecated(
        InvestorDetailsComponent,
        { isInvestorVehicle: true, investorVehicle, ...investorVehicle },
        this.windowConfigService.createConfig(windowConf, investorVehicle.name),
      )
      .then((window) => {
        window.onClose.subscribe(() => {
          this.tableDirective.reloadPage();
        });
      });
  }
  removeVehicle(vehicle) {
    this.investorsService.removeInvestorFundVehicle(vehicle.id).subscribe(
      () => {
        this.investorsService.investorVehiclesFilter.next(this.investorVehicleFilter);
        this.tableDirective.reloadPage();
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.VEHICLE,
        );
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Delete,
          EntityEnum.VEHICLE,
        );
      },
    );
  }

  export() {
    let pageQuery = new PageQuery(1, 20, 0);
    pageQuery.setFields(
      this.tableDirective.sortField,
      this.tableDirective.sortOrder,
      this.tableDirective.groupByField,
      this.tableDirective.searchTerm,
    );
    this.investorsService.exportInvestors(pageQuery);
  }

  generateID() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }

  viewHistory(investorVehicle: InvestorVehicleDTO) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: investorVehicle, entityName: EntityAuditEnum.VEHICLE, isInvestorVehicle: true };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.locations);
    this.updateSavedSearchInfoName(savedForm.name);
    this.filterForm.patchValue(savedForm.formPatcher);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  getVehicleCountries(vehicle: any) {
    let res: any[] = [];
    if (vehicle.addresses != null)
      vehicle.addresses.forEach((address) => {
        if (!isNil(address.country)) res.push(address.country);
      });
    return res;
  }
  closeFilterSideBar() {
    this.displaySearch = false;
  }
  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.VEHICLE)
            .subscribe(),
      },
    ];
  }

  async showPanel(event, overlaypanel: OverlayPanel, investorVehicle) {
    await this.setInvestorVehicleAccessRightsPermissions(investorVehicle);
    overlaypanel.toggle(event);
  }

  isInvestorVehicleDeletable(investorVehicle): boolean {
    return investorVehicle.permissionLevel === 4;
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private updateQTableFilter(value: any) {
    this.investorsService.investorVehiclesFilter.next(value);
  }

  private cleanForm() {
    this.filterForm.patchValue({ types: [], locations: [], parentInvestors: [] });
    this.countryTreeComponent.resetTree();
  }

  private updateSavedSearchInfoName(s: string) {
    this.currentSavedSearchName = s;
  }
}
