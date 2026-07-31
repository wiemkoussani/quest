import { Component } from '@angular/core';
import { ProfileService } from '../../services/profile.service';
import { FundName } from '../../../shared/models/fund-name';
import { FundWindowComponent } from '../fund-window/fund-window.component';
import { WindowService } from '../../../shared/components/window/service/window.service';
import { SelectItem } from 'primeng/api';
import { FundList } from '../../models/Fund-List';
import { ExportService } from '../../../shared/services/export.service';
import { FundService } from '../../../shared/services/fund.service';
import { saveAs } from 'file-saver';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/shared/services/feature-toggle.service';
import { isNil } from 'lodash';

@Component({
  selector: 'fund-list',
  templateUrl: './fund-list.component.html',
  styleUrls: ['./fund-list.component.css'],
})
export class FundListComponent {
  styleSelector: number = 0;
  selectedFund: FundList = new FundList();
  fundListSelectedFund: FundList = new FundList();
  convertedfunds: FundList[] = [];
  fundlist: FundList[] = [];
  totals: FundList;
  funds: FundName[] = [];
  Names: SelectItem[];
  cols: any[];
  exportData: any[] = [];
  searchTerm: any = '';
  cutOffDate: Date;
  constructor(
    private profileService: ProfileService,
    private fundService: FundService,
    private windowService: WindowService,
    private exportService: ExportService,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
  ) {}
  async ngOnInit() {
    this.setColumns();
    await this.fundService
      .getCutOffDate()
      .toPromise()
      .then((res) => (this.cutOffDate = !isNil(res) ? new Date(res) : new Date()));
    this.profileService.getFundsListByInvestor(this.cutOffDate ? this.cutOffDate.getTime() : null).subscribe((res) => {
      let dbFunds: FundList[] = [];
      res.results.map((fund) => {
        let convertedFund: FundList = new FundList();
        convertedFund = convertedFund.convertFundDTO(fund);
        dbFunds.push(convertedFund);
      });
      this.fundlist = this.sortByYearDesc(dbFunds);
      let totals: FundList = new FundList();
      this.totals = totals.convertFundDTO(res.totals);
    });
  }

  setColumns() {
    let distributed: string;
    let residualValue: string;
    this.translate.get('INVESTOR_PORTAL.FUND.DISTRIBUTED').subscribe((translation) => {
      distributed = translation;
    });
    this.translate.get('INVESTOR_PORTAL.FUND.RESIDUAL_VALUE').subscribe((translation) => {
      residualValue = translation;
    });
    this.cols = [
      { field: 'FundShortName', header: 'Name', style: '', skipForTotalsRow: true },
      { field: 'FundCommitment', header: 'Fund Commitment', style: '' },
      { field: 'PaidIn', header: 'Paid In', style: '' },
      {
        field: 'Distributed',
        header: distributed,
        style: '',
      },
      {
        field: 'ResidualValue',
        header: residualValue,
        style: '',
      },
      { field: 'DPI', header: 'DPI', style: '' },
      { field: 'RVPI', header: 'RVPI', style: '' },
      { field: 'TVPI', header: 'TVPI', style: '' },
      { field: 'NetIRR', header: 'Net IRR', style: '' },
      { field: 'InvestedCapital', header: 'Invested Capital', style: 'tab-grey-block' },
      { field: 'RealizedValue', header: 'Realized Value', style: 'tab-grey-block' },
      { field: 'UnrealizedValue', header: 'Unrealized Value', style: 'tab-grey-block' },
      { field: 'TotalValue', header: 'Total Value', style: 'tab-grey-block' },
      { field: 'GrossMOIC', header: 'Overall MoM', style: 'tab-grey-block' },
      { field: 'GrossIRR', header: 'Gross IRR', style: 'tab-grey-block' },
    ];
  }

  sortByYearDesc(data: any[]) {
    let sortedArray: any[] = [];
    while (data.length != 0) {
      let year = -1;
      let selectedFund: any = {};
      data.map((fund) => {
        if (fund.year > year) {
          year = fund.year;
          selectedFund = fund;
        } else if (fund.year == year && fund.FundShortName < selectedFund.FundShortName) {
          selectedFund = fund;
        }
      });
      sortedArray.push(selectedFund);
      data.splice(data.indexOf(selectedFund), 1);
    }
    return sortedArray;
  }

  showDetails(fund) {
    this.windowService.openWindow(FundWindowComponent, fund, fund.FundShortName);
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1400;
    return options;
  }

  customExport() {
    this.fundService.exportFunds(this.searchTerm, this.cutOffDate.getTime()).subscribe((res) => {
      this.fundService.downloadFile(res['id']).subscribe((doc) => {
        const data = new Blob([doc], { type: 'application/octet-stream' });
        saveAs(data, 'Funds.csv');
      });
    });
  }

  getSearchTerm(event: any) {
    this.searchTerm = event;
  }
}
