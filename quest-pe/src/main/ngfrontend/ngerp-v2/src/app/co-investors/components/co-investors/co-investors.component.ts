import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { CoInvestor } from '../../models/coinvestor';

import { CoInvestorService } from '../../services/co-investor.service';
import { ConfirmationDialogService, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { isNil, isUndefined } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService } from 'utils-lib';
import { AddCoInvestorComponent } from '../add-co-investor/add-co-investor.component';
import { CO_INVESTOR_CONFIG } from '../../co-investor-config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { noop } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { AuditsService } from '../../../utils/services/audits.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-co-investors',
  templateUrl: './co-investors.component.html',
  styleUrls: ['./co-investors.component.css'],
})
export class CoInvestorsComponent extends AuditComponent implements OnInit {
  @ViewChild('co', { static: false }) table: Table;
  @Input() data;
  hasUpdateAccess: boolean = true;
  coInvestors: CoInvestor[];
  componentName: any;
  filterWord: string;
  filterFields: string[];
  revisionId = 0;

  constructor(
    private translateService: TranslateService,
    public searchService: SearchService,
    private coInvestorService: CoInvestorService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private auditService: AuditsService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.coInvestors = [];
    this.filterFields = ['name.name', 'currency.name', 'amount', 'instrument', 'sourcedBy'];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    if (this.data.readOnly) {
      this.revisionId = this.data.revisionId;
    }
    console.log(this.revisionId);
    if (this.data.isDeleted && this.data.entityName == 'company') this.getDeletedCoInvestors();
    else this.getCoInvestors();
  }

  getCoInvestors() {
    console.log(this.data);
    this.coInvestorService.getCoInvestors(this.data, this.data.revisionId).subscribe((res) => {
      this.coInvestors = [...res];
    });
  }

  editCoInvestor(coinvestor?: CoInvestor, index?: number) {
    let windowConf = { ...CO_INVESTOR_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addcoinvestor;
    this.auditService.setReadonly(false);
    let data = {
      deal: this.data.deal,
      company: this.data.company,
      coinvestor,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
    let title = !isNil(index) ? this.componentName.EDIT_COINVESTOR : this.componentName.ADD_COINVESTOR;
    this.windowService
      .openWindowDeprecated(AddCoInvestorComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          if (!isUndefined(index)) {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Edit,
              EntityEnum.COINVESTOR,
            );
            this.coInvestors[index] = res;
          } else {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Save,
              EntityEnum.COINVESTOR,
            );
            this.coInvestors.push(res);
          }
        });
      });
  }
  addCoInvestor() {
    this.editCoInvestor();
  }
  viewHistory(coInvestor?) {
    const title = 'Revisions';
    const data = { entity: coInvestor, entityName: EntityAuditEnum.COINVESTOR };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  deleteCoInvestort(coinvestor: CoInvestor) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Co-Investor ?')
      .subscribe(() => {
        this.coInvestors = [];
        this.coInvestorService.deleteCoinvestor(coinvestor.id).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.COINVESTOR,
          );
          this.coInvestorService.getCoInvestors(this.data, this.data.revisionId).subscribe((res) => {
            this.coInvestors = [...res];
          });
        });
      });
  }
  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateInvestors: CoInvestor[] = this.table.first != 0 ? this.coInvestors.slice(0, this.table.first) : [];
      let page: CoInvestor[] = this.coInvestors.slice(this.table.first, this.table.first + 10);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateInvestors.push(entry);
      });
      this.table.value = duplicateInvestors;
      this.table.totalRecords = this.coInvestors.length;
    } else {
      this.table.value = this.coInvestors;
      this.table.totalRecords = this.coInvestors.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.coInvestors;
      this.table.totalRecords = this.coInvestors.length;
    }
  }

  editDblClickEventHandler(coInvestor, index) {
    this.hasUpdateAccessOperation() ? this.editCoInvestor(coInvestor, index) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  private getDeletedCoInvestors() {
    this.coInvestorService.getDeletedCoInvestors(this.data.entity.id, this.data.revisionId).subscribe((res) => {
      this.coInvestors = [...res];
    });
  }
}
