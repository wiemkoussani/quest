import {
  AfterContentInit,
  Component,
  ComponentFactoryResolver,
  Input,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { DynamicWindowComponent, WindowService, ConfirmationDialogService } from 'window-lib';
import { NotificationStatusEnum, Team, DealCheckDto, TeamGroup, User } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DealService } from '../../services/deal.service';
import { isArray, isNil, isUndefined } from 'lodash';
import { Company } from 'src/app/company/models/company';
import { TeamService } from '../../../team/services/team.service';
import { noop, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';

@Component({
  selector: 'add-deal',
  templateUrl: './add-deal.component.html',
  styleUrls: ['./add-deal.component.css'],
})
export class AddDealComponent implements OnInit, AfterContentInit {
  @Input() reference: DynamicWindowComponent;

  users: any[] = [];
  financialSectorTypes: any[] = [];
  offices: any[] = [];
  AISectors: any[] = [];
  investmentTypes: any[] = [
    { id: 58, value: 'Initial Investement', active: true },
    { id: 59, value: 'Co-Investment', active: true },
  ];
  investmentEntities: any[] = [];
  currencies: any[] = [];
  sourceTypes: any[] = [];
  countries: any[] = [];
  company: Company = new Company();
  deal: any = {
    investments: {
      firstInvestment: {},
      secondInvestment: {},
    },
    confidential: false,
  };
  isNewOperation: boolean = true;
  team: Team = new Team(); // any = {};
  identificationDate: Date = new Date();
  coInvestment: boolean = false;
  filteredParentGroups: any[] = [''];
  filteredFinancialSectorTypes: any[] = [];
  filteredOffices: any[] = [];
  filteredAISectors: any[] = [];
  filteredInvestmentTypes: any[] = [];
  filteredInvestmentEntities: any[] = [];
  filteredCurrencies: any[] = [];
  filteredSourceTypes: any[] = [];
  filteredUsers: any[] = [];
  selectedInvestmentType: any;
  selectedInvestmentEntity: any;
  selectedSecondInvestmentEntity: any;
  selectedDealOwners: any;

  investmentEntitiesEqual: boolean = false;
  confidentialValid: boolean = false;
  newDeal: NewDeal = new NewDeal();
  test: any;
  submitted: boolean = false;
  identificationYear: number = 0;
  oldName: string;
  countryHQ: any[];
  existDealTeam: boolean = false;
  dealCheckDto: DealCheckDto = new DealCheckDto();
  duplicateDeal: boolean = false;

  teamGroupList: TeamGroup[] = [];
  teamMemberToAiUser: Map<any, any> = new Map<any, any>();

  constructor(
    private dealService: DealService,
    public searchService: SearchService,
    private cfr: ComponentFactoryResolver,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private teamService: TeamService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    this.countryHQ = [];
  }

  ngOnInit(): void {
    this.getCompanyAndDealParameters();
    this.getDealTeamParameters();
  }

  ngAfterContentInit() {}

  nameChanged(event) {
    if (isNil(this.company.shortName) || this.company.shortName == this.oldName)
      this.company.shortName = event;
    if (isNil(this.company.alias) || this.company.alias == this.oldName) this.company.alias = event;
    this.oldName = this.company.name;
  }

  getDealTeamParameters() {
    this.dealService.getDealTeamParmaters().subscribe((res) => {
      for (let list of res.aiUsers) {
        let converted: User = new User();
        converted = converted.convertUserListDTO(list);
        this.users.push(converted);
      }
      this.teamGroupList = res.teamGroupList;
    });
  }

  getCompanyAndDealParameters() {
    this.dealService.getCompanyAndDealParameters().subscribe((res) => {
      this.financialSectorTypes = res.financialSectors;
      this.offices = res.offices;
      this.AISectors = res.africinvestSectors;
      // this.investmentTypes = res.investmentTypes;
      // console.log(this.investmentTypes)
      this.countryHQ = this.getCountryHQ(res['countries']);
      this.investmentEntities = res.funds;
      this.currencies = res.currencies;
      this.sourceTypes = res.sourceTypes;
    });
  }

  filter(event, operation: string) {
    switch (operation) {
      case 'Parent Group': {
        this.searchService.searchInvestorsCompaniesOtherCompanies(event.query).subscribe((res) => {
          this.filteredParentGroups = [];
          res.map((pg) => {
            let entry: any = {};
            entry.displayName = pg.name;
            entry.original = pg;
            this.filteredParentGroups.push(entry);
          });
        });
        break;
      }
      case 'Financial Sector': {
        this.filteredFinancialSectorTypes = [];
        this.financialSectorTypes
          .filter((fst) => fst.value.toLowerCase().includes(event.query.toLowerCase()))
          .map((fst) => {
            let entry: any = {};
            entry.displayName = fst.value;
            entry.original = fst;
            this.filteredFinancialSectorTypes.push(entry);
          });
        break;
      }
      case 'Office': {
        this.filteredOffices = [];
        this.offices
          .filter((o) => o.officeName.toLowerCase().includes(event.query.toLowerCase()))
          .map((o) => {
            let entry: any = {};
            entry.displayName = o.officeName;
            entry.original = o;
            this.filteredOffices.push(entry);
          });
        break;
      }
      case 'AI Sector': {
        this.filteredAISectors = [];
        this.AISectors.filter((ais) => ais.value.toLowerCase().includes(event.query.toLowerCase())).map((ais) => {
          let entry: any = {};
          entry.displayName = ais.value;
          entry.original = ais;
          this.filteredAISectors.push(entry);
        });
        break;
      }
      case 'Investment Type': {
        this.filteredInvestmentTypes = [];
        this.investmentTypes
          .filter((it) => it.value.toLowerCase().includes(event.query.toLowerCase()))
          .map((it) => {
            let entry: any = {};
            entry.displayName = it.value;
            entry.original = it;
            this.filteredInvestmentTypes.push(entry);
          });
        break;
      }
      case 'Investment Entity': {
        this.filteredInvestmentEntities = [];
        this.investmentEntities
          .filter((ie) => ie.name.toLowerCase().includes(event.query.toLowerCase()))
          .map((ie) => {
            let entry: any = {};
            entry.displayName = ie.name;
            entry.original = ie;
            this.filteredInvestmentEntities.push(entry);
          });
        break;
      }
      case 'Currency': {
        this.filteredCurrencies = [];
        this.currencies
          .filter((c) => c.name.toLowerCase().includes(event.query.toLowerCase()))
          .map((c) => {
            let entry: any = {};
            entry.displayName = c.name;
            entry.original = c;
            this.filteredCurrencies.push(entry);
          });
        break;
      }
      case 'Source Type': {
        this.filteredSourceTypes = [];
        this.sourceTypes
          .filter((st) => st.value.toLowerCase().includes(event.query.toLowerCase()))
          .map((st) => {
            let entry: any = {};
            entry.displayName = st.value;
            entry.original = st;
            this.filteredSourceTypes.push(entry);
          });
        break;
      }
      case 'User': {
        this.filteredUsers = [];
        this.users
          .filter(
            (u) =>
              u.firstName.toLowerCase().includes(event.query.toLowerCase()) ||
              u.lastName.toLowerCase().includes(event.query.toLowerCase()),
          )
          .map((u) => {
            let entry: any = {};
            entry.displayName = `${u.firstName} ${u.lastName}`;
            entry.original = u;
            this.filteredUsers.push(entry);
          });
        break;
      }
    }
  }

  createFullName = (o: any): any => {
    o.fullName = `${o.firstName} ${o.lastName}`;
    return o;
  };

  changeInvestmentType() {
    this.coInvestment = this.selectedInvestmentType.investmentType == 'COINV';
    this.changeInvestmentEntity();
  }

  changeInvestmentEntity() {
    if (
      this.selectedInvestmentEntity !== undefined &&
      this.selectedInvestmentEntity !== null &&
      this.selectedSecondInvestmentEntity !== undefined &&
      this.selectedSecondInvestmentEntity !== null
    ) {
      this.investmentEntitiesEqual =
        this.selectedInvestmentEntity.original.id == this.selectedSecondInvestmentEntity.original.id;
    }
  }

  validSave(): boolean {
    return (
      !(this.company.name == '') &&
      !isNil(this.company.name) &&
      /*  && !(this.company.shortName == '') && !(isNil(this.company.shortName)) */
      /*  && !(isNil(this.company.financialESGSector))
             && !(isNil(this.company.office))
             && !(isNil(this.company.africinvestSector)) */
      !isNil(this.selectedInvestmentType) &&
      !isNil(this.selectedInvestmentEntity) &&
      // && !(isNil(this.deal.currency))
      /*  && !(isNil(this.deal.investments.firstInvestment.initialTicket)) */
      !isNil(this.deal.investments.firstInvestment.investmentSize) &&
      !this.duplicateDeal
    );
  }
  // && (this.coInvestment && !this.investmentEntitiesEqual &&  || secondInitialTicket.invalid || secondDealSize.invalid  ))))

  OnSubmit(invalidForm: boolean) {
    console.log(this.teamMemberToAiUser);
    this.newDeal.teamMemberInstanceList = this.toTeamMemberInstanceList();
    this.submitted = true;
    this.isNewOperation = false;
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
    if (this.selectedInvestmentType.value == 'Co-Investment') {
      this.deal.investmentType.investmentType = 'COINV';
    } else {
      this.deal.investmentType.investmentType = 'INITIALINV';
    }
    if (!isNil(this.selectedInvestmentEntity)) {
      this.deal.investments.firstInvestment.investmentEntity = this.selectedInvestmentEntity.original;
    }

    if (this.coInvestment) {
      this.deal.investments.secondInvestment.investmentEntity = this.selectedSecondInvestmentEntity.original;
    } else {
      this.deal.investments.secondInvestment = {};
    }
    /* if(this.company.country.length >0){
            this.company.country = this.company.country[0];
        }else{
            this.company.country=null;
        } */
    this.newDeal.company = this.company;
    this.newDeal.deal = this.deal;
    if (this.deal.confidential || this.existDealTeam) {
      this.newDeal.team = this.team;
    } /* else {
            delete (this.newDeal.team);
        } */
    if (this.selectedDealOwners?.length > 0) {
      this.newDeal.deal.dealOwners = this.selectedDealOwners;
    }
    this.dealService.saveNewCompanyAndDeal(this.newDeal).subscribe(
      (res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Deal had been saved successfully',
          'Success',
        );
        this.reference.display = false;
        this.windowService.removeFromActiveWindow(this.reference);
      },
      (error2) => {
        if (error2.status == 400)
          this.confirmationDialogService.displayAlertModal('Last saved workflow version is not full configured');
      },
    );
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  getCountryHQ(countries: any): any[] {
    let cntryHq: any[] = [];
    countries.map((region) => {
      if (region.active) {
        if (region.subRegions.length != 0) {
          region.subRegions.map((subRegion) => {
            if (subRegion.active) {
              if (subRegion.countries.length != 0) {
                subRegion.countries.map((country) => {
                  if (country.active) {
                    cntryHq.push(country);
                  }
                });
              }
              let subCopy: any = { ...subRegion };
              delete subCopy.countries;
              cntryHq.push(subCopy);
            }
          });
        }
        let aux: any = { ...region };
        delete aux.subRegions;
        cntryHq.push(aux);
      }
    });
    return cntryHq;
  }

  getOfficeSelected(office: any) {
    this.team = new Team(); //{};
    this.teamService.getDealTeamParametersByOffice(office.id).subscribe((res) => {
      if (res != null) {
        // this.getFromResult(res);
        this.initTeamMemberToAiUser({ teamMemberInstanceList: res });
        this.existDealTeam = true;
      } else {
        this.existDealTeam = false;
      }
    });
  }
  initTeamMemberToAiUser(fetchResult: {
    teamMemberInstanceList: any[];
    id?: number;
    dealId?: number;
    teamDefinitionId?: number;
  }) {
    const loadedTeamMemberInstance = fetchResult.teamMemberInstanceList;
    this.teamGroupList.map((teamGroup) =>
      teamGroup.teamMemberList.map((teamMember) => {
        const matchedInstanceList = loadedTeamMemberInstance.filter(
          (instance) => instance.teamMember.id == teamMember.id,
        );
        if (matchedInstanceList.length > 0) {
          this.teamMemberToAiUser.set(
            teamMember,
            teamMember.type != 'Multiple'
              ? this.fetchFromSuggestions(matchedInstanceList[0].concreteUser)
              : this.fetchFromSuggestions(matchedInstanceList.map((instance) => instance.concreteUser)),
          );
        } else {
          this.teamMemberToAiUser.set(teamMember, []);
        }
      }),
    );
  }
  fetchFromSuggestions(aiUser: any) {
    if (isArray(aiUser)) {
      const users: any[] = [];
      aiUser.map((aiUser) => users.push(this.users.find((user) => user.id == aiUser.id)));
      return users;
    }
    return this.users.find((user) => user.id == aiUser.id);
  }
  validateDealExistence() {
    if (!isNil(this.selectedInvestmentType)) {
      this.selectedInvestmentType.value == 'Co-Investment'
        ? this.checkCoInvDealExistence()
        : this.checkInitInvDealExistence();
    } else {
      this.duplicateDeal = false;
    }
  }

  checkCoInvDealExistence() {
    if (
      !isNil(this.company.name) &&
      !isNil(this.selectedInvestmentEntity) &&
      !isNil(this.selectedSecondInvestmentEntity)
    ) {
      this.checkDuplicateDeal();
    } else {
      this.duplicateDeal = false;
    }
  }

  checkInitInvDealExistence() {
    if (!isNil(this.company.name) && !isNil(this.selectedInvestmentEntity)) {
      this.checkDuplicateDeal();
    } else {
      this.duplicateDeal = false;
    }
  }

  checkDuplicateDeal() {
    this.dealCheckDto.name = this.company.name;
    this.dealCheckDto.firstInvestmentId = !isNil(this.selectedInvestmentEntity)
      ? this.selectedInvestmentEntity.original.id
      : null;
    this.dealCheckDto.secondInvestmentId = !isNil(this.selectedSecondInvestmentEntity)
      ? this.selectedSecondInvestmentEntity.original.id
      : null;
    this.dealCheckDto.isCoInvestment = !isNil(this.selectedInvestmentType)
      ? this.selectedInvestmentType.value == 'Co-Investment'
      : false;
    this.dealService
      .checkDealNameExistence(this.dealCheckDto)
      .pipe(switchMap((res) => of(res['result'])))
      .subscribe((res) => {
        this.duplicateDeal = res;
      });
  }

  toTeamMemberInstanceList() {
    const teamMemberInstanceList = [];
    this.teamMemberToAiUser.forEach((AIUser, teamMember) => {
      if (isArray(AIUser)) {
        AIUser.map((user) => teamMemberInstanceList.push({ teamMember, concreteUser: user }));
      } else {
        teamMemberInstanceList.push({ teamMember, concreteUser: AIUser });
      }
    });
    return teamMemberInstanceList;
  }
}

export class NewDeal {
  company: any;
  companySummary: any;
  deal: any;
  team: any;
  teamMemberInstanceList: any[];
}
