import {
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { isNil } from 'lodash';
import {
  CustomForm,
  CustomSectionDetails,
  KycContact,
  SubModuleScopeEnum,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { ContactService } from '../../services/contact.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { Observable } from 'rxjs';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-kyc-details',
  templateUrl: './kyc-details.component.html',
  styleUrls: ['./kyc-details.component.css'],
})
export class KycDetailsComponent extends AuditComponent implements OnInit {
  data: any;
  @Output() closeEvent = new EventEmitter();
  contactKyc: KycContact = new KycContact();
  @ViewChild('revisionModule', { read: ViewContainerRef, static: false }) revisionModuleContainerRef: ViewContainerRef;
  revisionsComponent: RevisionsListComponent;
  isVisible: boolean = true;
  submitted: boolean = false;
  validCustomFields: boolean = true;
  revisionId = 0;
  radioName = '';
  customForm: CustomForm;
  customSection: CustomSectionDetails;

  constructor(
    private globalMessageService: GlobalMessageService,
    private contactService: ContactService,
    private moduleLoadService: ModuleLoadService,
    sharedService: SharedAuditService,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    private formBuilderService: FormBuilderService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    let customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.tabViewName === 'Kyc' && tabView.isDynamicTabView == false,
    );
    this.formBuilderService.getFormByCustomTabViewId(customTabView.id, this.getContactId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );

    if (this.data.readOnly) {
      this.radioName = 'fatcaStatusType1audit';
    }
    await this.getContactById(this.data.id, this.data.revisionId)
      .toPromise()
      .then((res) => {
        if (res.kyc != null) {
          this.contactKyc = res.kyc;
        }
        this.contactKyc.contact = this.data.id;
      });
    if (this.contactKyc.id) {
      this.insertRevisionModule(this.contactKyc);
    }
    if (this.data.readOnly && this.data.entityName == 'KycContact') {
      this.isVisible = false;
    }
  }

  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactById(id);
    }
    return this.contactService.getContactByIdAtSpecificRevision(id, revisionId);
  }

  changeKYCDescriptions(field) {
    switch (field) {
      case 'ReputationIssue': {
        if (!this.contactKyc.haveReputationIssues) this.contactKyc.issuesDescription = '';
        break;
      }
      case 'PEP': {
        if (!this.contactKyc.pep) this.contactKyc.pepDescription = '';
        break;
      }
      default: {
        break;
      }
    }
  }
  validatePep() {
    let validPep: boolean;
    if (
      (this.contactKyc.pep && !isNil(this.contactKyc.pepDescription) && this.contactKyc.pepDescription.length > 0) ||
      !this.contactKyc.pep
    ) {
      validPep = true;
    } else {
      validPep = false;
    }
    return validPep;
  }
  validateReputation() {
    let validReputation: boolean;
    if (
      (this.contactKyc.haveReputationIssues &&
        !isNil(this.contactKyc.issuesDescription) &&
        this.contactKyc.issuesDescription.length > 0) ||
      !this.contactKyc.haveReputationIssues
    ) {
      validReputation = true;
    } else {
      validReputation = false;
    }
    return validReputation;
  }

  saveKyc() {
    this.submitted = true;
    if (!this.validCustomFields) {
      return;
    }
    this.contactService.saveContactKyc(this.contactKyc).subscribe((res) => {
      this.contactKyc = res;
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.KYC,
      );
      this.insertRevisionModule(this.contactKyc);
    });
  }

  getContactId(): number | null {
    return this.data != null ? this.data.id : null;
  }

  private insertRevisionModule(contactKyc) {
    this.revisionModuleContainerRef.detach();
    let data = { entity: contactKyc, entityName: EntityEnum.KYC_CONTACT };
    this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
      const component = factory.create(this.revisionModuleContainerRef.parentInjector);
      component.instance.data = data;
      this.revisionsComponent = component.instance;
      this.revisionModuleContainerRef.insert(component.hostView);
    });
  }
  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.contactKyc.documents.forEach((file) => {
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
