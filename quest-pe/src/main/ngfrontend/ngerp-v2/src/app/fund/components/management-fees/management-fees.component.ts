import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { TableUtil } from 'src/app/utils/models/table-util';
import { ManagementFeesService } from '../../services/management-fees.service';
import { NotificationStatusEnum, PageQuery, Investor } from 'models-lib';
import { INTRO_CONFIG_FUND, WindowConfigService, WindowService } from 'window-lib';
import { ManagementFeesConfigurationPerYearComponent } from '../management-fees-configuration-per-year/management-fees-configuration-per-year.component';
import { FEES_CONFIG } from '../../fund.config';
import { MessageService, SelectItem } from 'primeng/api';
import { ManagementFeesDto } from '../../models/management-fees-dto';
import { ManagementFeesStatsByYearDto } from '../../models/management-fees-stats-per-year-dto';
import { UntypedFormBuilder } from '@angular/forms';
import { switchMap } from 'rxjs/operators';
import { of } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-management-fees',
  templateUrl: './management-fees.component.html',
  styleUrls: ['./management-fees.component.css'],
})
export class ManagementFeesComponent extends AuditComponent implements OnInit {
  investorContributions: ManagementFeesDto[] = [];
  tableUtil: TableUtil;
  totalContributions: number;
  nbOfContributions: number = 10;
  displayedYears: number[] = [];
  years: SelectItem[] = [];
  filterForm = this.fb.group({
    years: [[]],
  });
  filteredyears: number[] = [];

  constructor(
    private translateService: TranslateService,
    private managementFeesService: ManagementFeesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private fb: UntypedFormBuilder,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    for (let i = new Date().getFullYear(); i > 2000; i--) {
      this.years.push({ label: i.toString(), value: i });
    }
  }

  ngOnInit() {
    console.log(this.data);
    this.loadFeesStats().subscribe((res) => {
      this.totalContributions = res['count'];
      this.investorContributions = res['results'];
      this.extractDisplayedYears();
    });
    this.filterForm.valueChanges
      .pipe(
        switchMap((valueChanges) => this.convertFormToFilter(valueChanges)),
        switchMap((res) => this.loadFeesStats()),
      )
      .subscribe((res) => {
        this.displayedYears = [];
        this.totalContributions = res['count'];
        this.investorContributions = res['results'];
        this.extractDisplayedYears();
      });
  }

  loadFeesStats() {
    return this.managementFeesService.getShareholdersPage(
      this.data.fund.id,
      this.filteredyears,
      new PageQuery(1, this.nbOfContributions, 0),
    );
  }

  convertFormToFilter = (formValue: any) => {
    this.filteredyears = [];
    formValue.years.map((yearobj) => {
      this.filteredyears.push(yearobj.value);
    });
    return of(null);
  };

  extractDisplayedYears() {
    if (this.investorContributions.length != 0) {
      this.investorContributions[0].statsByYear.map((stat) => {
        this.displayedYears.push(stat.year);
      });
    }
  }

  onPageChange(event) {
    this.managementFeesService
      .getShareholdersPage(
        this.data.fund.id,
        this.filteredyears,
        new PageQuery(event.first / this.nbOfContributions + 1, this.nbOfContributions, 0),
      )
      .subscribe((res) => {
        this.setPage(res['results'], event.first / this.nbOfContributions + 1);
      });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfContributions;
    if (this.investorContributions[index] == undefined) {
      data.map((val) => {
        this.investorContributions[index] = val;
        index++;
      });
    }
  }

  manageConfigurations() {
    let investors: Investor[] = [];
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.CONFIGURATION_PER_YEAR;
    });
    this.investorContributions.map((contribution) => {
      investors.push(contribution.investor);
    });
    let windowConf = { ...FEES_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.feesManagement;
    this.windowService
      .openWindowDeprecated(
        ManagementFeesConfigurationPerYearComponent,
        { fundId: this.data.fund.id, investors },
        this.windowConfigService.createConfig(windowConf, title),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Configurations per year saved',
            'Success',
          );
          this.loadFeesStats().subscribe((res) => {
            this.displayedYears = [];
            this.totalContributions = res['count'];
            this.investorContributions = res['results'];
            this.extractDisplayedYears();
          });
        });
      });
  }

  getStatModel(contribution: ManagementFeesDto, year: number): ManagementFeesStatsByYearDto {
    return contribution.statsByYear.filter((stat) => stat.year == year)[0];
  }

  getTotalByInvestor(contribution: ManagementFeesDto): number {
    var total: number = contribution.statsByYear.reduce(
      (sum, stat) => sum + stat.firstSemesterAmount + stat.secondSemesterAmount,
      0,
    );
    return total;
  }

  getTotalPerStat(field: string, year: number): number {
    var total: number = 0;
    this.investorContributions.map((entry) => {
      total = entry.statsByYear.filter((stat) => stat.year == year).reduce((sum, stat) => sum + stat[field], total);
    });
    return total;
  }

  getSumOfTotalsPerInvestor(): number {
    var total: number = 0;
    this.investorContributions.map((entry) => {
      total += this.getTotalByInvestor(entry);
    });
    return total;
  }
}
