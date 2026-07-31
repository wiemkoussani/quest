import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { SpvService } from 'src/app/portfolio/services/spv.service';
import { Financial } from 'src/app/portfolio/models/financial';
import { ConfirmationDialogService, INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { AuditComponent, FilterService, MEDIUM } from 'utils-lib';
import { Table } from 'primeng/table';
import { isNil } from 'lodash';
import { EntityAuditEnum } from 'models-lib';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { SPV_DETAILS_CONFIG } from 'src/app/portfolio/portfolio.config';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { EditFinancialComponent } from './edit-financial/edit-financial.component';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-financials',
  templateUrl: './financials.component.html',
  styleUrls: ['./financials.component.css'],
})
export class FinancialsComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @Input() data;
  @ViewChild('f', { static: false }) table: Table;
  financials: Financial[] = []; // Type: financials
  financial: Financial = new Financial();
  titleFinancialDialog: string = '';
  isFinancialDialogVisible: boolean = false;
  date: Date = null;
  parameters: any = [];
  filterWord: string;
  filterFields: any[] = ['currency.name', 'date'];

  constructor(
    private spvService: SpvService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  async ngOnInit() {
    //we will pass spv's ID to the GET services
    if (this.data.isDeleted) this.getDeletedFinancials();
    else
      await this.getSpvFinancials(this.data.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.financials = res;
        });
  }
  getSpvFinancials(id, revisionId): Observable<any> {
    if (!this.data.readOnly) {
      return this.spvService.getSpvFinancials(id);
    }
    return this.spvService.getSpvFinancialsAtSpecificRevision(id, revisionId);
  }

  getCurrencies() {
    this.spvService.getParameters().subscribe((res) => {
      res.currencies.map((param) =>
        this.parameters.push({
          id: param.id,
          name: param.name,
          reference: param.reference,
          active: param.active,
        }),
      );
    });
  }

  addFinancial() {
    this.windowService
      .openWindowDeprecated(
        EditFinancialComponent,
        this.data,
        this.windowConfigService.createConfig(MEDIUM, 'Add Financial'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.financials.push(res);
        });
      });
  }

  editFinancial(financial) {
    let data = { ...this.data, financialId: financial.id };
    this.windowService
      .openWindowDeprecated(
        EditFinancialComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, 'Edit Financial'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let index = this.financials.indexOf(financial);
          this.financials[index] = res;
        });
      });
  }

  deleteFinancial(id: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this financial?').subscribe(() => {
      this.spvService.removeFinancial(id).subscribe((res) => {
        this.getSpvFinancials(this.data.id, this.data.revisionId).subscribe((res) => (this.financials = res));
      });
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateFinancials: Financial[] = this.table.first != 0 ? this.financials.slice(0, this.table.first) : [];
      let page: Financial[] = this.financials.slice(this.table.first, this.table.first + 10);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateFinancials.push(entry);
      });
      this.table.value = duplicateFinancials;
      this.table.totalRecords = this.financials.length;
    } else {
      this.table.value = this.financials;
      this.table.totalRecords = this.financials.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.financials;
      this.table.totalRecords = this.financials.length;
    }
  }
  viewHistory(financial?) {
    let windowConf = { ...SPV_DETAILS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: financial, entityName: EntityAuditEnum.FINANCIAL_SPV };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  private async getDeletedFinancials() {
    this.spvService
      .getDeletedSpvFinancials(this.data.id, this.data.revisionId)
      .toPromise()
      .then((res) => {
        this.financials = res;
      });
  }
}
