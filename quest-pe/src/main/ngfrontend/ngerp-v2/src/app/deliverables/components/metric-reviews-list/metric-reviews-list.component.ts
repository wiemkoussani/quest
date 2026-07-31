import { Component, Input, OnInit } from '@angular/core';
import { Review } from '../../models/review';
import { PageQuery } from '../../models/PageQuery';
import { MetricReviewsService } from '../../services/metric-reviews.service';
import { WindowService, WindowConfigService } from 'window-lib';
import { LARGE } from 'utils-lib';

import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { SubmitTemplateDataComponent } from '../templates/submit-template-data/submit-template-data.component';

@Component({
  selector: 'app-metric-reviews-list',
  templateUrl: './metric-reviews-list.component.html',
  styleUrls: ['./metric-reviews-list.component.css'],
})
export class MetricReviewsListComponent implements OnInit {
  _metricTemplateInstanceId: number;
  @Input() set metricTemplateInstanceId(id: number) {
    console.log(id);
    this._metricTemplateInstanceId = id;
    this.metricReviewsService
      .getReviewPage(this.page, this._metricTemplateInstanceId)
      .subscribe((res: { results?: Review[] }) => {
        this.reviewsList = res.results;
      });
    console.log({ metricTemplateInstanceId: this._metricTemplateInstanceId });
  }
  reviewsList: Review[] = [];
  columns: any;
  totalRecords: any;
  page: PageQuery = new PageQuery(1, 20, 0);
  constructor(
    private metricReviewsService: MetricReviewsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {}

  edit(review: Review) {
    console.log({ review });
    const data = {
      templateSchema: JSON.parse(review.templateData.schema),
      submission: review.templateData.submission,
      displayMode: !isNil(review.metricTemplateInstance.templateInstance.displayMode)
        ? review.metricTemplateInstance.templateInstance.displayMode
        : 'FULLGROUP_HALFMETRIC',
      companyId: review.metricTemplateInstance.company.id,
      metricTemplateInstanceId: review.metricTemplateInstance.id,
      editReview: true,
      review,
    };
    console.log({ data });
    return this.windowService
      .openWindowDeprecated(
        SubmitTemplateDataComponent,
        data,
        this.windowConfigService.createConfig(
          LARGE,
          `EDIT REVIEW OF ${review.metricTemplateInstance.company.shortName}  ${review.metricTemplateInstance.period.identifier} - ${review.metricTemplateInstance.templateDto.name}`,
        ),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          console.log({ res });
          // metric.templateInstanceData = res;
          // metric.templateInstanceData.templateInstanceId = metric.templateInstanceId;
          const review: any = { templateData: res, date: res.review.date, description: res.review.description };
          review.templateData.templateInstanceId = review.templateData.review.templateData.templateInstanceId;
          review.templateData.id = review.templateData.review.templateData.id;
          this.metricReviewsService.updateReview(res.review.id, review).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Review updated successfully',
              'Success',
            );
            this.ngOnInit();
          });
        });
      });
  }

  delete(review: Review) {
    this.metricReviewsService.deleteReview(review.id).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Review deleted successfully',
        'Success',
      );
      this.metricReviewsService
        .getReviewPage(this.page, this._metricTemplateInstanceId)
        .subscribe((res: { results?: Review[] }) => {
          this.reviewsList = res.results;
        });
    });
  }

  onPageChange($event: any) {
    this.page.pageNumber = $event.first / 20 + 1;
    this.metricReviewsService.getReviewPage(this.page, this.metricTemplateInstanceId).subscribe((res: Review[]) => {
      this.reviewsList = res;
    });
  }
}
