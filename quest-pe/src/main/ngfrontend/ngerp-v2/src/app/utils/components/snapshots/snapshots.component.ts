import { Component, Input, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { DealService } from 'src/app/deal/services/deal.service';
import { DealSnapshot } from 'src/app/deal/models/deal-snapshot';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { isNil } from 'lodash';
import { FundRaisingOpportunityService } from '../../../fund-raising-opportunity/services/fund-raising-opportunity.service';
import { FundRaisingSnapshot } from '../../../fund-raising-opportunity/models/fund-raising-snapshot';
import { SelectItem } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';
import { SnapshotFilter } from '../../models/snapshot-filter';
import { shareReplay, takeUntil } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { SearchService } from 'src/app/utils/services/search.service';
import { DealDetailsComponent } from '../../../pipeline/components/deal-details/deal-details.component';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { FundRaisingOverviewComponent } from 'src/app/fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { FUND_RAISING_OPPORTUNITY_CONFIG } from 'src/app/fund-raising-opportunity/fund-raising-opportunity.config';
import { CustomWorkflow, NotificationStatusEnum, DealVisibility } from 'models-lib';
import { LARGE, DEAL_SNAPSHOT_CONFIG, ImgUtilsService } from 'utils-lib';

import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { GlobalMessageService } from '../../services/global-message.service';
import { PermissionService } from '../../services/permission.service';
import { UntypedFormBuilder } from '@angular/forms';
import { formControlProperty } from '../../models/table/form-control-property';
import { FilterCalculatorService } from '../../services/table/filterCalculator';
import { SafeUrl } from '@angular/platform-browser';
import { ScrollUpService } from '../../services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-snapshots',
  templateUrl: './snapshots.component.html',
  styleUrls: ['./snapshots.component.css'],
})
export class SnapshotsComponent implements OnInit, OnDestroy {
  @Input() data: any;
  statusSnapshots: any[];
  itemsPerStatus: number = 10;
  snapshotClone: any = {};
  offices: any[] = [];
  dealTemperature: any[] = [];
  fundItems: SelectItem[] = [];
  dealTemperatureItems: SelectItem[] = [];
  selectedOffices: any[] = [];
  filter: SnapshotFilter = new SnapshotFilter();
  isFilterMode: boolean = true;
  ID: string;
  AllItem: SelectItem;
  dealTemperatures: any[];
  allTemperatures: boolean = false;
  statusLoaded: boolean = false;
  fundsList: SelectItem[] = [];
  allCustomWorkflow: CustomWorkflow[];
  selectedCustomWorkflow: CustomWorkflow;
  currentCustomWorkflow: CustomWorkflow;
  allWorkflowDefinitions: any[];
  isWorkflowSelectionVisible: boolean = false;
  isWorkflowStructureDialogVisible: boolean = false;
  selectedWorkflowDefinition: any;
  currentWorkflowDefinitionId: number;
  isCombineMode: boolean = true;
  isSynonymMode: boolean = true;
  details: any;
  disableVersion: boolean = false;
  displaySearch: boolean = false;
  isSelectedWorkflow = true;
  filterForm = this.fb.group({
    selectedOffices: [[]],
    funds: [[]],
    selectedCustomWorkflow: [[]],
  });
  totalOfFilteredElements = 0;
  currentSavedSearchName = '';
  formControlProperties: formControlProperty[] = [
    { name: 'selectedOffices', isPresent: false, value: 'Offices', content: [], field: 'officeName' },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'label' },
    { name: 'selectedCustomWorkflow', isPresent: false, value: 'Workflow', content: [], field: 'name' },
  ];
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  companyLogoObservables = new Map<number, Observable<SafeUrl>>();
  protected unsubscribe: Subject<void> = new Subject<void>();
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private fb: UntypedFormBuilder,
    private filterCalculatorService: FilterCalculatorService,
    private translateService: TranslateService,
    private dealService: DealService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
    public featureToggleService: FeatureToggleService,
    private translate: TranslateService,
    private permissionService: PermissionService,
    private imgUtilsService: ImgUtilsService,
    private scrollUpService: ScrollUpService,
  ) {
    this.statusSnapshots = [];
    this.ID = this.generateID();
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }
  ngOnInit() {
    if (!isNil(this.data.dealRelated)) {
      this.dealService.getLastUsedWorkflowDealsSnapshot(null, this.itemsPerStatus, true).subscribe((res) => {
        this.allWorkflowDefinitions = res.allWorkflowDefinitions;
        this.currentCustomWorkflow = res.selectedWorkflow;
        this.currentWorkflowDefinitionId = res.workflowDefinitionId;
        this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(
          (workflowDefinition) => workflowDefinition.id == this.currentWorkflowDefinitionId,
        );
        this.selectedCustomWorkflow = this.currentCustomWorkflow;
        Object.keys(res.kanbanData).map((entry) => {
          let status: any = {};
          status.status = entry;
          status.snapshots = [];
          status.maxSnapshots = false;
          res.kanbanData[entry].map((snapshot) => {
            let dealSnapshot: DealSnapshot = new DealSnapshot();
            dealSnapshot.convertToSnapshot(snapshot);
            status.snapshots.push(dealSnapshot);
          });
          status.page = 1;
          this.statusSnapshots.push(status);
        });
        this.statusLoaded = true;
      });
      this.dealService.getSnapshotFilterParameters().subscribe((res) => {
        this.allCustomWorkflow = res.customWorkflows;
        //this.selectedCustomWorkflow = this.allCustomWorkflow[0];
        this.offices = res.offices;
        this.dealTemperature = res.dealTemperature;
        this.AllItem = { label: 'All', value: -1 };
        this.dealTemperatureItems.push(this.AllItem);
        res.dealTemperature.map((temperature) => {
          let item: SelectItem = { label: '', value: '' };
          item.label = temperature.value;
          item.value = temperature.id;
          if (temperature.value == 'Cold') {
            item.styleClass = 'cold';
          }
          if (temperature.value == 'Hot') {
            item.styleClass = 'hot';
          }
          this.dealTemperatureItems.push(item);
        });
        res.funds.map((fund) => {
          let item: SelectItem = { label: '', value: '' };
          item.label = fund.name;
          item.value = fund.id;
          this.fundItems.push(item);
        });
        this.fundItems = [...this.fundItems];
      });
    }
    if (!isNil(this.data.FrRelated)) {
      this.fundRaisingOpportunityService.getAllSnapshotsByStatus(null, this.itemsPerStatus).subscribe((res) => {
        let fundIds = [];
        Object.keys(res).map((entry) => {
          let status: any = {};
          status.statusName = entry;
          status.snapshots = [];
          status.maxSnapshots = false;
          res[entry].map((snapshot) => {
            if (isNil(status.status)) {
              status.status = snapshot.fundRaisingStatus;
            }
            let frSnapshot: FundRaisingSnapshot = new FundRaisingSnapshot();
            frSnapshot.convertToFrSnapshot(snapshot);
            status.snapshots.push(frSnapshot);
            if (fundIds.indexOf(snapshot.fundName.id) < 0) {
              fundIds.push(snapshot.fundName.id);
              let item: SelectItem = { label: '', value: '' };
              item.label = snapshot.fundName.name;
              item.value = snapshot.fundName;
              this.fundsList.push(item);
            }
          });
          status.page = 1;
          this.statusSnapshots.push(status);
        });
        this.fundsList = [...this.fundsList];
        this.statusLoaded = true;
      });
    }
  }

  async showMoreDetails(snapshot) {
    let windowConf = { ...DEAL_SNAPSHOT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.detailsnapshot;
    let windowConfig = { ...FUND_RAISING_OPPORTUNITY_CONFIG };
    windowConfig.tutoInfo = INTRO_CONFIG_PIPELINE.detailsnapshot;
    if (this.hasPermission('editDeal') && this.data.dealRelated) {
      let data: any = {};
      data.id = snapshot.id;
      data.operation = 'profile';
      data.operationOrigin = 'pipeline';
      data.companyId = snapshot?.companyId;
      await this.overviewService
        .checkDealVisibility(data.id)
        .toPromise()
        .then((res) => {
          data.visibility = res.visibility;
        });
      if (data.visibility == DealVisibility.NONE) {
        this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        return;
      }
      this.windowService.openWindowDeprecated(
        DealDetailsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, snapshot.dealName),
      );
    }
    if (this.hasPermission('editFundRaising') && this.data.FrRelated) {
      let windowTitle: string = `${snapshot.fundName}_${snapshot.investor}`;
      this.fundRaisingOpportunityService.getFundRaisingById(snapshot.id).subscribe((res) => {
        let data: any = { ...res };
        data.fundRaisingRelated = true;
        data.fundRelated = true;
        data.editMode = true;
        this.windowService.openWindowDeprecated(
          FundRaisingOverviewComponent,
          data,
          this.windowConfigService.createConfig(windowConfig, windowTitle),
        );
      });
    }
  }

  generateID() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }

  showPanel($event, panel: OverlayPanel, column, row) {
    let target = <HTMLElement>document.getElementById(`image${this.ID}${column}-${row}`);
    panel.toggle($event, target);
  }

  loadDealSnapshots(StatusSnapshot) {
    if (!isNil(this.data.dealRelated)) {
      if (this.isFilterMode) {
        this.dealService
          .getFiltredDealKanbanSection(
            this.currentCustomWorkflow.id,
            this.filter,
            this.itemsPerStatus,
            StatusSnapshot.page + 1,
            StatusSnapshot.status,
          )
          .subscribe((res) => {
            if (res.length == 0) {
              StatusSnapshot.maxSnapshots = true;
            }
            res.map((snapshot) => {
              let dealSnapshot: DealSnapshot = new DealSnapshot();
              dealSnapshot.convertToSnapshot(snapshot);
              StatusSnapshot.snapshots.push(dealSnapshot);
            });
            StatusSnapshot.page = StatusSnapshot.page + 1;
          });
      } else {
        this.dealService
          .getDealKanbanSection(
            StatusSnapshot.page + 1,
            this.itemsPerStatus,
            StatusSnapshot.status,
            this.currentWorkflowDefinitionId,
          )
          .subscribe((res) => {
            if (res.length == 0) {
              StatusSnapshot.maxSnapshots = true;
            }
            res.map((snapshot) => {
              let dealSnapshot: DealSnapshot = new DealSnapshot();
              dealSnapshot.convertToSnapshot(snapshot);
              StatusSnapshot.snapshots.push(dealSnapshot);
            });
            StatusSnapshot.page = StatusSnapshot.page + 1;
          });
      }
    }
    if (!isNil(this.data.FrRelated)) {
      if (this.isFilterMode) {
        this.fundRaisingOpportunityService
          .getFilteredSnapshotsByStatus(
            this.filter,
            StatusSnapshot.page + 1,
            this.itemsPerStatus,
            StatusSnapshot.status.id,
          )
          .subscribe((res) => {
            if (res.length == 0) {
              StatusSnapshot.maxSnapshots = true;
            }
            res.map((snapshot) => {
              let frSnapshot: FundRaisingSnapshot = new FundRaisingSnapshot();
              frSnapshot.convertToFrSnapshot(snapshot);
              StatusSnapshot.snapshots.push(frSnapshot);
            });
            StatusSnapshot.page = StatusSnapshot.page + 1;
          });
      } else {
        this.fundRaisingOpportunityService
          .getSnapshotsByStatus(StatusSnapshot.page + 1, this.itemsPerStatus, StatusSnapshot.status.id)
          .subscribe((res) => {
            if (res.length == 0) {
              StatusSnapshot.maxSnapshots = true;
            }
            res.map((snapshot) => {
              let frSnapshot: FundRaisingSnapshot = new FundRaisingSnapshot();
              frSnapshot.convertToFrSnapshot(snapshot);
              StatusSnapshot.snapshots.push(frSnapshot);
            });
            StatusSnapshot.page = StatusSnapshot.page + 1;
          });
      }
    }
  }

  onOptionClickSelected(event) {
    if (event.option.value == -1) {
      this.allTemperatures = true;
    } else {
      this.allTemperatures = false;
    }
  }

  filterSnapshots() {
    this.synchronizeWithNgModel();
    this.updateFilter();
    this.closeFilterSideBar();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
  }

  handleSameStatusNameCheckboxClick() {
    if (this.isCombineMode == false) {
      this.isSynonymMode = false;
    }
    // if(this.filter.dealTemperature.length == 0 && this.filter.funds.length == 0 && this.filter.funds.length == 0 && this.filter.investor.length == 0 && this.filter.officeInCharge.length == 0){
    //   if(this.isCombineMode){
    //     this.dealService.getLastUsedWorkflowDealsSnapshot(null, this.itemsPerStatus, this.isSynonymMode).subscribe(res => {
    //       this.statusSnapshots = [];
    //       this.allWorkflowDefinitions = res.allWorkflowDefinitions;
    //       this.currentCustomWorkflow = res.selectedWorkflow;
    //       this.currentWorkflowDefinitionId = res.workflowDefinitionId;
    //       this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(workflowDefinition => workflowDefinition.id == this.currentWorkflowDefinitionId);
    //       Object.keys(res.kanbanData).map(entry => {
    //         let status: any = {};
    //         status.status = entry;
    //         status.snapshots = [];
    //         status.maxSnapshots = false;
    //         res.kanbanData[entry].map(snapshot => {
    //           let dealSnapshot: DealSnapshot = new DealSnapshot();
    //           dealSnapshot.convertToSnapshot(snapshot);
    //           status.snapshots.push(dealSnapshot);
    //         });
    //         status.page = 1;
    //         this.statusSnapshots.push(status);
    //       });
    //       this.statusLoaded = true;
    //     });
    //   }else{
    //     this.getDealsSnapshotsByCustomWorkflow(this.selectedCustomWorkflow, false, false);
    //   }
    // } else {
    //   this.filterSnapshots();
    // }
  }

  handleRelatedWorkflowVersionCheckboxClick() {
    if (this.isSynonymMode) {
      this.isCombineMode = true;
    }
    // if(this.filter.dealTemperature.length == 0 && this.filter.funds.length == 0 && this.filter.funds.length == 0 && this.filter.investor.length == 0 && this.filter.officeInCharge.length == 0){
    //   this.dealService.getLastUsedWorkflowDealsSnapshot(null, this.itemsPerStatus, this.isSynonymMode).subscribe(res => {
    //     this.statusSnapshots = [];
    //     this.allWorkflowDefinitions = res.allWorkflowDefinitions;
    //     this.currentCustomWorkflow = res.selectedWorkflow;
    //     this.currentWorkflowDefinitionId = res.workflowDefinitionId;
    //     this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(workflowDefinition => workflowDefinition.id == this.currentWorkflowDefinitionId);
    //     Object.keys(res.kanbanData).map(entry => {
    //       let status: any = {};
    //       status.status = entry;
    //       status.snapshots = [];
    //       status.maxSnapshots = false;
    //       res.kanbanData[entry].map(snapshot => {
    //         let dealSnapshot: DealSnapshot = new DealSnapshot();
    //         dealSnapshot.convertToSnapshot(snapshot);
    //         status.snapshots.push(dealSnapshot);
    //       });
    //       status.page = 1;
    //       this.statusSnapshots.push(status);
    //     });
    //     this.statusLoaded = true;
    //   });
    //
    // } else {
    //   this.filterSnapshots();
    // }
  }

  emptyFilter(): boolean {
    if (this.data.dealRelated) {
      return (
        this.filter.officeInCharge.length == 0 &&
        this.filter.funds.length == 0 &&
        this.filter.dealTemperature.length == 0 &&
        this.isCombineMode == false &&
        this.isSynonymMode == false &&
        this.currentCustomWorkflow == null
      );
    } else if (this.data.FrRelated) {
      return this.filter.fund.length == 0 && this.filter.investor.length == 0;
    }
  }

  canViewMore(statusSnapshot) {
    return (
      statusSnapshot.snapshots.length != 0 &&
      !statusSnapshot.maxSnapshots &&
      statusSnapshot.snapshots.length % this.itemsPerStatus == 0
    );
  }

  ngOnDestroy(): void {
    this.unsubscribe.unsubscribe();
  }

  getDealsSnapshotsByCustomWorkflowAndStructure(isCombineMode: boolean, isSynonymMode: boolean) {
    this.statusSnapshots = [];
    this.isSynonymMode = isSynonymMode;
    this.isCombineMode = isCombineMode;
    this.filter = new SnapshotFilter();
    this.dealService
      .getDealsSnapshotByCustomWorklflowAndStructure(
        null,
        this.itemsPerStatus,
        this.selectedCustomWorkflow.id,
        this.currentWorkflowDefinitionId,
        this.isCombineMode,
        this.isSynonymMode,
      )
      .subscribe((res) => {
        this.allWorkflowDefinitions = res.allWorkflowDefinitions;
        this.currentCustomWorkflow = res.selectedWorkflow;
        this.currentWorkflowDefinitionId = res.workflowDefinitionId;
        this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(
          (workflowDefinition) => workflowDefinition.id == this.currentWorkflowDefinitionId,
        );

        Object.keys(res.kanbanData).map((entry) => {
          let status: any = {};
          status.status = entry;
          status.snapshots = [];
          status.maxSnapshots = false;
          res.kanbanData[entry].map((snapshot) => {
            let dealSnapshot: DealSnapshot = new DealSnapshot();
            dealSnapshot.convertToSnapshot(snapshot);
            status.snapshots.push(dealSnapshot);
          });
          status.page = 1;
          this.statusSnapshots.push(status);
        });
        this.statusLoaded = true;
      });
  }

  closeFilterSideBar() {
    this.displaySearch = false;
  }

  resetFilter() {
    this.cleanForm();
    this.synchronizeWithNgModel();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
    this.closeFilterSideBar();
    this.updateFilter();
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.filter.funds = savedForm.formPatcher.funds.map((elem) => elem.value);
    this.selectedOffices = savedForm.formPatcher.selectedOffices;
    this.selectedCustomWorkflow = savedForm.formPatcher.selectedCustomWorkflow;
    this.synchronizeWithNgModel();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  onSaveNewSearch() {
    this.synchronizeWithNgModel();
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
  }

  getCompanyProfilePicture(imageId: number): Observable<SafeUrl> {
    if (this.companyLogoObservables.has(imageId)) {
      return this.companyLogoObservables.get(imageId);
    }
    const observable = this.imgUtilsService.loadImageAndCache(imageId, this.cache).pipe(shareReplay(1));
    this.companyLogoObservables.set(imageId, observable);
    return observable;
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private updateFilter() {
    if (!this.selectedCustomWorkflow) {
      this.isSelectedWorkflow = false;
      return;
    }
    this.currentCustomWorkflow = this.selectedCustomWorkflow;
    if (!this.statusLoaded) {
      this.filter = new SnapshotFilter();
      this.dealTemperatures = [];
      return;
    }
    if (this.data.dealRelated) {
      this.filter.officeInCharge = [];
      this.selectedOffices.map((office) => {
        this.filter.officeInCharge.push(office.id);
      });
      if (isNil(this.dealTemperatures)) {
        this.dealTemperatures = [];
      }
      if (this.dealTemperatures.includes(-1) && this.allTemperatures) {
        this.filter.dealTemperature = [];
        this.dealTemperatures = [-1];
        this.dealTemperatureItems
          .filter((item) => item.value != -1)
          .map((temp) => {
            this.filter.dealTemperature.push(temp.value);
            this.dealTemperatures.push(temp.value);
          });
      } else if (!this.dealTemperatures.includes(-1) && this.allTemperatures) {
        this.dealTemperatures = [];
        this.filter.dealTemperature = [];
      } else if (
        !this.allTemperatures &&
        this.dealTemperatures.length == this.dealTemperatureItems.length - 1 &&
        this.dealTemperatures.includes(-1)
      ) {
        this.filter.dealTemperature = [];
        this.dealTemperatures.splice(this.dealTemperatures.indexOf(-1), 1);
        this.dealTemperatures.map((temp) => {
          this.filter.dealTemperature.push(temp);
        });
      } else if (
        !this.allTemperatures &&
        this.dealTemperatures.length == this.dealTemperatureItems.length - 1 &&
        !this.dealTemperatures.includes(-1)
      ) {
        this.filter.dealTemperature = [];
        this.dealTemperatures = [-1];
        this.dealTemperatureItems
          .filter((item) => item.value != -1)
          .map((temp) => {
            this.filter.dealTemperature.push(temp.value);
            this.dealTemperatures.push(temp.value);
          });
      } else if (!this.allTemperatures && this.dealTemperatures.length < this.dealTemperatureItems.length - 1) {
        this.filter.dealTemperature = [];
        this.dealTemperatures.map((temp) => {
          this.filter.dealTemperature.push(temp);
        });
      }
      this.statusSnapshots = [];
      this.unsubscribe.next();
      if (this.emptyFilter()) {
        this.isFilterMode = false;
        if (this.isCombineMode) {
          this.dealService
            .getLastUsedWorkflowDealsSnapshot(null, this.itemsPerStatus, this.isSynonymMode)
            .subscribe((res) => {
              this.statusSnapshots = [];
              this.allWorkflowDefinitions = res.allWorkflowDefinitions;
              this.currentCustomWorkflow = res.selectedWorkflow;
              this.currentWorkflowDefinitionId = res.workflowDefinitionId;
              this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(
                (workflowDefinition) => workflowDefinition.id == this.currentWorkflowDefinitionId,
              );
              Object.keys(res.kanbanData).map((entry) => {
                let status: any = {};
                status.status = entry;
                status.snapshots = [];
                status.maxSnapshots = false;
                res.kanbanData[entry].map((snapshot) => {
                  let dealSnapshot: DealSnapshot = new DealSnapshot();
                  dealSnapshot.convertToSnapshot(snapshot);
                  status.snapshots.push(dealSnapshot);
                });
                status.page = 1;
                this.statusSnapshots.push(status);
              });
              this.statusLoaded = true;
            });
        } else {
          this.getDealsSnapshotsByCustomWorkflowAndStructure(false, false);
        }
      } else {
        this.filter.combineDealsMode = this.isCombineMode ? 1 : 0;
        this.filter.synonymsMode = this.isSynonymMode ? 1 : 0;
        this.dealService
          .getFiltredDealKanban(this.currentCustomWorkflow.id, this.filter, this.itemsPerStatus, 1)
          .pipe(takeUntil(this.unsubscribe))
          .subscribe((res) => {
            this.currentWorkflowDefinitionId = res.workflowDefinitionId;
            let kanbanData = res.kanbanData;
            Object.keys(kanbanData).map((entry) => {
              let status: any = {};
              status.status = entry;
              status.snapshots = [];
              kanbanData[entry].map((snapshot) => {
                let dealSnapshot: DealSnapshot = new DealSnapshot();
                dealSnapshot.convertToSnapshot(snapshot);
                status.snapshots.push(dealSnapshot);
              });
              status.page = 1;
              status.maxSnapshots = false;
              this.statusSnapshots.push(status);
            });
            this.isFilterMode = true;
          });
      }
    }
    if (this.data.FrRelated) {
      this.statusSnapshots = [];
      this.unsubscribe.next();
      if (this.emptyFilter()) {
        this.isFilterMode = false;
        this.fundRaisingOpportunityService
          .getAllSnapshotsByStatus(null, this.itemsPerStatus)
          .pipe(takeUntil(this.unsubscribe))
          .subscribe((res) => {
            Object.keys(res).map((entry) => {
              let status: any = {};
              status.statusName = entry;
              status.snapshots = [];
              status.maxSnapshots = false;
              res[entry].map((snapshot) => {
                if (isNil(status.status)) {
                  status.status = snapshot.fundRaisingStatus;
                }
                let frSnapshot: FundRaisingSnapshot = new FundRaisingSnapshot();
                frSnapshot.convertToFrSnapshot(snapshot);
                status.snapshots.push(frSnapshot);
              });
              status.page = 1;
              this.statusSnapshots.push(status);
            });
          });
      } else {
        this.fundRaisingOpportunityService
          .getFilteredFundRaisingSnapshots(this.filter, 1, this.itemsPerStatus)
          .pipe(takeUntil(this.unsubscribe))
          .subscribe((res) => {
            Object.keys(res).map((entry) => {
              let status: any = {};
              status.statusName = entry;
              status.snapshots = [];
              status.maxSnapshots = false;
              res[entry].map((snapshot) => {
                if (isNil(status.status)) {
                  status.status = snapshot.fundRaisingStatus;
                }
                let frSnapshot: FundRaisingSnapshot = new FundRaisingSnapshot();
                frSnapshot.convertToFrSnapshot(snapshot);
                status.snapshots.push(frSnapshot);
              });
              status.page = 1;
              this.statusSnapshots.push(status);
            });
            this.isFilterMode = true;
          });
      }
    }
  }

  private cleanForm() {
    this.selectedOffices = [];
    this.filter.fund = [];
    if (this.data.dealRelated) {
      this.filter.officeInCharge = [];
      this.filter.funds = [];
      this.filter.dealTemperature = [];
      this.isCombineMode = true;
      this.isSynonymMode = true;
    } else if (this.data.FrRelated) {
      this.filter.fund = [];
      this.filter.investor = [];
    }
  }

  private synchronizeWithNgModel() {
    let fundPatch = this.fundItems.filter((elem) => this.filter.funds.some((fundId) => fundId === elem.value));
    this.filterForm.patchValue({
      ...this.filter,
      selectedOffices: this.selectedOffices,
      funds: fundPatch,
      selectedCustomWorkflow: this.selectedCustomWorkflow,
    });
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }
}
