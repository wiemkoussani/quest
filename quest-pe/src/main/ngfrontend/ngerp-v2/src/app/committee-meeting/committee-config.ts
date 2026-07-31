import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { DatePipe } from '@angular/common';
import { InvestorDTO } from '../investors/models/InvestorDTO';
import { Committee } from './models/committee';

export class TableConfig {
  public static TYPE = 'COMMITTEE.TABLE.TYPE';
  public static FUND = 'COMMITTEE.TABLE.FUND';
  public static DEAL = 'COMMITTEE.TABLE.DEAL';
  public static DATE = 'COMMITTEE.TABLE.DATE';
  public static LOCATION = 'COMMITTEE.TABLE.LOCATION';
  public static getCommitteeTopicsTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Type', 'committeeType.value', 'type', null, null),
      new TableColumn('Date', 'date', 'date', null, null),
      new TableColumn('Agenda', 'topics.topic', 'Agenda', null, null),
    ];

    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('committeeType.value', 'committeeType.value');
    fieldMapping.set('date', 'date');
    fieldMapping.set('topics.topic', 'topics');

    return fieldMapping;
  }

  public static getCommitteeTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.TYPE,
        'committeeMemberType.value',
        'type',
        'committeeType.value',
        null,
        null,
        'center-align',
        true,
        true,
        false,
        false,
        null,
        toggle.isVisible(this.TYPE),
      ),
      new TableColumn(
        this.FUND,
        'fund.name',
        'fund',
        'fund.name',
        null,
        null,
        'center-align',
        true,
        true,
        false,
        false,
        null,
        toggle.isVisible(this.FUND),
      ),
      new TableColumn(
        this.DEAL,
        'deals',
        'deals',
        'deals',
        null,
        null,
        'center-align',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.DEAL),
      ),
      new TableColumn(
        this.DATE,
        'date',
        'date',
        'date',
        null,
        null,
        'center-align',
        null,
        null,
        null,
        null,
        null,
        toggle.isVisible(this.DATE),
      ),
      new TableColumn(
        this.LOCATION,
        'committeeLocation.value',
        'location',
        'committeeLocation.value',
        null,
        null,
        'center-align',
        null,
        null,
        false,
        false,
        null,
        toggle.isVisible(this.LOCATION),
      ),
    ];
  }

  public static getCommitteeFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('committeeMemberType.value', 'committeeType.value');
    fieldMapping.set('fund.name', 'fund.name');
    fieldMapping.set('date', 'date');
    fieldMapping.set('committeeLocation.value', 'location');

    return fieldMapping;
  }

  public static getFollowUpTableColumns = (
    translate: TranslateService,
    featureToggleService: FeatureToggleService,
    committeeMode: boolean,
  ): TableColumn[] => {
    var tableTranslateData: any;
    translate.get('TABLE').subscribe((data: any) => {
      tableTranslateData = data;
    });
    var committeeTranslateData: any;
    translate.get('COMMITTEE').subscribe((data: any) => {
      committeeTranslateData = data;
    });
    let tableColumns = [
      new TableColumn(
        committeeTranslateData.TOPIC,
        'committeeTopic.topic',
        'topic',
        null,
        null,
        null,
        null,
        !featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS'),
        null,
        null,
        null,
        null,
        featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS'),
      ),
      new TableColumn(
        committeeTranslateData.DEAL,
        'committeeTopic.deal.dealName',
        'deal',
        null,
        null,
        null,
        null,
        !featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS'),
        null,
        null,
        null,
        null,
        featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS'),
      ),
      new TableColumn(
        'Type',
        'committeeType.value',
        'type',
        null,
        null,
        null,
        null,
        true,
        null,
        committeeMode,
        null,
        null,
        true,
      ),
      new TableColumn(
        'Date',
        'date',
        'date',
        null,
        null,
        null,
        null,
        true,
        null,
        committeeMode,
        null,
        null,
        featureToggleService.isVisible('COMMITTEE.DATE'),
      ),
      new TableColumn(
        'Decision',
        'committeeDecision.icone',
        'decision',
        null,
        null,
        null,
        null,
        !featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS'),
        null,
        null,
        null,
        null,
        featureToggleService.isVisible('COMMITTEE.DECISION'),
      ),
      new TableColumn(
        committeeTranslateData.RELATED_TO,
        'committeeTopic.relatedTo.shortName',
        'relatedTo',
        null,
        null,
        null,
        null,
        !featureToggleService.isVisible('COMMITTEE.RELATED_TO'),
        null,
        committeeMode,
        null,
        null,
        featureToggleService.isVisible('COMMITTEE.RELATED_TO'),
      ),
      new TableColumn(
        committeeTranslateData.ATTACHEMENT,
        'attachement',
        'attachement',
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        featureToggleService.isVisible('COMMITTEE.ATTACHEMENT'),
      ),
      new TableColumn(
        committeeTranslateData.DISCUSSION,
        'discussion',
        'discussion',
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        featureToggleService.isVisible('COMMITTEE.DISCUSSION'),
      ),
    ];

    return [...tableColumns];
  };

  public static getFollowUpFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('committeeTopic.topic', 'topic');
    fieldMapping.set('committeeTopic.deal.dealName', 'deal');
    fieldMapping.set('committeeType.value', 'type');
    fieldMapping.set('date', 'date');
    fieldMapping.set('committeeDecision.icone', 'decision');
    fieldMapping.set('committeeTopic.relatedTo.shortName', 'relatedTo');
    fieldMapping.set('attachement', 'attachement');
    fieldMapping.set('discussion', 'discussion');

    return fieldMapping;
  }

  public static commiteeConverter = (entry): Committee => {
    return entry;
  };
}
