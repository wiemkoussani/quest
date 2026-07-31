import { TranslateService } from '@ngx-translate/core';
import { Component, ElementRef, OnDestroy, OnInit, Renderer2, ViewChild } from '@angular/core';
import { InvestorsService } from '../../../../services/investors.service';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddVehicleComponent } from '../add-vehicule/add-vehicle.component';
import { isNil, isUndefined } from 'lodash';
import { Table } from 'primeng/table';
import { noop, Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { INVESTOR_DETAILS_CONFIG, VEHICLE_CONFIG } from '../../../../investors.config';
import { AuditComponent, FilterService } from 'utils-lib';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';
import { AuditsService } from '../../../../../utils/services/audits.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { SearchService } from '../../../../../utils/services/search.service';
import { InvestorDetailsComponent } from '../../investor-details.component';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';
import { GlobalDeleteService } from '../../../../../utils/services/global-delete.service';
import { UsersService } from '../../../../../user-management/services/users.services';

@Component({
  selector: 'funds-vehicles',
  templateUrl: './funds-vehicles.component.html',
  styleUrls: ['./funds-vehicles.component.css'],
})
export class FundsVehiclesComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('newVehicleName', { static: true }) newVehicleInput: any;

  id: number;
  vehicleId: number;
  vehiclesList: any[] = [];
  totalRecords: number;
  dataTranslate;

  cols: any[] = [];

  addVehicleComponent: DynamicWindowComponent;
  filterWord: string;
  filterFields: any[] = ['name', 'type.value'];
  hasUpdateAccess: boolean;
  @ViewChild('dt', { static: false }) vehiclesTable: Table;
  private destroyed$: Subject<{}> = new Subject();

  constructor(
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private investorsService: InvestorsService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private translateService: TranslateService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    public searchService: SearchService,
    public globalDeleteService: GlobalDeleteService,
    private userService: UsersService,
  ) {
    super(sharedAuditService);
    this.investorsService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.closeWindow();
        this.getInvestorFundsVehicles();
      });

    this.investorsService
      .getCloseWindowNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe((destination) => {
        if (destination == 'vehicle') {
          this.closeWindow();
        }
      });
  }

  ngOnInit(): void {
    this.translateService.get('VEHICLES').subscribe((res) => {
      this.cols.push({ header: res.NAME }, { header: res.TYPE });
    });
    this.getInvestorFundsVehicles();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.getInvestorFundsVehicles();
      });
  }

  getInvestorFundsVehicles() {
    this.getInvestorVehicles(this.id, this.data.revisionId).subscribe((res) => {
      this.vehiclesList = res['results'];
      this.totalRecords = res['count'];
      if (this.vehiclesTable) this.vehiclesTable.first = 0;
    });
  }
  getInvestorVehicles(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.investorsService.getInvestorFundsVehicles(id, revisionId);
    }
    return this.investorsService.getInvestorFundsVehiclesAtSpecificRevision(id, revisionId);
  }

  addVehicle() {
    let windowConf = { ...VEHICLE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addVehicle;
    this.closeWindow();
    let owners: any[] = [];

    this.userService.getCurrentUser().subscribe((res) => {
      owners.push(res);
      this.searchService.getAfricinvestEntitySummaryById(this.id).subscribe((res) => {
        let data: any = {};
        data.parentInvestor = res;
        data.fromInvestor = true;
        data.owners = owners;
        this.windowService.openWindowDeprecated(AddVehicleComponent, data, windowConf).then((addWindow) => {
          this.addVehicleComponent = addWindow;
          addWindow.onClose.subscribe(() => {
            this.getInvestorFundsVehicles();
          });
        });
      });
    });
  }

  editVehicle(vehicle: any) {
    let windowConf = { ...VEHICLE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addVehicle;
    this.closeWindow();
    vehicle.investorId = this.id;
    this.windowService.openWindowDeprecated(AddVehicleComponent, vehicle, windowConf).then((editWindow) => {
      this.addVehicleComponent = editWindow;
      editWindow.onClose.subscribe(() => {
        this.getInvestorFundsVehicles();
      });
    });
  }
  editInvestorVehicle(investorVehicle: any) {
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
          this.getInvestorFundsVehicles();
        });
      });
  }
  closeWindow() {
    if (!isUndefined(this.addVehicleComponent)) {
      this.addVehicleComponent.display = false;
      this.windowService.removeFromActiveWindow(this.addVehicleComponent);
    }
  }

  getPage(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.vehiclesTable.value = this.vehiclesList;
      this.vehiclesTable.totalRecords = this.totalRecords;
    }
    let page: number;
    page = event.first / 20 + 1;
    let index: number = event.first;

    if (this.vehiclesList[index] == undefined) {
      this.investorsService.getInvestorFundsVehicles(this.id, 20, page).subscribe((res) => {
        let data = res['results'];
        this.setPage(data, index);
      });
    }
  }

  setPage(data: any, index: number) {
    data.map((entry) => {
      this.vehiclesList[index] = entry;
      index++;
    });
  }

  ngOnDestroy() {
    this.destroyed$.next(true);
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateVehicles: any[] =
        this.vehiclesTable.first != 0 ? this.vehiclesList.slice(0, this.vehiclesTable.first) : [];
      let page: any[] = this.vehiclesList.slice(this.vehiclesTable.first, this.vehiclesTable.first + 20);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateVehicles.push(entry);
      });
      this.vehiclesTable.value = duplicateVehicles;
      this.vehiclesTable.totalRecords = this.totalRecords;
    } else {
      this.vehiclesTable.value = this.vehiclesList;
      this.vehiclesTable.totalRecords = this.totalRecords;
    }
  }

  editDblClickEventHandler(vehicle) {
    this.hasUpdateAccessOperation() ? this.editInvestorVehicle(vehicle) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewInvestorHistory(vehicle) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: vehicle, id: this.id, entityName: EntityAuditEnum.VEHICLE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  private getDeletedVehicles() {
    this.investorsService.getDeletedVehicles(this.id).subscribe((res) => {
      this.vehiclesList = res['results'];
      this.totalRecords = res['count'];
      if (this.vehiclesTable) this.vehiclesTable.first = 0;
    });
  }
}
