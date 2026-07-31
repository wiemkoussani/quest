import {
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnChanges,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Vehicle } from '../../../../models/Vehicle';
import { InvestorsService } from '../../../../services/investors.service';
import { isNil, isUndefined } from 'lodash';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { InvestorVehicle } from '../../../../models/investor-vehicle';
import { SearchService } from '../../../../../utils/services/search.service';
import { MultipleAddressComponent } from '../../../../../utils/components/multiple-address/multiple-address.component';
import { Address, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { UsersService } from '../../../../../user-management/services/users.services';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';

@Component({
  selector: 'add-vehicle',
  templateUrl: './add-vehicle.component.html',
  styleUrls: ['./add-vehicle.component.css'],
})
export class AddVehicleComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('MultipleAddress', { read: ViewContainerRef, static: true }) multipleAddressContainer: ViewContainerRef;
  multipleAddressComponent: MultipleAddressComponent;
  investorVehicle: InvestorVehicle = new InvestorVehicle();
  vehicleTypeList: any[] = [];
  investorsList: any[] = [];
  submitted = false;
  usersList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  isDuplicatedName: boolean = false;
  isOwner: boolean = false;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    public searchService: SearchService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private investorsService: InvestorsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    if (!isUndefined(this.data.id)) {
      this.data.readOnly
        ? this.investorVehicle.convertToInvestorVehicle(this.data.investorVehicle)
        : this.investorVehicle.convertToInvestorVehicle({ ...this.data.investorVehicle });
      this.insertMultipleAddressComponent(this.investorVehicle.addresses);
    } else {
      this.insertMultipleAddressComponent([]);
      this.investorVehicle.owners = this.data.owners;
    }
    if (this.data.fromInvestor) this.investorVehicle.parentInvestor = this.data.parentInvestor;

    this.getInvestorFundsVehiclesParameters();
  }

  getVehicleById(id: number) {
    this.investorsService.getVehicleById(id).subscribe((vehicle) => {
      this.investorVehicle = vehicle;
    });
  }

  selectDefaultValues() {
    if (isUndefined(this.data.id)) {
      this.vehicleTypeList.forEach((type: any) => {
        if (type.defaultValue) {
          this.investorVehicle.type = type;
        }
      });
    }
  }

  getInvestorFundsVehiclesParameters() {
    this.investorsService.getInvestorFundsVehiclesParameters().subscribe((res) => {
      this.vehicleTypeList = res['vehicleType'];
      this.investorsList = res['investors'];
      this.selectDefaultValues();
    });
  }

  validSave(): boolean {
    return (
      !this.isDuplicatedName &&
      !isNil(this.investorVehicle.name) &&
      this.investorVehicle.name !== '' &&
      !isNil(this.investorVehicle.type) &&
      !isNil(this.investorVehicle.owners) &&
      this.investorVehicle.owners.length > 0 &&
      !isNil(this.investorVehicle.parentInvestor)
    );
  }

  saveVehicle(invalidForm: boolean) {
    this.submitted = true;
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
    this.checkAndDeleteEmptyAddress();
    this.investorsService.updateInvestorFundVehicle(this.investorVehicle).subscribe(
      (vehicle) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.VEHICLE,
        );
        this.investorsService.sendUpdateNotification();
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.VEHICLE,
        );
      },
    );
  }

  resetFields() {
    this.investorsService.sendCloseWindowNotification('vehicle');
  }

  insertMultipleAddressComponent(currentUserAddress: any) {
    this.multipleAddressContainer.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(MultipleAddressComponent);
    const component = factory.create(this.multipleAddressContainer.injector);
    this.multipleAddressComponent = component.instance;
    this.multipleAddressComponent.data = { readOnly: false, currentUserAddress };
    this.multipleAddressContainer.insert(component.hostView);
  }
  checkAndDeleteEmptyAddress() {
    this.investorVehicle.addresses = [];
    if (this.multipleAddressComponent.addresses.length == 0) {
      this.investorVehicle.addresses.push(this.multipleAddressComponent.address);
    } else {
      this.multipleAddressComponent.addresses.map((address) => {
        if (!this.isEmptyAddress(address)) this.investorVehicle.addresses.push(address);
      });
    }
  }

  isEmptyValue(field) {
    return field === null || field === undefined || field === '';
  }

  isEmptyAddress(address: Address): boolean {
    return (
      this.isEmptyValue(address.address) &&
      this.isEmptyValue(address.type) &&
      this.isEmptyValue(address.city) &&
      this.isEmptyValue(address.country) &&
      this.isEmptyValue(address.state) &&
      this.isEmptyValue(address.zip)
    );
  }
  checkInvestorVehicleNameExistence(event) {
    console.log(event);
    if (!isNil(event.parentInvestor) && event.name != '') {
      this.investorsService.checkInvestorVehicleNameExistence(event.parentInvestor.id, event.name).subscribe((res) => {
        this.isDuplicatedName = res.result;
      });
    } else {
      this.isDuplicatedName = false;
    }
  }
}
