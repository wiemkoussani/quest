import {
  Component,
  OnInit,
  Output,
  EventEmitter,
  Input,
  AfterViewInit,
  OnDestroy,
  ElementRef,
  Renderer2,
} from '@angular/core';
import { InvestorsService } from '../../services/investors.service';
import { SearchService } from '../../../utils/services/search.service';
import { Relation } from '../../models/Relation';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Observable } from 'rxjs';
import { RelationState } from '../../models/relation-state';
import { RelationOptionsList } from '../../models/relation-options-list';
import { ContactService } from 'src/app/crm-contact/services/contact.service';

@Component({
  selector: 'relation-details',
  templateUrl: './add-relation.component.html',
  styleUrls: ['./add-relation.component.css'],
})
/**
 * @deprecated Old relation replaced by BidirectionalRelation and DynamicLinks
 */
export class AddRelationComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  relation: Relation = new Relation();
  relationState: RelationState = new RelationState();
  relationOptions: RelationOptionsList = new RelationOptionsList();
  constructor(
    private investorsService: InvestorsService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
    private contactService: ContactService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.relationOptions.nameOptionsService = this.searchService.getCompaniesOtherCompaniesContacts;
    this.relationState.disabledFundName = this.data.isContactRelation || this.data.entityName == 'ContactRelation';
    this.relationState.requiredDescription =
      !this.data.isContactRelation && !(this.data.entityName == 'ContactRelation');
    this.relationState.disabledType = this.data.isContactRelation || this.data.entityName == 'ContactRelation';
    if (!isNil(this.data.relation)) this.relation = this.data.relation;
    this.getRelationParameters();
  }

  getRelationParameters() {
    this.investorsService.getRelationParameters().subscribe((res) => {
      this.relationOptions.fundNamesList = res.funds;
      this.relationOptions.rolesList = res.relationRole;
      this.relationOptions.typesList = res.relationType;
    });
  }

  validSave(): boolean {
    return (
      !isNil(this.relation.name) &&
      !isNil(this.relation.role) &&
      ((!this.relationState.disabledType &&
        !(isNil(this.relation.type) || this.relationState.disabledType) &&
        (this.relationState.disabledFundName || (!isNil(this.relation.fund) && !this.relationState.disabledFundName)) &&
        this.relationState.requiredDescription &&
        this.relation.description.length != 0) ||
        !this.relationState.requiredDescription)
    );
  }

  onAddRelation(invalidForm: boolean) {
    this.relationState.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    console.log('valid Form relation');
    if (this.data.isContactRelation) {
      this.contactService.saveRelation(this.relation, this.data.contactId).subscribe((res) => {
        res['name'] = this.relation.name;
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.dataChangeEvent.emit(this.relation);
      this.closeEvent.emit();
    }
  }

  sendCloseWindowNotification() {
    console.log('send close window notif');
    this.investorsService.sendCloseWindowNotification('add investor');
  }
}
