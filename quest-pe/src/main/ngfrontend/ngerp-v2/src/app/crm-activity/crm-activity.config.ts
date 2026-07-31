import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { FundRaisingActivity } from './models/fund-raising-activity';
import { entityBuilderTypeEnum } from '../utils/services/entity-component-builder.service';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const ADD_ACTIVITY_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 500, 750),
  title: 'Add activity',
};

export class TableConfig {
  /**
   * for contacts activities table
   */
  public static date = 'CONTACTS.ACTIVITIES.TABLE.DATE';
  public static externalParticipants = 'FUNDRAISING.ACTIVITIES.TABLE.EXTERNAL_PARTICIPANTS';
  public static internalParticipants = 'CONTACTS.ACTIVITIES.TABLE.INTERNAL_PARTICIPANTS';
  public static relatedTo = 'CONTACTS.ACTIVITIES.TABLE.RELATED_TO';
  public static type = 'CONTACTS.ACTIVITIES.TABLE.TYPE';
  public static subject = 'CONTACTS.ACTIVITIES.TABLE.SUBJECT';
  public static notes = 'CONTACTS.ACTIVITIES.TABLE.NOTES';
  /**
   * for fundraising  activities table
   */
  public static fundName_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.FUND';
  public static investor_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.INVESTOR';
  public static date_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.DATE';
  public static type_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.TYPE';
  public static externalParticipants_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.EXTERNAL_PARTICIPANTS';
  public static internalParticipants_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.INTERNAL_PARTICIPANTS';
  public static subject_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.SUBJECT';
  public static createdBy_fundRaising = 'FUNDRAISING.ACTIVITIES.TABLE.CREATED_BY';

  public static getActivityTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.date,
        'introducedDate',
        'Date',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.date),
      ),
      new TableColumn(
        this.externalParticipants,
        'extParticipants.firstName',
        'ExternalParticipants',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.externalParticipants),
      ),
      new TableColumn(
        this.internalParticipants,
        'intParticipants.firstName',
        'InternalParticipant',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.internalParticipants),
      ),
      new TableColumn(
        this.relatedTo,
        'relatedTo.entitySubType',
        'RelatedTo',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.relatedTo),
      ),
      new TableColumn(
        this.type,
        'type.value',
        'Type',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.type),
      ),
      new TableColumn(
        this.subject,
        'subject',
        'Subject',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.subject),
      ),
      new TableColumn(
        this.notes,
        'notes',
        'Notes',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.notes),
      ),
    ];
  }

  public static getFundRaisingActivityTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.fundName_fundRaising,
        '',
        'fundName',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fundName_fundRaising),
      ),
      new TableColumn(
        this.investor_fundRaising,
        '',
        'investor',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.investor_fundRaising),
      ),
      new TableColumn(
        this.date_fundRaising,
        'introducedDate',
        'introducedDate',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.date_fundRaising),
      ),
      new TableColumn(
        this.type_fundRaising,
        'type.value',
        'type',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.type_fundRaising),
      ),
      new TableColumn(
        this.externalParticipants_fundRaising,
        'extParticipants.firstName',
        'externalParticipants',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.externalParticipants_fundRaising),
      ),
      new TableColumn(
        this.internalParticipants_fundRaising,
        'intParticipants.firstName',
        'internalParticipants',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.internalParticipants_fundRaising),
      ),
      new TableColumn(
        this.subject_fundRaising,
        'subject',
        'subject',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.subject_fundRaising),
      ),
      new TableColumn(
        this.createdBy_fundRaising,
        'introducer.name',
        'introducer',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.createdBy_fundRaising),
      ),
    ];
  }

  public static getfundRaisingFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('', 'funds');
    fieldMapping.set('', 'investors');
    fieldMapping.set('introducedDate', 'introducedDate');
    fieldMapping.set('type.value', 'type.value');
    fieldMapping.set('extParticipants.firstName', 'externalParticipantsNames');
    fieldMapping.set('intParticipants.firstName', 'internalParticipantsNames');
    fieldMapping.set('subject', 'subject');
    fieldMapping.set('introducer.name', 'introducer.name');
    fieldMapping.set('notes', 'notes');

    return fieldMapping;
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('introducedDate', 'introducedDate');
    fieldMapping.set('extParticipants.firstName', 'externalParticipants');
    fieldMapping.set('intParticipants.firstName', 'internalParticipants');
    fieldMapping.set('relatedTo.entitySubType', 'relatedTo');
    fieldMapping.set('type.value', 'type.value');
    fieldMapping.set('subject', 'subject');
    fieldMapping.set('notes', 'notes');

    return fieldMapping;
  }

  public static converter = (entry): FundRaisingActivity => {
    let fr: FundRaisingActivity = new FundRaisingActivity();
    fr.convertToFRActivity(entry);
    return fr;
  };
  public static contactActivityConverter = (entry) => {
    entry.relatedTo = entry.relatedTo.map((elem) => {
      return Object.keys(entityBuilderTypeEnum).some((key) => key === elem['type'])
        ? { id: elem.id, type: elem.type, name: elem.name, clickable: true }
        : { id: elem.id, type: elem.type, name: elem.name, clickable: false };
    });
    return entry;
  };
}
