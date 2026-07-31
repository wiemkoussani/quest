import {
  Component,
  Input,
  OnInit,
  ViewChild,
  SimpleChanges,
  OnChanges,
  AfterViewInit,
  EventEmitter,
  Output,
  NgModule,
} from '@angular/core';
import { ControlContainer, NgForm, NgModelGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ScenarioPeriod } from '../../models/scenario-period';
import { isNil, isUndefined } from 'lodash';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { PeriodIdentifierService } from '../../services/period-identifier.service';
import { TitleCasePipe, CommonModule } from '@angular/common';
import { noop } from 'rxjs';
import { IdentifierMap } from '../../config/period-identifier-config';

import { SearchDirectiveModule } from 'src/app/utils/directives/search.directive';
import { AutoComplete, AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { FieldsetModule } from 'primeng/fieldset';

@Component({
  selector: 'app-scenario-period',
  templateUrl: './scenario-period.component.html',
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./scenario-period.component.css'],
})
export class ScenarioPeriodComponent implements OnInit, OnChanges {
  @Input() submitted: Boolean;
  @Input() duplicatedIdentifier: string = '';
  @ViewChild('periodGroup', { static: true }) periodGroup: NgModelGroup;
  @Input() associatedTemplate: string[] = [];
  @Output() chosenPeriod: EventEmitter<any> = new EventEmitter<any>();

  quarters = ['1Q', '2Q', '3Q', '4Q'];
  halfYears = ['1H', '2H'];
  annual = ['1Y'];
  yearNatureSuggestionList = ['Calendar Year', 'Fiscal Year'];
  scenarioParameters;
  periodTypeToSuggestionsMap: Map<string, any[]> = new Map();
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  identifierErrorDivIsVisible: boolean = false;
  identifierErrorMessage: string;
  dynamicIdentifierSuggestions: any[] = [];
  identifierDone: boolean = false;
  disabledPeriod: boolean = false;

  @Input('scenarioPeriod') set scenarioPer(scenario: ScenarioPeriod) {
    if (!isNil(scenario)) {
      this.deliverableTaskService.getScenarioParameters().subscribe((v) => {
        this.scenarioParameters = v;
        this.periodTypeToSuggestionsMap.set('Month', v.months);
        this.periodTypeToSuggestionsMap.set('Quarter', this.quarters);
        this.periodTypeToSuggestionsMap.set('Half year', this.halfYears);
        console.log(this.periodTypeToSuggestionsMap);
        if (!isNil(scenario.scenario))
          this.scenarioPeriod.scenario = this.scenarioParameters.scenarios.find(
            (parameter) => parameter.id == scenario.scenario.id,
          );
        if (!isNil(scenario.periodOrDate))
          this.scenarioPeriod.periodOrDate = this.titleCasePipe.transform(scenario.periodOrDate.replace('_', ' '));
        if (!isNil(scenario.periodType))
          this.scenarioPeriod.periodType = this.titleCasePipe.transform(scenario.periodType.replace('_', ' '));
        if (!isNil(scenario.yearType))
          this.scenarioPeriod.yearType = this.titleCasePipe.transform(scenario.yearType.replace('_', ' '));
        this.scenarioPeriod.exactDate = scenario.exactDate;
        this.scenarioPeriod.year = scenario.year;
        this.scenarioPeriod.identifier = scenario.identifier;
        this.scenarioPeriod.value = scenario.value;
        console.log({ scenarioPeriod: this.scenarioPeriod });
      });
    }
  }

  constructor(
    public titleCasePipe: TitleCasePipe,
    private deliverableTaskService: DeliverableTaskService,
    private periodIdentifierService: PeriodIdentifierService,
  ) {}

  ngOnInit() {
    this.deliverableTaskService.getScenarioParameters().subscribe((v) => {
      if (!isNil(this.associatedTemplate) && this.associatedTemplate.length != 0) {
        this.scenarioParameters.periodTypes = [];
        this.scenarioParameters.periodTypes = [...this.associatedTemplate];
        this.scenarioParameters.periodTypes = this.scenarioParameters.periodTypes.filter(
          (period, index) => this.scenarioParameters.periodTypes.indexOf(period) === index,
        );
        this.scenarioPeriod.periodOrDate = 'Period';
      }
      if (this.scenarioParameters.periodTypes.length == 1) {
        this.disabledPeriod = true;
        this.scenarioPeriod.periodType = this.scenarioParameters.periodTypes[0];
      }
    });
  }

  ngOnChanges(changes: SimpleChanges) {
    console.log(changes.associatedTemplate.currentValue);
    this.scenarioPeriod.periodOrDate = 'Period';
    if (changes.associatedTemplate.currentValue.length == 1)
      this.scenarioPeriod.periodType = changes.associatedTemplate.currentValue[0];
    if (changes.associatedTemplate.currentValue.length > 1) this.scenarioPeriod.periodType = null;
  }

  setIdentifier(validPeriod: boolean) {
    this.identifierErrorDivIsVisible = false;
    this.duplicatedIdentifier = '';
    if (isNil(this.scenarioPeriod.periodOrDate)) this.scenarioPeriod.identifier = '';
    else
      switch (this.scenarioPeriod.periodOrDate) {
        case 'At entry':
          this.scenarioPeriod.identifier = 'At Entry';
          break;
        case 'At exit':
          this.scenarioPeriod.identifier = 'At Exit';
          break;
        case 'Date':
          this.scenarioPeriod.identifier =
            isNil(this.scenarioPeriod.scenario) ||
            isNil(this.scenarioPeriod.exactDate) ||
            isNil(this.scenarioPeriod.scenario)
              ? ''
              : this.calculateDateIdentifier();
          break;
        case 'Period':
          this.scenarioPeriod.identifier =
            isNil(this.scenarioPeriod.scenario) || isNil(this.scenarioPeriod.year)
              ? ''
              : this.calculatePeriodIdentifier();
          break;
      }
  }

  private calculateDateIdentifier() {
    return `${this.scenarioPeriod.yearType == 'Calendar Year' ? 'CY' : 'FY'}.${
      this.scenarioPeriod.exactDate.getDate() < 10 ? '0' : ''
    }${this.scenarioPeriod.exactDate.getDate()}/${this.scenarioPeriod.exactDate.getMonth() < 10 ? '0' : ''}${
      this.scenarioPeriod.exactDate.getMonth() + 1
    }/${this.scenarioPeriod.exactDate.getFullYear()}.${this.scenarioPeriod.scenario.value
      .substring(0, 2)
      .toUpperCase()}`;
  }

  private calculatePeriodIdentifier(): string {
    return `${this.scenarioPeriod.yearType == 'Calendar Year' ? 'CY' : 'FY'}${
      isNil(this.scenarioPeriod.value) ? '.1Y' : `.${this.calculatePeriodValue()}`
    }.${this.scenarioPeriod.year}.${this.scenarioPeriod.scenario.value.substring(0, 2).toUpperCase()}`;
  }

  private calculatePeriodValue(): string {
    let result = '';
    console.log(this.scenarioPeriod.periodType);
    switch (this.scenarioPeriod.periodType) {
      case 'Month':
        result = `${(
          this.scenarioParameters.months.findIndex((value) => value == this.scenarioPeriod.value) + 1
        ).toString()}M`;
        break;
      case 'Quarter':
        result = `${this.scenarioPeriod.value.toUpperCase()}`;
        break;
      case 'Half year':
        result = `${this.scenarioPeriod.value.toUpperCase()}`;
        break;
    }
    return result;
  }

  private reverseString(str): string {
    return str.split('').reduce((rev, char) => char + rev, '');
  }

  public bindIdentifierToScenarioPeriodInputs() {
    try {
      const potentialSelectedDateOrPeriod = this.periodIdentifierService.extractPotentialSelectedDateOrPeriod(
        this.scenarioPeriod.identifier,
      );
      const tokens: string[] = this.periodIdentifierService.tokenizeIdentifier(this.scenarioPeriod.identifier);
      this.bindTokensToScenarioPeriodInputs(potentialSelectedDateOrPeriod, tokens);
      this.identifierErrorDivIsVisible = false;
    } catch (error) {
      this.identifierErrorDivIsVisible = true;
      this.identifierErrorMessage = error;
      this.resetIdentifierInputsValue();
    }
  }

  private resetIdentifierInputsValue() {
    this.scenarioPeriod.scenario = undefined;
    this.scenarioPeriod.periodOrDate = undefined;
    this.scenarioPeriod.periodType = 'Month';
    this.scenarioPeriod.year = undefined;
    this.scenarioPeriod.yearType = 'Calendar Year';
    this.scenarioPeriod.exactDate = undefined;
  }

  private bindTokensToScenarioPeriodInputs(potentialSelectedDateOrPeriod: string, tokens: string[]) {
    switch (potentialSelectedDateOrPeriod) {
      case 'At entry | At exit':
        if (this.scenarioPeriod.identifier == 'At Entry') this.scenarioPeriod.periodOrDate = 'At entry';
        else if (this.scenarioPeriod.identifier == 'At Exit') this.scenarioPeriod.periodOrDate = 'At exit';
        else
          throw new Error(
            `Identifier can accept only this values/patterns: 'At Entry', 'At Exit', Date Pattern like 'FY.02/12/2020.F' or Period Pattern like 'CY.2Q.2020.A' but found '${this.scenarioPeriod.identifier}'`,
          );
        break;
      case 'Period':
        try {
          this.scenarioPeriod.periodOrDate = 'Period';
          this.scenarioPeriod.yearType = this.periodIdentifierService.createYearTypeFromToken(tokens[0]);
          [this.scenarioPeriod.periodType, this.scenarioPeriod.value] =
            this.periodIdentifierService.createPeriodTypeAndValueFromToken(
              tokens[1],
              this.scenarioParameters.months,
              this.quarters,
              this.halfYears,
              this.annual,
            );
          this.scenarioPeriod.year = this.periodIdentifierService.createYearFromToken(tokens[2]);
          this.scenarioPeriod.scenario = this.periodIdentifierService.createScenarioFromToken(
            tokens[3],
            this.scenarioParameters.scenarios,
          );
        } catch (error) {
          throw new Error(`${error.message}`);
        }
        break;
      case 'Date':
        try {
          this.scenarioPeriod.periodOrDate = 'Date';
          this.scenarioPeriod.yearType = this.periodIdentifierService.createYearTypeFromToken(tokens[0]);
          this.scenarioPeriod.exactDate = this.periodIdentifierService.createExactDateFromToken(tokens[1]);
          this.scenarioPeriod.scenario = this.periodIdentifierService.createScenarioFromToken(
            tokens[2],
            this.scenarioParameters.scenarios,
          );
        } catch (error) {
          this.identifierErrorDivIsVisible = true;
          this.identifierErrorMessage = error;
          this.resetIdentifierInputsValue();
        }
    }
  }

  toUpperCase(identifier: string): string {
    return identifier.toUpperCase();
  }

  searchSectionSuggestions(event, ac?: AutoComplete) {
    isUndefined(this.scenarioPeriod.identifier) ? (this.scenarioPeriod.identifier = '') : noop();
    if (this.identifierDone) {
      this.dynamicIdentifierSuggestions = [];
    } else {
      var parts: string[] = this.scenarioPeriod.identifier.split('.');
      if (parts.length == 4 || (parts.length > 2 && parts[1].includes('/'))) {
        this.dynamicIdentifierSuggestions = this.scenarioParameters.scenarios
          .filter((scen) => scen.value.toLowerCase().includes(parts[parts.length - 1].toLowerCase()))
          .map((scenario) => {
            return `${scenario.value.toUpperCase().substr(0, 2)} (${scenario.value})`;
          });
      } else {
        this.dynamicIdentifierSuggestions = IdentifierMap.PARTSMAP[parts.length - 1].filter((value) =>
          value.toLowerCase().includes(parts[parts.length - 1].toLowerCase()),
        );
        if (this.associatedTemplate.length != 0 && parts.length - 1 == 1) {
          let filterStr: string[] = [];
          this.associatedTemplate.map((period) => {
            if (period[0] == 'A') filterStr.push('Y');
            else filterStr.push(period[0]);
          });

          this.dynamicIdentifierSuggestions = this.dynamicIdentifierSuggestions.filter((element) =>
            filterStr.some((elm) => {
              if (element.length == 3) return elm == element[2];
              return elm == element[1];
            }),
          );
        }
      }
      setTimeout(
        () => {
          !isNil(ac) ? ac.handleDropdownClick(event) : noop();
        },
        !isNil(ac) ? ac.delay : 500,
      );
    }
  }

  buildIdentifier(event, ac?: AutoComplete) {
    isUndefined(this.scenarioPeriod.identifier) ? (this.scenarioPeriod.identifier = '') : noop();
    var parts: string[] = this.scenarioPeriod.identifier.split('.');
    if (parts.length < 2) {
      this.scenarioPeriod.identifier = `${!['At Entry', 'At Exit'].includes(event) ? `${event}.` : `${event}`}`;
      this.identifierDone = ['At Entry', 'At Exit'].includes(event);
    } else {
      if (parts.length == 4 || parts[1].includes('/')) {
        parts[parts.length - 1] =
          parts[1].includes('/') && !(parts.length == 3) ? `${event}` : `${event.toUpperCase().substr(0, 2)}`;
        this.identifierDone = !(parts[1].includes('/') && !(parts.length == 3));
      } else {
        parts[parts.length - 1] = `${event}.`;
      }
      this.scenarioPeriod.identifier = parts.join('.');
      ac.writeValue(this.scenarioPeriod.identifier);
    }
  }

  onIdentifierInsert(event) {
    isUndefined(this.scenarioPeriod.identifier) ? (this.scenarioPeriod.identifier = '') : noop();
    this.scenarioPeriod.identifier = event.target.value;
    this.identifierDone = false;
  }

  onSetPeriodType(event) {
    this.chosenPeriod.emit(event);
  }
}

@NgModule({
  declarations: [ScenarioPeriodComponent],
  imports: [
    AutoCompleteModule,
    CalendarModule,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    SearchDirectiveModule,
    FieldsetModule,
    AutoCompleteModule,
  ],
  exports: [ScenarioPeriodComponent],
})
export class ScenarioPeriodModule {}
