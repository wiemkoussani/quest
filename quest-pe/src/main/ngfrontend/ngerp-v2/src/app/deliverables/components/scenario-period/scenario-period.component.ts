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
  ChangeDetectorRef,
  ɵConsole,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { ControlContainer, NgForm, NgModelGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ScenarioPeriod } from '../../models/scenario-period';
import { isNil, isUndefined } from 'lodash';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { PeriodIdentifierService } from '../../services/period-identifier.service';
import { TitleCasePipe, CommonModule } from '@angular/common';
import { noop } from 'rxjs';
import { IdentifierMap } from '../../config/period-identifier-config';
import { AutoComplete, AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { FieldsetModule } from 'primeng/fieldset';
import { SearchDirectiveModule, AuditComponent } from 'utils-lib';
import { Parameter } from 'models-lib';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { TooltipModule } from 'primeng/tooltip';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ConfirmationDialogService } from 'window-lib';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'app-scenario-period',
  templateUrl: './scenario-period.component.html',
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  styleUrls: ['./scenario-period.component.css'],
})
export class ScenarioPeriodComponent extends AuditComponent implements OnInit, OnChanges {
  static MAX_YEAR: number = 2100;
  static MIN_YEAR: number = 1900;
  @Input() isInputMode: boolean;
  @Input() insideCol: boolean = false;
  @Input() submitted: Boolean;
  @Input() duplicatedIdentifier: string = '';
  @Input() atEntryMetrics: boolean;
  @Input() isAdderMode: boolean = false;
  @Input() periods: string[] = [];
  @ViewChild('periodGroup', { static: false }) periodGroup: NgModelGroup;
  @Input() associatedPeriod: string[] = [];
  @Input() associatedScenario: Parameter[] = [];
  @Input() date: Date;
  @Output() chosenPeriod: EventEmitter<any> = new EventEmitter<any>();
  @Output() chosenScenario: EventEmitter<any> = new EventEmitter<any>();
  @Output() periodAsInput: EventEmitter<any> = new EventEmitter<any>();
  @Output() addedPeriodList: EventEmitter<any> = new EventEmitter<any>();
  @Input() data: any;
  @Input() existingIdentifiers = [];
  periodList: Set<String> = new Set<String>();
  defaultAssociatedScenario: Parameter[] = [];
  defaultAssociatedPeriods: string[] = [];
  quarters = ['1Q', '2Q', '3Q', '4Q'];
  halfYears = ['1H', '2H'];
  annual = ['1Y'];
  yearNatureSuggestionList = ['Calendar Year', 'Fiscal Year'];
  scenarioParameters: any = [];
  periodTypeToSuggestionsMap: Map<string, any[]> = new Map();
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  identifierErrorDivIsVisible: boolean = false;
  identifierErrorMessage: string;
  dynamicIdentifierSuggestions: any[] = [];
  identifierDone: boolean = false;
  disabledPeriod: boolean = false;
  disabledScenario: boolean = false;
  editMode: Boolean = false;
  placeholder: string;
  pendingScenario: ScenarioPeriod;
  duplicate;
  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public titleCasePipe: TitleCasePipe,
    private deliverableTaskService: DeliverableTaskService,
    private periodIdentifierService: PeriodIdentifierService,
    private cd: ChangeDetectorRef,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super(sharedService);
    this.translateService.get('METRICS').subscribe((res) => {
      this.placeholder = res.ADD_IDENTIFIER;
      this.duplicate = res.DUPLICATE;
    });
  }

  @Input('scenarioPeriod') set scenarioPer(scenario: ScenarioPeriod) {
    if (!isNil(scenario)) {
      if (!this.scenarioParameters || !this.scenarioParameters.scenarios || !this.scenarioParameters.months) {
        this.pendingScenario = scenario;
        return;
      }
      this.processScenario(scenario);
    }
  }

  ngOnInit() {
    this.getPeriodsParameters();
    if (!isNil(this.associatedPeriod) && this.associatedPeriod.length != 0) {
      this.scenarioParameters.periodTypes = [];
      this.scenarioParameters.periodTypes = [...this.associatedPeriod];
      this.scenarioParameters.periodTypes = this.scenarioParameters.periodTypes.filter(
        (period, index) => this.scenarioParameters.periodTypes.indexOf(period) === index,
      );
      if (!this.editMode) this.scenarioPeriod.periodOrDate = 'Period';
      this.defaultAssociatedPeriods = [...this.scenarioParameters.periodTypes];
    } else {
      this.defaultAssociatedPeriods = [...this.scenarioParameters.periodTypes];
    }

    if (this.scenarioParameters.periodTypes.length == 1) {
      this.scenarioPeriod.periodType = this.scenarioParameters.periodTypes[0];
      this.disabledPeriod = true;
    }
    if (!isNil(this.associatedScenario) && this.associatedScenario.length != 0) {
      this.scenarioParameters.scenarios = [];
      this.scenarioParameters.scenarios = this.associatedScenario.filter(
        (elem, index, self) =>
          self.findIndex((t) => {
            return t.id === elem.id;
          }) === index,
      );
      this.defaultAssociatedScenario = this.scenarioParameters.scenarios;
      if (!this.editMode) this.scenarioPeriod.periodOrDate = 'Period';
    } else {
      this.defaultAssociatedScenario = this.scenarioParameters.scenarios;
    }
    if (this.scenarioParameters.scenarios.length == 1) {
      this.scenarioParameters.scenarios.map((scenario) => (this.scenarioPeriod.scenario = scenario));
    }
    this.periods.map((period) => this.periodList.add(period));
    if (this.pendingScenario) {
      this.processScenario(this.pendingScenario);
      this.pendingScenario = null;
    }
  }

  getPeriodsParameters() {
    this.scenarioParameters = this.parameterStorageService.periodsParameters;
    this.selectDefaultValues();
    this.periodTypeToSuggestionsMap.set('Month', this.scenarioParameters.months);
    this.periodTypeToSuggestionsMap.set('Quarter', this.quarters);
    this.periodTypeToSuggestionsMap.set('Half year', this.halfYears);
    if (this.isInputMode == true && this.associatedScenario != null && this.associatedScenario.length != 0) {
      this.scenarioParameters.scenarios = [...this.associatedScenario];
    }
  }

  selectDefaultValues() {
    if (!this.editMode) {
      this.scenarioParameters.scenarios.forEach((scenario: any) => {
        if (scenario.defaultValue) {
          this.scenarioPeriod.scenario = { ...scenario };
        }
      });
    }
  }

  ngOnChanges(changes: SimpleChanges) {
    // this.deliverableTaskService.getScenarioParameters().subscribe(res => {
    if (changes['associatedScenario'] !== undefined) {
      if (!this.editMode) this.scenarioPeriod.periodOrDate = 'Period';

      if (
        changes['associatedScenario'].currentValue == null ||
        changes['associatedScenario'].currentValue.length == 0
      ) {
        this.scenarioParameters.scenarios = [...this.defaultAssociatedScenario];
      } else if (changes.associatedScenario.currentValue.length != 0) {
        this.scenarioParameters.scenarios = [];
        this.scenarioParameters.scenarios = this.associatedScenario.filter(
          (elem, index, self) =>
            self.findIndex((t) => {
              return t.id === elem.id;
            }) === index,
        );
      }

      if (
        this.isInputMode != true &&
        changes.associatedScenario.currentValue != null &&
        changes.associatedScenario.currentValue.length == 1
      ) {
        this.scenarioPeriod.scenario = changes.associatedScenario.currentValue[0];
        this.scenarioParameters.scenarios = [...this.defaultAssociatedScenario];
      }
    }

    if (changes['associatedPeriod'] !== undefined) {
      if (!this.editMode) this.scenarioPeriod.periodOrDate = 'Period';
      if (changes.associatedPeriod.currentValue.length == 0) {
        if (!this.editMode) this.scenarioPeriod.periodType = null;
      } else if (changes.associatedPeriod.currentValue.length != 0) {
        this.scenarioParameters.periodTypes = [];
        this.scenarioParameters.periodTypes = changes.associatedPeriod.currentValue;
      }

      if (this.isInputMode != true && changes.associatedPeriod.currentValue.length == 1) {
        this.scenarioPeriod.periodType = changes.associatedPeriod.currentValue[0];
        this.scenarioParameters.periodTypes = [...this.defaultAssociatedPeriods];
      }
    }
  }

  setIdentifier(validPeriod: boolean) {
    this.identifierErrorDivIsVisible = false;
    this.duplicatedIdentifier = '';
    if (isNil(this.scenarioPeriod.periodOrDate)) this.scenarioPeriod.identifier = '';
    else {
      switch (this.scenarioPeriod.periodOrDate) {
        case 'Date':
          this.scenarioPeriod.identifier = isNil(this.scenarioPeriod.exactDate) ? '' : this.calculateDateIdentifier();
          break;
        case 'Period':
          this.scenarioPeriod.identifier = this.calculatePeriodIdentifier();
          break;
      }
    }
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
      console.log(error);
      this.identifierErrorDivIsVisible = true;
      this.identifierErrorMessage = `Wrong identifier. Please follow these examples: FY.1M.2021.AU, 1M.2021.AU, 2Q.2021, 2021.AU, 2021`;
      this.resetIdentifierInputsValue();
    }
  }

  public resetIdentifierInputsValue() {
    this.scenarioPeriod.scenario = undefined;
    this.scenarioPeriod.periodOrDate = undefined;
    this.scenarioPeriod.periodType = 'Month';
    this.scenarioPeriod.year = undefined;
    this.scenarioPeriod.yearType = 'Calendar Year';
    this.scenarioPeriod.exactDate = undefined;
  }

  toUpperCase(identifier: string): string {
    return identifier.toUpperCase();
  }

  searchSectionSuggestions(event, ac?: AutoComplete) {
    if (this.scenarioPeriod.identifier == undefined) {
      this.scenarioPeriod.identifier = '';
    }
    if (this.identifierDone) {
      this.dynamicIdentifierSuggestions = [];
    } else {
      const tokens: string[] = this.scenarioPeriod.identifier.split('.');
      if (
        (tokens[0].length == 4 && tokens.length == 2) ||
        (tokens[1] != undefined && tokens[1].length == 4 && tokens.length == 3) ||
        tokens.length == 4 ||
        (tokens.length > 2 && (tokens[1].includes('/') || !['CY', 'FY'].includes(tokens[0])))
      ) {
        this.dynamicIdentifierSuggestions = this.scenarioParameters.scenarios
          .filter((scenario) => scenario.value.toLowerCase().includes(tokens[tokens.length - 1].toLowerCase()))
          .map((scenario) => {
            return `${scenario.value.toUpperCase().substr(0, 2)} (${scenario.value})`;
          });
      } else {
        let index: number;
        if (tokens[0] == '') {
          index = tokens.length - 1;
        } else {
          index = ['CY', 'FY'].includes(tokens[0]) ? tokens.length - 1 : tokens.length;
        }
        console.log({ b: JSON.parse(JSON.stringify(this.dynamicIdentifierSuggestions)) });
        this.dynamicIdentifierSuggestions = IdentifierMap.PARTSMAP[index].filter((value) =>
          value.toLowerCase().includes(tokens[tokens.length - 1].toLowerCase()),
        );
        console.log({ a: JSON.parse(JSON.stringify(this.dynamicIdentifierSuggestions)) });

        if (this.associatedPeriod.length != 0 && [0, 1].includes(index)) {
          let filterStr: string[] = [];
          this.associatedPeriod.map((period) => {
            if (period[0] == 'A') filterStr.push('Y');
            else filterStr.push(period[0]);
          });

          this.dynamicIdentifierSuggestions = this.dynamicIdentifierSuggestions.filter((element) =>
            filterStr.some((elm) => {
              if (element.length == 3) return elm == element[2];
              return elm == element[1];
            }),
          );
          index == 0
            ? (this.dynamicIdentifierSuggestions = ['CY', 'FY', ...this.dynamicIdentifierSuggestions])
            : noop();
          this.dynamicIdentifierSuggestions = this.dynamicIdentifierSuggestions.filter(
            (per, index) => this.dynamicIdentifierSuggestions.indexOf(per) == index,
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

  buildIdentifier(event: any, ac?: AutoComplete) {
    if (this.scenarioPeriod.identifier == undefined) {
      this.scenarioPeriod.identifier = '';
    }
    const tokens: string[] = this.scenarioPeriod.identifier.split('.');
    console.log({ tokens });
    if (
      tokens.length == 4 ||
      this.isDateToken(tokens[1]) ||
      (tokens.length == 3 && !this.isYearNatureToken(tokens[0]))
    ) {
      this.identifierDone = !(this.isDateToken(tokens[1]) || (tokens.length == 3 && this.isYearNatureToken(tokens[0])));
      tokens[tokens.length - 1] = !this.identifierDone ? `${event.value}` : `${event.value.toUpperCase().substr(0, 2)}`;
    } else if (tokens.length - 1 == 0 && event.value.length == 4) {
      tokens[tokens.length - 1] = `${event.value}`;
      this.identifierDone = true;
    } else if (tokens[tokens.length - 2] != undefined && tokens[tokens.length - 2].length == 4) {
      tokens[tokens.length - 1] = `${event.value.toUpperCase().substr(0, 2)}`;
      this.identifierDone = true;
    } else {
      if (
        event.value.includes('M') ||
        event.value.includes('Q') ||
        event.value.includes('H') ||
        event.value.includes('FY') ||
        event.value.includes('CY')
      ) {
        tokens[tokens.length - 1] = `${event.value}.`;
      } else {
        tokens[tokens.length - 1] = `${event.value}`;
      }
      this.identifierDone = false;
    }
    this.scenarioPeriod.identifier = tokens.join('.');
    ac.writeValue(this.scenarioPeriod.identifier);
  }

  onIdentifierInsert(event) {
    if (this.scenarioPeriod.identifier == undefined) {
      this.scenarioPeriod.identifier = '';
    }
    this.scenarioPeriod.identifier = event.target.value;
    this.identifierDone = false;
  }

  onSetPeriodType(event) {
    this.chosenPeriod.emit(event);
  }

  onSetScenario(event) {
    this.chosenScenario.emit(event);
  }

  addPeriod() {
    this.periodList.add(this.scenarioPeriod.identifier);
    const output = Array.from(this.periodList);
    console.log(output);
    this.addedPeriodList.emit(output);
  }

  retrievePeriod(period: String) {
    this.periodList.delete(period);
  }

  emitPeriod() {
    if (
      this.scenarioPeriod.year <= ScenarioPeriodComponent.MAX_YEAR &&
      this.scenarioPeriod.year >= ScenarioPeriodComponent.MIN_YEAR
    ) {
      let exists = this.existingIdentifiers.some((item) => item === this.scenarioPeriod.identifier);
      if (exists) {
        this.confirmationDialogService.displayAlertModal(this.duplicate);
        return;
      }
      this.periodAsInput.emit(this.scenarioPeriod);
    } else {
      this.confirmationDialogService.displayAlertModal(
        `Year is not between ${ScenarioPeriodComponent.MIN_YEAR} and ${ScenarioPeriodComponent.MAX_YEAR}.`,
      );
    }
    this.scenarioPeriod = new ScenarioPeriod();
  }

  private processScenario(scenario: ScenarioPeriod) {
    if (!isNil(scenario.identifier)) {
      this.editMode = true;
    }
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
    if (this.scenarioPeriod.identifier != null && this.scenarioParameters.months != null) {
      this.bindIdentifierToScenarioPeriodInputs();
    }
  }

  private calculateDateIdentifier() {
    let result = '';
    if (!isNil(this.scenarioPeriod.yearType)) {
      if (this.scenarioPeriod.yearType == 'Calendar Year') result += 'CY.';
      else result += 'FY.';
    }
    result += `${this.scenarioPeriod.exactDate.getDate() < 10 ? '0' : ''}${this.scenarioPeriod.exactDate.getDate()}/${
      this.scenarioPeriod.exactDate.getMonth() < 10 ? '0' : ''
    }${this.scenarioPeriod.exactDate.getMonth() + 1}/${this.scenarioPeriod.exactDate.getFullYear()}`;
    if (!isNil(this.scenarioPeriod.scenario)) {
      result += `.${this.scenarioPeriod.scenario.value.substring(0, 2).toUpperCase()}`;
    }

    return result;
  }

  private calculatePeriodIdentifier(): string {
    console.log(this.scenarioPeriod);
    let result: string = '';
    if (!isNil(this.scenarioPeriod.yearType)) {
      if (this.scenarioPeriod.yearType == 'Calendar Year') {
        result += 'CY.';
      } else {
        result += 'FY.';
      }
    }
    if (!isNil(this.scenarioPeriod.value)) {
      result += this.calculatePeriodValue();
    }
    result += isNil(this.scenarioPeriod.year) ? '' : this.scenarioPeriod.year;
    if (!isNil(this.scenarioPeriod.scenario)) {
      result += `.${this.scenarioPeriod.scenario.value.substring(0, 2).toUpperCase()}`;
    }
    return result;
  }

  private calculatePeriodValue(): string {
    let result = '';
    console.log(this.scenarioPeriod);
    switch (this.scenarioPeriod.periodType) {
      case 'Month':
        result = `${(
          this.scenarioParameters.months.findIndex((value) => value == this.scenarioPeriod.value) + 1
        ).toString()}M.`;
        break;
      case 'Quarter':
        result = `${this.scenarioPeriod.value.toUpperCase()}.`;
        break;
      case 'Half year':
        result = `${this.scenarioPeriod.value.toUpperCase()}.`;
        break;
    }
    return result;
  }

  private bindTokensToScenarioPeriodInputs(potentialSelectedDateOrPeriod: string, tokens: string[]) {
    console.log({ potentialSelectedDateOrPeriod });
    console.log({ tokens });
    for (let i = 0; i < tokens.length; i++) {
      if (tokens[i] == '') {
        throw new Error(``);
      }
    }
    switch (potentialSelectedDateOrPeriod) {
      case 'Period':
        try {
          this.scenarioPeriod.periodOrDate = 'Period';
          const yearTypeSkipped: boolean = !['CY', 'FY'].includes(tokens[0]);
          const yearPeriodIndexSkipped: boolean = yearTypeSkipped ? tokens[0].length == 4 : tokens[1].length == 4;
          const scenarioSkipped: boolean = tokens[tokens.length - 1].length != 2;
          this.scenarioPeriod.yearType = yearTypeSkipped
            ? null
            : this.periodIdentifierService.createYearTypeFromToken(tokens[0]);
          [this.scenarioPeriod.periodType, this.scenarioPeriod.value] =
            this.periodIdentifierService.createPeriodTypeAndValueFromToken(
              yearTypeSkipped ? tokens[0] : tokens[1],
              this.scenarioParameters.months,
              this.quarters,
              this.halfYears,
              this.annual,
            );
          const yearToken =
            tokens[0].length == 4
              ? tokens[0]
              : yearTypeSkipped
              ? tokens[1]
              : tokens[1].length == 4
              ? tokens[1]
              : tokens[2];
          this.scenarioPeriod.year = this.periodIdentifierService.createYearFromToken(yearToken);
          const scenarioToken = this.extractScenarioToken(yearTypeSkipped, yearPeriodIndexSkipped, tokens);
          if (!scenarioSkipped) {
            this.scenarioPeriod.scenario = this.periodIdentifierService.createScenarioFromToken(
              scenarioToken,
              this.scenarioParameters.scenarios,
            );
          } else {
            this.scenarioPeriod.scenario = null;
          }
          console.log({ scenarioPeriod: this.scenarioPeriod });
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
          this.identifierErrorMessage = `Wrong identifier. Please follow these examples: FY.1M.2021.AU, 1M.2021.AU, 2Q.2021, 2021.AU, 2021`;

          //this.resetIdentifierInputsValue();
          throw new Error(`${error.message}`);
        }
    }
  }

  private extractScenarioToken(yearTypeSkipped: boolean, yearPeriodIndexSkipped: boolean, tokens: string[]) {
    let i = 3;
    if (yearTypeSkipped) i--;
    if (yearPeriodIndexSkipped) i--;
    return tokens[i];
  }

  private isYearNatureToken(token: string) {
    return ['CY', 'FY'].includes(token);
  }

  private isDateToken(token: string) {
    if (token == undefined) return false;
    return token.includes('/');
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
    FroalaViewModule,
    TooltipModule,
    TranslateModule,
  ],
  exports: [ScenarioPeriodComponent],
})
export class ScenarioPeriodModule {}
