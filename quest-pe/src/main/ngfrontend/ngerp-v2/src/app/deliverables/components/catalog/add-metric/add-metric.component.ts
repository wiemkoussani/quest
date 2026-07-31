import { Component, OnInit, EventEmitter, Output, Input, ElementRef, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Metric } from '../../../models/metric';
import { MetricParameters } from '../../../models/metric-parameters';
import { MetricService } from '../../../services/metric-service.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-add-metric',
  templateUrl: './add-metric.component.html',
  styleUrls: ['./add-metric.component.css'],
})
export class AddMetricComponent extends AuditComponent implements OnInit {
  @Input() data: any;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  languages: any[] = [
    { label: 'EN', value: 'EN' },
    { label: 'FR', value: 'FR' },
  ];
  metric: Metric;
  metricParameters: MetricParameters;
  submitted: boolean;
  reportingFormatMap: Map<string, string> = new Map();
  reportingFormat: any;
  language: string;

  constructor(
    private metricService: MetricService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.metric = new Metric();
    this.metricParameters = new MetricParameters();
  }

  async ngOnInit() {
    this.initializereportingFomatMap();
    await this.getParameters();
    if (this.data != null) {
      this.metric = this.data;
      this.reportingFormat = { value: this.reportingFormatMap.get(this.data.reportingFormat) };
      if (
        isNil(this.metric.definitions) ||
        (!isNil(this.metric.definitions) && this.metric.definitions.length == 0)
      ) {
        this.metric.definitions = [
          { language: 'EN', definition: '' },
          { language: 'FR', definition: '' },
        ];
        this.language = 'EN';
      } else if (this.metric.definitions.length == 1) {
        this.metric.definitions[0].language == 'EN'
          ? this.metric.definitions.push({ language: 'FR', definition: '' })
          : this.metric.definitions.push({ language: 'EN', definition: '' });
      }

      if (
        isNil(this.language) &&
        this.metric.definitions[0].definition == '' &&
        this.metric.definitions[1].definition != ''
      ) {
        this.language = 'FR';
      } else this.language = 'EN';
    } else this.language = 'EN';
  }
  setEntityRevision() {
    console.log(this.data);
    console.log(this.metric);
    if (
      isNil(this.metric.definitions) ||
      (!isNil(this.metric.definitions) && this.metric.definitions.length == 0)
    ) {
      this.metric.definitions = [
        { language: 'EN', definition: '' },
        { language: 'FR', definition: '' },
      ];
      this.language = 'EN';
    } else if (this.metric.definitions.length == 1) {
      this.metric.definitions[0].language == 'EN'
        ? this.metric.definitions.push({ language: 'FR', definition: '' })
        : this.metric.definitions.push({ language: 'EN', definition: '' });
    }

    if (
      isNil(this.language) &&
      this.metric.definitions[0].definition == '' &&
      this.metric.definitions[1].definition != ''
    ) {
      this.language = 'FR';
    } else this.language = 'EN';
    this.reportingFormat = { value: this.reportingFormatMap.get(this.metric.reportingFormat) };
  }
  initializereportingFomatMap() {
    this.reportingFormatMap.set('DATE', 'Date');
    this.reportingFormatMap.set('DECIMAL', 'Decimal');
    this.reportingFormatMap.set('AMOUT_WITH_CURRENCY', 'Amount with currency');
    this.reportingFormatMap.set('NUMBER_WITH_UNIT', 'Number with unit');
    this.reportingFormatMap.set('SELECTION', 'Selection');
    this.reportingFormatMap.set('TEXT', 'Text');
    this.reportingFormatMap.set('YES_NO', 'Yes/No');
    this.reportingFormatMap.set('Date', 'DATE');
    this.reportingFormatMap.set('Decimal', 'DECIMAL');
    this.reportingFormatMap.set('Amount with currency', 'AMOUT_WITH_CURRENCY');
    this.reportingFormatMap.set('Number with unit', 'NUMBER_WITH_UNIT');
    this.reportingFormatMap.set('Selection', 'SELECTION');
    this.reportingFormatMap.set('Text', 'TEXT');
    this.reportingFormatMap.set('Yes/No', 'YES_NO');
  }

  async getParameters() {
    await this.metricService
      .getMetricParameters()
      .toPromise()
      .then((res) => {
        this.metricParameters.levels = res.levels;
        this.metricParameters.quantityTypes = res.quantityTypes;
        this.metricParameters.reportingFormat = this.constructObj(res.reportingFormat);
      });
  }

  constructObj(formats: string[]) {
    var obj: { value: string }[] = [];
    formats.map((format) => {
      obj.push({ value: this.reportingFormatMap.get(format) });
    });
    return obj;
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    isValid =
      !isNil(this.metric.name) &&
      !isNil(this.metric.identifier) &&
      !isNil(this.metric.reportingFormat);

    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    this.metric.reportingFormat = this.reportingFormatMap.get(this.reportingFormat.value);
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.dataChangeEvent.emit(this.metric);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }

  setNameAndIdentifier($event: any) {
    this.metric.name = $event;
    this.metric.identifier = $event;
  }
}
