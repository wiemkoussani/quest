import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { SearchService } from '../../../../../../utils/services/search.service';
import { WindowDisplayConfiguration, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { GovernanceView } from '../../../../../../shareholders-and-governance/models/governance-view';
import { GovernanceService } from '../../../../../../shareholders-and-governance/services/governance.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-deal-auditors',
  templateUrl: './deal-auditors.component.html',
  styleUrls: ['./deal-auditors.component.css'],
})
export class DealAuditorsComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  governanceView: GovernanceView;
  companyId: number;
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  companyContactSearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
  ];
  private dealId: number;

  constructor(
    sharedService: SharedAuditService,
    public searchService: SearchService,
    private governanceService: GovernanceService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.governanceView = this.data.governanceView;
    this.companyId = this.data.companyId;
    this.dealId = this.data.dealId;
  }

  save() {
    this.governanceService
      .saveCompanyGovernanceWithLink(this.companyId, this.dealId, this.governanceView)
      .subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.AUDITORS,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
