import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { UntypedFormBuilder, FormGroup, NgForm } from '@angular/forms';
import { TemplateService } from '../../services/template.service';
import { WindowService, WindowConfigService, DynamicWindowComponent, ConfirmationDialogService } from 'window-lib';
import { SubmitTemplateDataComponent } from '../templates/submit-template-data/submit-template-data.component';
import { LARGE, AuditComponent } from 'utils-lib';

import { MetricInstanceService } from '../../services/metric-instance.service';
import { MetricTemplateInstance } from '../../models/MetricTemplateInstance';
import { filter, switchMap, tap } from 'rxjs/operators';
import { TitleCasePipe } from '@angular/common';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { TemplateInstance } from '../../models/TemplateInstance';
import { ScenarioPeriod } from '../../models/scenario-period';
import { ScenarioPeriodComponent } from '../scenario-period/scenario-period.component';
import { TemplatePeriod } from '../../models/template-period';
import { Parameter, EntityEnum, NotificationTypeEnum, NotificationStatusEnum } from 'models-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'add-metric-template-instance',
  templateUrl: './add-metric-template-instance.component.html',
  styleUrls: ['./add-metric-template-instance.component.css'],
})
export class AddMetricTemplateInstanceComponent extends AuditComponent implements OnInit {
  @Output() chosenMetric: EventEmitter<any> = new EventEmitter<any>();
  @ViewChild('form', { static: true }) ngForm: NgForm;
  @ViewChild(ScenarioPeriodComponent, { static: true }) scenarioPeriodComponent: ScenarioPeriodComponent;

  addMetricForm: FormGroup;
  usedToSearch: boolean = false;
  templates = [];
  templateInstanceRepresentation: any;
  window: DynamicWindowComponent;
  templateDisabled: boolean = true;
  metrics: any[] = [];
  showMetricSelector: boolean;
  metricTemplateInstance = new MetricTemplateInstance();
  submitted: boolean = false;
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  associatedTemplate: TemplatePeriod[] = [];
  defaultAssociatedTemplate: TemplatePeriod[] = [];
  associatedPeriod: string[] = [];
  associatedScenario: Parameter[] = [];
  categoriesList: any[] = [];
  selectedMetric: any;
  metricCategory: string;
  private isFrozen: boolean = false;
  constructor(
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public titleCasePipe: TitleCasePipe,
    public searchService: SearchService,
    private fb: UntypedFormBuilder,
    private templateService: TemplateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private metricInstanceService: MetricInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.isDisabledIdentifier();
    this.addMetricForm = this.ngForm.form;
    const getTemplateStrategy = isNil(this.data.companyId)
      ? this.templateService.getAllTemplates()
      : this.metricInstanceService.getAllTemplatesByCompanyIdAndCategory(this.data.companyId, this.data.category);
    !this.usedToSearch
      ? getTemplateStrategy.subscribe((res) => {
          res.map((template) => {
            if (template.categoryParam != null)
              if (this.categoriesList.indexOf(template.categoryParam.value) < 0)
                this.categoriesList.push(template.categoryParam.value);
          });
          console.log('data metric ', this.categoriesList);
          if (!isNil(this.data) && !isNil(this.data.relatedRule) && this.data.relatedRule.length != 0) {
            let defaultPeriod = false;
            let defaultScenario = false;
            let defaultTemplates = false;
            res.map((tem) => {
              this.data.relatedRule.map((choice) => {
                if (choice.template == null) defaultTemplates = true;
                else if (tem.id == choice.template.id) this.templates.push(tem);
                if (choice.period != null) this.associatedPeriod.push(choice.period);
                if (choice.period == null) defaultPeriod = true;
                if (choice.scenario != null) this.associatedScenario.push(choice.scenario);
                if (choice.scenario == null) defaultScenario = true;
              });
            });

            if (defaultPeriod || this.data.forcedVisibility == true)
              this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];

            if (defaultScenario || this.data.forcedVisibility == true) this.associatedScenario = [];

            if (defaultTemplates || this.data.forcedVisibility == true) {
              isNil(this.data.category)
                ? (this.templates = res)
                : (this.templates = res.filter((template) => template.categoryParam.value == this.data.category));
            } else {
              this.templates = this.templates.filter((period, index) => this.templates.indexOf(period) === index);
              if (this.templates.length == 1) {
                this.metricTemplateInstance.templateDto = this.templates[0];
                this.openFillTemplateInstanceWindow();
              }
              if (isNil(this.data.category)) {
                let templatesToAddWithRulesWhenCategoryNull: any[] = [];
                this.templates.map((template) => {
                  this.categoriesList = this.categoriesList.filter(
                    (category) => category != template.categoryParam.value,
                  );
                });
                if (this.categoriesList.length > 0)
                  res.map((template) => {
                    let equal = false;
                    this.categoriesList.map((category) => {
                      if (category == template.categoryParam.value) equal = true;
                    });
                    if (equal) templatesToAddWithRulesWhenCategoryNull.push(template);
                  });
                templatesToAddWithRulesWhenCategoryNull.map((tem) => {
                  this.templates.push(tem);
                });
              }
            }
          } else {
            if (isNil(this.data.category)) {
              this.templates = res;
            } else {
              this.templates = res
                .filter((template) => template.categoryParam != null)
                .filter((template) => template.categoryParam.value == this.data.category);
            }
          }
          this.defaultAssociatedTemplate = [...this.templates];
        })
      : noop();
    !isNil(this.data) ? (this.metricTemplateInstance = this.convertMetricToForm(this.data.metric)) : noop();
    if (this.usedToSearch) {
      this.templateService.getTemplatesByCategory(this.metricCategory).subscribe((res) => {
        this.templates = [...res];
      });
      if (!isNil(this.data.selectedOptions)) {
        if (!isNil(this.data.selectedOptions.template)) {
          this.metricTemplateInstance.templateDto = { ...this.data.selectedOptions.template };
          this.showMetricSelector = true;
          this.selectedMetric = { ...this.data.selectedOptions, label: this.data.selectedOptions.name };
        }
        this.metricTemplateInstance.period.identifier = this.data.selectedOptions.identifier;
      }
      this.addMetricForm.statusChanges
        .pipe(
          filter((status) => {
            return (
              this.scenarioPeriodComponent.periodGroup.valid &&
              !isNil(this.scenarioPeriodComponent.scenarioPeriod) &&
              !isNil(this.scenarioPeriodComponent.scenarioPeriod.identifier) &&
              !isNil(this.metricTemplateInstance.templateDto) &&
              !isNil(this.selectedMetric)
            );
          }),
          // switchMap(() => this.metricInstanceService.searchMetricTemplateInstance(this.metric.company.id, this.scenarioPeriodComponent.scenarioPeriod.identifier))
        )
        .subscribe((v) => {
          this.selectedMetric.identifier = this.scenarioPeriodComponent.scenarioPeriod.identifier;
          this.selectedMetric.template = this.metricTemplateInstance.templateDto;
          this.selectedMetric.metricIdentifier = `${this.selectedMetric.label}-${this.scenarioPeriodComponent.scenarioPeriod.identifier}`;
          this.chosenMetric.emit(this.selectedMetric);
        });
    }
    !isNil(this.data.isFinancialMetrics) ? (this.metricTemplateInstance.category = 'Financial') : noop();
  }

  fillTemplateInstanceData(): void {
    this.metricTemplateInstance.templateData = null;

    this.templateService
      .getLastTemplateInstance(this.metricTemplateInstance.templateDto.id)
      .pipe(
        tap((templateInstance) => {
          this.metricTemplateInstance.category = templateInstance.category.value;
          this.metricTemplateInstance.templateInstanceId = templateInstance.id;
          this.templateInstanceRepresentation = JSON.parse(templateInstance.representation);
        }),
      )
      .subscribe();
  }

  openFillTemplateInstanceWindow() {
    !isNil(this.window) ? this.windowService.closeWindow(this.window) : noop();
    this.metricTemplateInstance.templateData = null;
    console.log(this.metricTemplateInstance.templateDto);

    this.templateService
      .getLastTemplateInstance(this.metricTemplateInstance.templateDto.id)
      .pipe(
        tap((templateInstance) => {
          this.metricTemplateInstance.category = templateInstance.category.value;
          this.metricTemplateInstance.templateInstanceId = templateInstance.id;
          this.templateInstanceRepresentation = JSON.parse(templateInstance.representation);
        }),
        switchMap((templateInstance) =>
          this.windowService.openWindowDeprecated(
            SubmitTemplateDataComponent,
            {
              metricTemplateInstance: {
                period: this.scenarioPeriodComponent.scenarioPeriod,
                category: this.metricTemplateInstance.category,
                templateDto: this.metricTemplateInstance.templateDto,
              },
              templateSchema: this.templateInstanceRepresentation,
              displayMode: !isNil(templateInstance.displayMode) ? templateInstance.displayMode : 'FULLGROUP_HALFMETRIC',
              companyId: this.metricTemplateInstance.company.id,
            },
            this.windowConfigService.createConfig(
              LARGE,
              `${this.metricTemplateInstance.company.name}  ${this.scenarioPeriodComponent.scenarioPeriod.identifier} - ${this.metricTemplateInstance.templateDto.name}`,
            ),
          ),
        ),
        switchMap((window: DynamicWindowComponent) => {
          this.window = window;
          return window.onDataChange;
        }),
      )
      .subscribe((submission: any) => {
        console.log(submission);

        this.metricTemplateInstance.templateData = submission.submission;
        this.windowService.closeWindow(this.window);
      });
  }

  openEditTemplateInstanceWindow() {
    !isNil(this.window) ? this.windowService.closeWindow(this.window) : noop();
    this.templateService
      .getTemplateInstanceById(this.metricTemplateInstance.templateInstanceId)
      .pipe(
        switchMap((templateInstance) => {
          const data = {
            ...this.data,
            templateInstanceId: templateInstance.id,
            templateId: this.data?.metric?.templateDto?.id,
            templateSchema: JSON.parse(templateInstance.representation),
            submission: !isNil(this.metricTemplateInstance.templateData)
              ? this.metricTemplateInstance.templateData
              : this.data.metric.templateInstanceData,
            displayMode: !isNil(templateInstance.displayMode) ? templateInstance.displayMode : 'FULLGROUP_HALFMETRIC',
            companyId: this.metricTemplateInstance.company.id,
            metricTemplateInstance: {
              ...this.data.metric,
              category: this.metricTemplateInstance.category,
              period: this.scenarioPeriodComponent.scenarioPeriod,
              templateDto: this.metricTemplateInstance.templateDto,
            },
          };
          data.readOnly = data.readOnly || this.isFrozen;
          return this.windowService.openWindowDeprecated(
            SubmitTemplateDataComponent,
            data,
            this.windowConfigService.createConfig(
              LARGE,
              `${this.metricTemplateInstance.company.name}  ${this.scenarioPeriodComponent.scenarioPeriod.identifier} - ${this.metricTemplateInstance.templateDto.name}`,
            ),
          );
        }),
        switchMap((window: DynamicWindowComponent) => {
          this.window = window;
          return window.onDataChange;
        }),
        tap(),
      )
      .subscribe((submission: any) => {
        console.log();

        this.metricTemplateInstance.templateData = submission.submission;
        this.windowService.closeWindow(this.window);
      });
  }

  validTemplateOrDocument() {
    return !isNil(this.metricTemplateInstance.templateDto) || this.metricTemplateInstance.document.length != 0;
  }

  save(period) {
    if (isNil(this.metricTemplateInstance.templateDto) || this.metricTemplateInstance.templateDto.length == 0) {
      this.confirmationDialogService.displayAlertModal('Template is required');
      return;
    }
    if (this.addMetricForm.invalid || !this.validTemplateOrDocument()) {
      return;
    }
    this.metricTemplateInstance.period.convertTitleCaseToEnum(period);
    console.log(this.metricTemplateInstance);
    this.metricTemplateInstance.document =
      isNil(this.metricTemplateInstance.document) || this.metricTemplateInstance.document.length == 0
        ? null
        : this.metricTemplateInstance.document[0];
    if (!isNil(this.data.metric.id)) {
      this.metricInstanceService
        .updateMetricInstance(this.data.metric.id, this.metricTemplateInstance)
        .subscribe(() => this.dataChangeEvent.emit(this.metricTemplateInstance.category));
      this.closeEvent.emit();
      this.dataChangeEvent.emit();
    } else {
      console.log(this.metricTemplateInstance);
      if (!isNil(this.metricTemplateInstance.templateDto)) {
        this.metricInstanceService.checkExistMetricTemplateInstance(this.metricTemplateInstance).subscribe((res) => {
          if (res) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'combination Template & Period & company exist',
              'Existing Metrics',
            );
          } else {
            this.saveMetricInstance();
          }
        });
      } else {
        this.saveMetricInstance();
      }
    }
  }

  saveMetricInstance() {
    this.metricInstanceService.saveMetricInstance(this.metricTemplateInstance).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.METRIC,
        );
        this.closeEvent.emit();
        this.dataChangeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.METRIC,
        );
      },
    );
  }

  convertMetricToForm(metricToBeConverted) {
    console.log(metricToBeConverted);
    if (!isNil(metricToBeConverted.id)) {
      let metric: MetricTemplateInstance = new MetricTemplateInstance();
      metric.id = metricToBeConverted.id;
      metric.category = metricToBeConverted.category;
      metric.company = metricToBeConverted.company;
      metric.period.convertTitleCaseToEnum(metricToBeConverted.period);
      metric.templateDto = metricToBeConverted.templateDto;
      metric.templateInstanceId = metricToBeConverted.templateInstanceId;
      metric.templateData = metricToBeConverted.templateData;
      metric.document = !isNil(metricToBeConverted.document) ? [metricToBeConverted.document] : [];
      return metric;
    }
    return metricToBeConverted;
  }

  cancel() {
    this.closeEvent.emit();
  }

  getCorrespondingMetrics(metric) {
    this.showMetricSelector = true;
    this.templateService
      .getLastTemplateInstance(metric.id)
      .subscribe((v: TemplateInstance) => this.extractMetrics(JSON.parse(v.representation)));
  }

  extractMetrics(templateInstanceRepresentation) {
    this.metrics = [];
    let metricGroupList: any[] = [];
    templateInstanceRepresentation.components.map((group) => metricGroupList.push(group.components));
    metricGroupList.map((metricGroup) => {
      metricGroup.map((metric) => this.metrics.push({ id: metric.data.id, key: metric.key, label: metric.label }));
    });
  }

  emmitChosenMetric(metric: any) {
    this.scenarioPeriodComponent.periodGroup.valid &&
    !isNil(this.scenarioPeriodComponent.scenarioPeriod) &&
    !isNil(this.scenarioPeriodComponent.scenarioPeriod.identifier)
      ? (metric.metricIdentifier = `${metric.label}-${this.scenarioPeriodComponent.scenarioPeriod.identifier}`)
      : noop();
    this.selectedMetric = { ...metric };
    if (
      this.scenarioPeriodComponent.periodGroup.valid &&
      !isNil(this.scenarioPeriodComponent.scenarioPeriod) &&
      !isNil(this.scenarioPeriodComponent.scenarioPeriod.identifier) &&
      !isNil(this.metricTemplateInstance.templateDto)
    ) {
      metric.identifier = this.scenarioPeriodComponent.scenarioPeriod.identifier;
      metric.template = this.metricTemplateInstance.templateDto;
      this.chosenMetric.emit(metric);
    }
  }
  setPeriodRelatedToTemplate(event) {
    if (!isNil(this.data.relatedRule)) {
      this.associatedPeriod = [];
      this.associatedScenario = [];
      let defaultPeriod: boolean = false;
      let defaultScenario: boolean = false;
      this.data.relatedRule.map((choice) => {
        if (choice.template != null) {
          if (event.id == choice.template.id && choice.period != null) this.associatedPeriod.push(choice.period);
          if (event.id == choice.template.id && choice.period == null) defaultPeriod = true;

          if (event.id == choice.template.id && choice.scenario != null) {
            this.associatedScenario.push(choice.scenario);
          }
          if (event.id == choice.template.id && choice.scenario == null) defaultScenario = true;
        }
      });

      if (defaultPeriod) this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
      else if (this.associatedPeriod.length > 1) {
        this.associatedPeriod.filter((period, index) => this.associatedPeriod.indexOf(period) === index);
      }

      if (defaultScenario) this.associatedScenario = [];
      else if (this.associatedScenario.length > 1) {
        this.associatedScenario = this.associatedScenario.filter(
          (elem, index, self) =>
            self.findIndex((t) => {
              return t.id === elem.id;
            }) === index,
        );
      }
    }
  }
  getPeriod(event) {
    let relatedScenario = [];
    let chosenTemplate: any[] = [];
    let existingPeriod = false;
    let defaultPeriod = false;
    let defaultTemplate = false;
    let defaultScenario = false;
    if (!isNil(this.data.relatedRule) && this.data.forcedVisibility != true)
      this.data.relatedRule.map((choice) => {
        if (choice.period == null) defaultPeriod = true;
        if (choice.period == event) {
          existingPeriod = true;
          if (choice.template != null) chosenTemplate.push(choice.template);
          else if (choice.template == null) defaultTemplate = true;
          if (choice.scenario != null) {
            relatedScenario.push(choice.scenario);
          } else {
            defaultScenario = true;
          }
        }
      });
    if (!defaultPeriod) {
      if (existingPeriod) {
        if (chosenTemplate.length == 1 && !defaultTemplate) {
          this.metricTemplateInstance.templateDto = chosenTemplate[0];
          if (this.templates.length > 1) this.openFillTemplateInstanceWindow();
          this.templates = [...this.defaultAssociatedTemplate];
        }
        if (chosenTemplate.length > 1) {
          this.metricTemplateInstance.templateDto = null;
          this.templates = chosenTemplate.filter(
            (elem, index, self) =>
              self.findIndex((t) => {
                return t.id === elem.id;
              }) === index,
          );
        }
        if (defaultScenario) this.associatedScenario = [];
        else if (relatedScenario.length != null) {
          this.associatedScenario = relatedScenario.filter(
            (elem, index, self) =>
              self.findIndex((t) => {
                return t.id === elem.id;
              }) === index,
          );
        }
      } else this.associatedScenario = [];

      this.associatedPeriod = this.associatedPeriod;
      this.associatedScenario = this.associatedScenario;
    }
  }
  getScenario(event) {
    console.log('event', event);
    let relatedPeriod = [];
    let chosenTemplate: any[] = [];
    let defaultPeriod = false;
    let defaultScenario = false;
    let defaultTemplate = false;
    let existingScenario = false;
    if (!isNil(this.data.relatedRule) && this.data.forcedVisibility != true)
      this.data.relatedRule.map((choice) => {
        if (choice.scenario == null) defaultScenario = true;
        if (choice.scenario != null && choice.scenario.id == event.id) {
          existingScenario = true;
          if (choice.template != null) chosenTemplate.push(choice.template);
          else if (choice.template == null) defaultTemplate = true;
          if (choice.period != null) relatedPeriod.push(choice.period);
          else defaultPeriod = true;
        }
      });

    if (!defaultScenario || defaultPeriod) {
      if (chosenTemplate.length == 1 && !defaultTemplate) {
        this.metricTemplateInstance.templateDto = chosenTemplate[0];
        if (this.templates.length > 1) this.openFillTemplateInstanceWindow();
        this.templates = [...this.defaultAssociatedTemplate];
      }
      if (chosenTemplate.length > 1) {
        this.metricTemplateInstance.templateDto = null;
        this.templates = chosenTemplate.filter(
          (elem, index, self) =>
            self.findIndex((t) => {
              return t.id === elem.id;
            }) === index,
        );
        //this.templates = [...chosenTemplate]
      }
      if (defaultPeriod || !existingScenario) {
        console.log('in default period');
        this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
      } else if (relatedPeriod.length != 0) {
        this.associatedPeriod = relatedPeriod.filter((period, index) => relatedPeriod.indexOf(period) === index);
      }

      this.associatedPeriod = this.associatedPeriod;
      this.associatedScenario = this.associatedScenario;
    }
  }

  private isDisabledIdentifier() {
    if (
      !isNil(this.data) &&
      !isNil(this.data.metric) &&
      !isNil(this.data.metric.category) &&
      !isNil(this.data.metric.company) &&
      !isNil(this.data.metric.company.id) &&
      !isNil(this.data.metric.period.identifier) &&
      !isNil(this.data.metric.period)
    ) {
      this.metricInstanceService
        .isIdentifierDisabled(
          this.data.metric.company.id,
          this.data.metric.period.identifier,
          this.data.metric.category,
        )
        .subscribe((res) => {
          if (this.scenarioPeriodComponent && this.scenarioPeriodComponent.data == null) {
            this.scenarioPeriodComponent.data = { readOnly: res };
          }
          this.isFrozen = res;
        });
    }
  }
  uploadFinishedEvent($event) {
    this.metricTemplateInstance.document.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
