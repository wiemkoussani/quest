import { Component, OnInit } from '@angular/core';
import { SelectItem, MessageService } from 'primeng/api';
import { IP_RESTRICTION_STRATEGY } from '../../parameter-config';
import { isNil } from 'lodash';
import { IPAddressRestrictionConfiguration } from '../../models/ip-address-restriction-configuration';
import { noop } from 'rxjs';
import { Window } from 'window-lib';
import { ParametersService } from '../../services/parameters.service';
import { TranslateService } from '@ngx-translate/core';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-ip-address-restrictions',
  templateUrl: './ip-address-restrictions.component.html',
  styleUrls: ['./ip-address-restrictions.component.css'],
})
export class IpAddressRestrictionsComponent extends Window implements OnInit {
  strategies: SelectItem[] = IP_RESTRICTION_STRATEGY;
  config: IPAddressRestrictionConfiguration = new IPAddressRestrictionConfiguration();
  ipv4Address: string;
  translateData: any;
  allowedAddress: string;
  deniedAddress: string;
  allowObject: any;
  allObject: any;
  denyObject: any;
  constructor(
    private parametersService: ParametersService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
  ) {
    super();
  }

  ngOnInit() {
    this.config.strategy = this.strategies[0];
    this.parametersService.getIpRestrictionConfiguration().subscribe((res) => {
      if (!isNil(res.id)) {
        this.config = Object.assign(new IPAddressRestrictionConfiguration(), res);
        this.config.strategy = this.strategies.filter((str) => str.value == this.config.strategy)[0];
      }
    });
  }

  isAllStrategy(): boolean {
    return !isNil(this.config.strategy) && this.config.strategy.value == 'ALL';
  }

  isAllowStrategy(): boolean {
    return !isNil(this.config.strategy) && this.config.strategy.value == 'ALLOW';
  }

  isAllowOrDenyStrategy(): boolean {
    return !isNil(this.config.strategy) && this.config.strategy.value != 'ALL';
  }

  isValidIPv4Address(): boolean {
    var re = /^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/;
    return re.test(String(this.ipv4Address).toLowerCase());
  }

  handleStrategyChange() {
    this.config.selectedAddress = [];
  }

  addAddress() {
    this.config.selectedAddress.includes(this.ipv4Address)
      ? noop()
      : this.config.selectedAddress.push(this.ipv4Address);
    this.ipv4Address = '';
  }

  invalidSave(): boolean {
    return (
      this.config.strategy == null || (this.config.strategy.value != 'ALL' && this.config.selectedAddress.length == 0)
    );
  }

  removeAddress(address: string) {
    this.config.selectedAddress.splice(this.config.selectedAddress.indexOf(address), 1);
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.config.strategy = this.config.strategy.value;
    this.parametersService.saveIpRestrictionConfiguration(this.config).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Delete configuration saved successfully',
      );
      this.closeEvent.emit();
    });
  }
}
