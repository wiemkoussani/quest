import { Component, OnInit } from '@angular/core';
import { TemplateInstanceMatching } from '../../../models/TemplateInstanceMatching';
import { Template } from '../../../models/template';
import { TemplateService } from '../../../services/template.service';
import { Window, Util } from 'window-lib';
import { MetricMatching } from '../../../models/MetricMatching';
import { isNil } from 'lodash';
import { noop, Observable, of } from 'rxjs';
import { TemplateMatchingService } from '../../../services/template-matching.service';
import { filter, switchMap, tap } from 'rxjs/operators';
import { TemplateInstance } from '../../../models/TemplateInstance';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-template-matcher',
  templateUrl: './template-matcher.component.html',
  styleUrls: ['./template-matcher.component.css'],
})
export class TemplateMatcherComponent extends Window implements OnInit {
  templateMatching = new TemplateInstanceMatching();
  templates: Template[];
  metricMatchingList: MetricMatching[] = [new MetricMatching()];
  draggedMetric: any;
  firstTemplate: Template;
  secondTemplate: Template;
  firstTemplateSchema: any;
  secondTemplateSchema: any;

  constructor(
    private globalMessageService: GlobalMessageService,
    private templateService: TemplateService,
    private templateMatchingService: TemplateMatchingService,
  ) {
    super();
  }

  ngOnInit() {
    this.templateService.getAllTemplates().subscribe((res) => (this.templates = res));
  }

  setTemplateInstance(id: number, templateOrder: string) {
    this.metricMatchingList = [new MetricMatching()];
    this.templateService
      .getLastTemplateInstance(id)
      .pipe(
        tap((templateInstance: TemplateInstance) => {
          if (templateOrder == 'first') {
            this.templateMatching.firstTemplate = templateInstance;
            this.firstTemplateSchema = JSON.parse(templateInstance.representation);
          } else {
            this.templateMatching.secondTemplate = templateInstance;
            this.secondTemplateSchema = JSON.parse(templateInstance.representation);
          }
        }),
        switchMap(() => this.conditionalSwitch()),
        filter((check) => check == true),
        switchMap(() =>
          this.templateMatchingService.checkMatchingExistence(
            this.templateMatching.firstTemplate.id,
            this.templateMatching.secondTemplate.id,
          ),
        ),
        filter((exist: boolean) => exist),
        tap(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Choose another Template',
            'Template Matching Already Exists',
          );
          if (templateOrder == 'first') {
            this.templateMatching.firstTemplate = null;
            this.firstTemplate = undefined;
            this.firstTemplateSchema = null;
          } else {
            this.templateMatching.secondTemplate = null;
            this.secondTemplate = undefined;
            this.secondTemplateSchema = null;
          }
          this.metricMatchingList = [new MetricMatching()];
        }),
      )
      .subscribe();
  }

  conditionalSwitch(): Observable<Boolean> {
    return of(
      !isNil(this.templateMatching.firstTemplate) &&
        !isNil(this.templateMatching.secondTemplate),
    );
  }

  dragStart($event: any, metric: any) {
    this.draggedMetric = metric;
  }

  public dropMetric(i: number, templateOrder: string) {
    if (templateOrder == 'first') {
      this.metricMatchingList[i].firstMetricKey = this.draggedMetric;
    } else {
      this.metricMatchingList[i].secondMetricKey = this.draggedMetric;
    }
    let length = this.metricMatchingList.length;
    !isNil(this.metricMatchingList[i].firstMetricKey) &&
    !isNil(this.metricMatchingList[i].secondMetricKey) &&
    !Util.equal(this.metricMatchingList[length - 1], new MetricMatching())
      ? this.metricMatchingList.push(new MetricMatching())
      : noop();
  }

  save() {
    this.templateMatching.metricMatchingList = [...this.metricMatchingList];
    this.templateMatching.metricMatchingList.splice(this.templateMatching.metricMatchingList.length - 1, 1);
    this.templateMatching.metricMatchingList.map((metricMatching: MetricMatching) => {
      metricMatching.firstMetricKey = metricMatching.firstMetricKey.key;
      metricMatching.secondMetricKey = metricMatching.secondMetricKey.key;
    });
    this.templateMatchingService.saveTemplateMatching(this.templateMatching).subscribe((v) => console.log(v));
  }

  cancel() {}

  dragEnd() {}
}
