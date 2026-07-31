import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { DealNameDto } from 'src/app/pipeline/models/deal-name-dto';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { PerformanceSimulationHistory } from '../../models/performance-simulation-history';
import { PortfolioHistoryParameters } from '../../models/portfolio-history-parameters';
import { PortfolioService } from '../../services/portfolio.service';

@Component({
  selector: 'app-add-performance-simulation-history',
  templateUrl: './add-performance-simulation-history.component.html',
  styleUrls: ['./add-performance-simulation-history.component.css'],
})
export class AddPerformanceSimulationHistoryComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  dealId: number;

  history: PerformanceSimulationHistory;
  submitted: boolean;
  isDuplicatedDate: any;
  selectedDate: boolean;
  enabledRunButton: boolean;
  historyParameters: PortfolioHistoryParameters = new PortfolioHistoryParameters();

  constructor(
    private portfolioService: PortfolioService,
    public featureToggleService: FeatureToggleService,
    public searchService: SearchService,
  ) {}

  ngOnInit(): void {
    console.log('data=>', this.data);
    this.dealId = this.data.dealId;
    this.history = isNil(this.data.performanceHistory)
      ? new PerformanceSimulationHistory()
      : this.data.performanceHistory;

    this.getHistoryParameters();
  }

  getHistoryParameters() {
    this.portfolioService.getPortfolioHistoryParameters().subscribe((res) => {
      this.historyParameters.valuationMethodList = res['valuationMethodList'];
    });
  }

  checkDuplicatedDate() {
    this.isDuplicatedDate =
      this.data.portfolioHistory.simulationsHistory.filter(
        (history) =>
          this.history !== history && history.calculationDate.getTime() == this.history.calculationDate.getTime(),
      ).length > 0;
    this.enabledRunButton = isNil(this.history.id) && !this.isDuplicatedDate;
  }

  evaluatePortfolioHistory() {
    console.log(this.dealId);
    this.portfolioService.evaluatePerformanceHistory(this.dealId, this.history.calculationDate).subscribe((res) => {
      res.calculationDate = this.history.calculationDate;
      res.id = this.history.id;
      this.history = res;
    });
  }

  validSave() {
    return !isNil(this.history.calculationDate) && !this.isDuplicatedDate;
  }
  saveHistory() {
    this.submitted = true;
    if (!this.validSave()) return;
    console.log('%c history to be saved ==>', 'color:green;', this.history);
    this.dataChangeEvent.emit(this.history);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
