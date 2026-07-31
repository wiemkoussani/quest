import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver, Input } from '@angular/core';
import { DealComponent } from '../deal/deal.component';
import { CompanyComponent } from '../company/company.component';
import { EsgComponent } from '../esg/esg.component';

import { DealName } from '../../../shared/models/deal-name';
import { DealService } from '../../services/deal.service';
import { CompanyService } from '../../services/company.service';
import { EsgService } from '../../services/esg.service';
import { Deal } from '../../models/deal';
import { CoInvestor } from '../../models/co-investor';
import { PortfolioCompany } from '../../models/portfolio-company';
import { CompanyAffiliate } from '../../models/company-affiliate';
import { CompanyShareholder } from '../../models/company-shareholder';
import { CommitteeMember } from '../../models/committee-member';
import { ActionPlan } from '../../models/action-plan';
import { Enhancement } from '../../models/enhancement';
import { Certification } from '../../models/certification';
import { RiskRating } from '../../models/risk-rating';
import { VisitHistory } from '../../models/visit-history';
import { Incident } from '../../models/incident';
import { InvestmentCashflowsComponent } from '../investment-cashflows/investment-cashflows.component';
import { InvestmentCashflowsService } from '../../services/investment-cashflows.service';
import { FundCashflow } from '../../models/fund-cashflow';
import { OverviewComponent } from '../overview/overview.component';
import { OverviewService } from '../../services/overview.service';
import { PortfolioOverview } from '../../models/portfolio-overview';
import { Financial } from '../../models/financial';
import { Impact } from '../../models/esg-impact';
import { isNil } from 'lodash';
import { RiskLevels } from '../../models/riskLevels';
import { FeatureToggleService } from '../../../shared/services/feature-toggle.service';
import { MetricComponent } from '../metric/metric.component';

@Component({
  selector: 'app-portfolio-company-window',
  templateUrl: './portfolio-company-window.component.html',
  styleUrls: ['./portfolio-company-window.component.css'],
})
export class PortfolioCompanyWindowComponent implements OnInit {
  @ViewChild('dealComponent', { read: ViewContainerRef, static: true })
  dealContainerRef: ViewContainerRef;
  @ViewChild('companyComponent', { read: ViewContainerRef, static: true })
  companyContainerRef: ViewContainerRef;
  @ViewChild('esgComponent', { read: ViewContainerRef, static: true })
  esgContainerRef: ViewContainerRef;

  @ViewChild('invcasflowComponent', { read: ViewContainerRef, static: true })
  cashflowContainerRef: ViewContainerRef;
  @ViewChild('overviewComponent', { read: ViewContainerRef, static: true })
  overviewContainerRef: ViewContainerRef;
  @ViewChild('metricComponent', { read: ViewContainerRef, static: true })
  metricComponentRef: ViewContainerRef;

  @Input() data: any;
  lastValuation: Boolean = false;
  companyName: string;
  filteredDeals: string[] = [];
  deals: DealName[] = [];
  selectedCompanyId: number;
  selectedDeal: DealName = new DealName();
  selectedTabIndex: number = 0;
  rootViewContainer: any;
  dealComponent: DealComponent;
  companyComponent: CompanyComponent;
  esgComponent: EsgComponent;
  cashflowComponent: InvestmentCashflowsComponent;
  overviewComponent: OverviewComponent;
  metricComponent: MetricComponent;
  currency: string;
  dealQuality: string;
  investmentAmount: number;
  fund: string;
  overallCostMultiple: number;
  overallGrossIrr: number;
  nbOfActionPlans: number = 5;
  company: any;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private dealService: DealService,
    private companyService: CompanyService,
    private esgService: EsgService,
    private investmentCashflowsService: InvestmentCashflowsService,
    private overviewService: OverviewService,
    private featureToggleService: FeatureToggleService,
  ) {}

  ngOnInit() {
    this.selectedDeal = this.data;
    this.companyName = this.selectedDeal.companyName;
    this.dealService.getDealsByInvestor().subscribe((res) => {
      this.deals = res['results'];
    });
    this.setHeader();
    this.setRootViewContainerRef(this.overviewContainerRef);
    const overviewfactory = this.componentFactoryResolver.resolveComponentFactory(OverviewComponent);
    const overviewcomponent = overviewfactory.create(this.rootViewContainer.parentInjector);
    this.overviewComponent = overviewcomponent.instance;
    this.rootViewContainer.insert(overviewcomponent.hostView);

    this.setRootViewContainerRef(this.dealContainerRef);
    const dealfactory = this.componentFactoryResolver.resolveComponentFactory(DealComponent);
    const dealcomponent = dealfactory.create(this.rootViewContainer.parentInjector);
    this.dealComponent = dealcomponent.instance;
    this.rootViewContainer.insert(dealcomponent.hostView);
    /*
       - became under  setCompanyView method  -
    this.setRootViewContainerRef(this.companyContainerRef);
    const companyfactory = this.componentFactoryResolver
      .resolveComponentFactory(CompanyComponent);
    const companycomponent = companyfactory
      .create(this.rootViewContainer.parentInjector);
    this.companyComponent = companycomponent.instance;
    let data:any = {dealId:this.selectedDeal.id,companyId:this.selectedCompanyId};
    this.companyComponent.data = data;
    this.rootViewContainer.insert(companycomponent.hostView); */

    this.setRootViewContainerRef(this.esgContainerRef);
    const esgfactory = this.componentFactoryResolver.resolveComponentFactory(EsgComponent);
    const esgcomponent = esgfactory.create(this.rootViewContainer.parentInjector);
    this.rootViewContainer.insert(esgcomponent.hostView);
    esgcomponent.instance.paginationEvent.subscribe((page) => {
      this.esgService.getESGActionPlanList(this.selectedDeal.id, page, this.nbOfActionPlans).subscribe((res) => {
        this.setActionPlanPage(res['results'], page);
      });
    });

    this.esgComponent = esgcomponent.instance;
    this.rootViewContainer.insert(esgcomponent.hostView);

    this.setRootViewContainerRef(this.cashflowContainerRef);
    const cashflowfactory = this.componentFactoryResolver.resolveComponentFactory(InvestmentCashflowsComponent);
    const cashflowcomponent = cashflowfactory.create(this.rootViewContainer.parentInjector);
    this.cashflowComponent = cashflowcomponent.instance;
    this.rootViewContainer.insert(cashflowcomponent.hostView);

    this.getOverviewDetails();
  }

  setCompanyView() {
    this.companyContainerRef.clear();
    this.setRootViewContainerRef(this.companyContainerRef);
    const companyfactory = this.componentFactoryResolver.resolveComponentFactory(CompanyComponent);
    const companycomponent = companyfactory.create(this.rootViewContainer.parentInjector);
    this.companyComponent = companycomponent.instance;
    let data: any = {
      dealId: this.selectedDeal.id,
      companyId: this.selectedCompanyId,
    };
    this.companyComponent.data = data;
    this.rootViewContainer.insert(companycomponent.hostView);
  }

  setRootViewContainerRef(viewContainerRef) {
    this.rootViewContainer = viewContainerRef;
  }

  search(event) {
    this.filteredDeals = [];
    this.deals
      .filter((deal) => deal.companyName.toLowerCase().includes(event.query.toLowerCase()))
      .map((filtredDeal) => {
        this.filteredDeals.push(filtredDeal.companyName);
      });
  }

  setActionPlanPage(data, page) {
    let index: number = (page - 1) * this.nbOfActionPlans;
    if (this.esgComponent.esg.actionPlans[index] == undefined) {
      data.map((val) => {
        let actPlan: ActionPlan = new ActionPlan();
        actPlan.convertToActionPlan(val);
        this.esgComponent.esg.actionPlans[index] = actPlan;
        index++;
      });
    }
  }

  setHeader() {
    this.currency = '';
    this.dealQuality = '';
    this.fund = '';
    this.investmentAmount = null;
    this.dealService.getDealDetails(this.selectedDeal.id).subscribe((res) => {
      if (res.currency != null) {
        this.currency = res.currency.name;
      }
      if (res.quality != null) {
        this.dealQuality = res.quality.value;
      }
      if (res.firstInvestmentEntity.investmentEntity != null) {
        this.fund = res.firstInvestmentEntity.investmentEntity.name;
        this.investmentAmount = res.firstInvestmentEntity.investmentSize;
      }
    });
    this.dealService.getDealPerformance(this.selectedDeal.id).subscribe((res) => {
      this.overallCostMultiple = res.overallCostMultiple;
      this.overallGrossIrr = res.overallGrossIrr;
    });
  }

  getDealDetails(event) {
    this.lastValuation = false;
    this.deals
      .filter((deal) => deal.companyName == event)
      .map((filteredDeal) => {
        this.selectedDeal = filteredDeal;
      });
    this.overviewComponent.CoInvDialog = false;
    this.setHeader();
    switch (this.selectedTabIndex) {
      case 0: {
        this.getOverviewDetails();
        break;
      }
      case 1: {
        this.getCompanyDealDetails();
        break;
      }
      case 2: {
        this.getCompanyDetails();
        break;
      }
      case 3: {
        console.log(this.lastValuation);
        this.lastValuation
          ? this.getInvestmentCashflowsDetailswithLastValuation()
          : this.getInvestmentCashflowsDetails();
        break;
      }
      case 4: {
        this.getESGDetails();
        break;
      }
      default: {
        break;
      }
    }
  }

  getCompanyDealDetails() {
    this.dealComponent.moreShown = false;
    this.dealComponent.limit = 150;
    this.dealComponent.deal = new Deal();
    this.dealService.getDealDetails(this.selectedDeal.id).subscribe((res) => {
      this.dealComponent.deal.convertToDeal(res);
    });
    this.dealService.getCoInvestorsList(this.selectedDeal.id).subscribe((res) => {
      this.setDealCoInvestors(res);
    });
    this.dealService.getDealTeam(this.selectedDeal.id).subscribe((res) => {
      this.getDealMembers(res);
    });
    this.dealService.getInvestmentDealTeam(this.selectedDeal.id).subscribe((res: Map<string, any[]>) => {
      this.dealComponent.deal.investmentDealMemebers = res;
      Object.keys(res).forEach((role) => {
        this.dealComponent.deal.investmentDealTeamRoles.push(role);
        res[role].map((member) => {
          /*           let name = member.firstName+" "+member.lastName;
            this.dealComponent.deal.investmentDealTeamMembers.push(name);*/
          let name;
          if (res[role].length > 1 && res[role].indexOf(member) != res[role].length - 1) {
            name = `${member.firstName} ${member.lastName}, `;
            this.dealComponent.deal.investmentDealTeamMembers.push(name);
          } else {
            name = `${member.firstName} ${member.lastName}`;
            this.dealComponent.deal.investmentDealTeamMembers.push(name);
          }
        });
        this.dealComponent.deal.investmentDealMemebers[role] = [];
        this.dealComponent.deal.investmentDealTeamMembers.map((member) =>
          this.dealComponent.deal.investmentDealMemebers[role].push(member),
        );
        this.dealComponent.deal.investmentDealTeamMembers = [];
      });
      //  this.dealComponent.deal.investmentDealMemebers = res;
    });
    this.dealComponent.financial = new Financial();
    this.overviewService.getFinancialsOverview(this.selectedDeal.id).subscribe((res) => {
      this.dealComponent.financial.convert(res);
      this.dealComponent.updateFinancialChart();
    });
  }

  setDealCoInvestors(data: any) {
    this.dealComponent.deal.CoInvestors = [];
    data.map((coInvestor) => {
      let coInv: CoInvestor = new CoInvestor();
      coInv.convertToCoInvestor(coInvestor);
      this.dealComponent.deal.CoInvestors.push(coInv);
    });
  }

  getDealMembers(data) {
    if (data.boardRepresentatives != null && data.boardRepresentatives.length != 0) {
      this.dealComponent.deal.boardReps = '';
      data.boardRepresentatives.map((rep) => {
        if (data.boardRepresentatives.indexOf(rep) == 0) {
          this.dealComponent.deal.boardReps += `${rep.firstName} ${rep.lastName}`;
        } else {
          this.dealComponent.deal.boardReps += `, ${rep.firstName} ${rep.lastName}`;
        }
      });
    }
    if (data.sourcing != null && data.sourcing.length != 0) {
      this.dealComponent.deal.sourcing = '';
      data.sourcing.map((src) => {
        if (data.sourcing.indexOf(src) == 0) {
          this.dealComponent.deal.sourcing += `${src.firstName} ${src.lastName}`;
        } else {
          this.dealComponent.deal.sourcing += `, ${src.firstName} ${src.lastName}`;
        }
      });
    }
    if (data.monitoring != null && data.monitoring.length != 0) {
      this.dealComponent.deal.monitoring = '';
      data.monitoring.map((monitor) => {
        if (data.monitoring.indexOf(monitor) == 0) {
          this.dealComponent.deal.monitoring += `${monitor.firstName} ${monitor.lastName}`;
        } else {
          this.dealComponent.deal.monitoring += `, ${monitor.firstName} ${monitor.lastName}`;
        }
      });
    }
    if (data.dueDiligence != null && data.dueDiligence.length != 0) {
      this.dealComponent.deal.dueDiligence = '';
      data.dueDiligence.map((due) => {
        if (data.dueDiligence.indexOf(due) == 0) {
          this.dealComponent.deal.dueDiligence += `${due.firstName} ${due.lastName}`;
        } else {
          this.dealComponent.deal.dueDiligence += `, ${due.firstName} ${due.lastName}`;
        }
      });
    }
    if (data.execution != null && data.execution.length != 0) {
      this.dealComponent.deal.execution = '';
      data.execution.map((exec) => {
        if (data.execution.indexOf(exec) == 0) {
          this.dealComponent.deal.execution += `${exec.firstName} ${exec.lastName}`;
        } else {
          this.dealComponent.deal.execution += `, ${exec.firstName} ${exec.lastName}`;
        }
      });
    }
    if (data.exit != null && data.exit.length != 0) {
      this.dealComponent.deal.exit = '';
      data.exit.map((ex) => {
        if (data.exit.indexOf(ex) == 0) {
          this.dealComponent.deal.exit += `${ex.firstName} ${ex.lastName}`;
        } else {
          this.dealComponent.deal.exit += `, ${ex.firstName} ${ex.lastName}`;
        }
      });
    }
  }

  getCompanyDetails() {
    this.companyComponent.company = new PortfolioCompany();
    this.companyService.getDealCompanyPortal(this.selectedDeal.id).subscribe((res) => {
      this.companyComponent.company.convertToCompany(res);
      this.setCompanyDates();
    });
    this.companyService.getCompanyGovernanceCommittees(this.selectedDeal.id).subscribe((res) => {
      this.setCompanyGovernance(res);
    });
    this.companyService.getCompanyAffiliates(this.selectedDeal.id).subscribe((res) => {
      this.setCompanyAffiliates(res);
    });
  }

  setCompanyGovernance(data: any) {
    this.companyComponent.company.auditMembers = [];
    if (data.auditCommitteeMembers.length != 0) {
      data.auditCommitteeMembers.map((member) => {
        let commMember: CommitteeMember = new CommitteeMember();
        commMember.convertToMember(member);
        this.companyComponent.company.auditMembers.push(commMember);
      });
    }
    this.companyComponent.company.boardDirectors = [];
    if (data.boardOfDirectors.length != 0) {
      data.boardOfDirectors.map((member) => {
        let commMember: CommitteeMember = new CommitteeMember();
        commMember.convertToMember(member);
        this.companyComponent.company.boardDirectors.push(commMember);
      });
    }
    this.companyComponent.company.remunMembers = [];
    if (data.remunerationCommitteeMembers.length != 0) {
      data.remunerationCommitteeMembers.map((member) => {
        let commMember: CommitteeMember = new CommitteeMember();
        commMember.convertToMember(member);
        this.companyComponent.company.remunMembers.push(commMember);
      });
    }
    this.companyComponent.company.stratMembers = [];
    if (data.strategicCommitteeMembers.length != 0) {
      data.strategicCommitteeMembers.map((member) => {
        let commMember: CommitteeMember = new CommitteeMember();
        commMember.convertToMember(member);
        this.companyComponent.company.stratMembers.push(commMember);
      });
    }
  }

  setCompanyAffiliates(data: any) {
    this.companyComponent.company.affiliates = [];
    data.map((aff) => {
      let compAff: CompanyAffiliate = new CompanyAffiliate();
      compAff.convertToAffiliate(aff);
      this.companyComponent.company.affiliates.push(compAff);
    });
  }

  setCompanyDates() {
    this.companyComponent.items = [];
    this.companyComponent.items = [
      {
        label: 'Incorporation date',
        value: new Date(this.companyComponent.company.incorporationDate),
      },
      {
        label: 'Date of start activity',
        value: new Date(this.companyComponent.company.dateOfStartOfActivity),
      },
    ];
  }

  getESGDetails() {
    this.esgService.getParameters(this.selectedDeal.id).subscribe((res) => {
      this.esgComponent.esg.companyName = res.companyName;
      this.esgComponent.esg.country = res.country.name;
      this.esgComponent.esg.envCategory = res.environmentalCategory?.value;
    });
    this.esgComponent.esg.sector = '';
    this.overviewService.getDealOverview(this.selectedDeal.id).subscribe((res) => {
      if (res.company.sectors != null) {
        res.company.sectors.map((sector) => {
          if (res.company.sectors.indexOf(sector) == 0) {
            this.esgComponent.esg.sector += sector.name;
          } else {
            this.esgComponent.esg.sector += `, ${sector.name}`;
          }
        });
      }
    });
    this.esgService.getFicheESG(this.selectedCompanyId).subscribe((res) => {
      this.esgComponent.esg.town = res.towns;
      this.esgComponent.esg.kmFromCapital = res.kmFromCapital;
      this.esgComponent.esg.investmentDate = res.investmentDate;
      this.esgComponent.esg.posInFund = res.posInFund;
      this.esgComponent.esg.contacts = '';
      this.esgComponent.esg.sitesLocation = [...res.sitesLocation];
      this.esgComponent.esg.otherPrimaryMarket = res.otherPrimaryMarket;
      res.contacts.map((cont) => {
        if (res.contacts.indexOf(cont) == 0) {
          this.esgComponent.esg.contacts += `${cont.firstName} ${cont.lastName}`;
        } else {
          this.esgComponent.esg.contacts += `, ${cont.firstName} ${cont.lastName}`;
        }
      });
      this.esgComponent.esg.actionDate = res.actionPlanDate;
      this.setEsgEnhancements(res.enhancements);
      this.setEsgCertifications(res.certifications);
      this.setEsgriskRatings(res.riskRatings);
      this.setEsgVisitHistory(res.visitHistory);
      this.setEsgIncidents(res.incidents);
      this.setESGAps(res.aps);
      this.setESGAsdg(res.asdg);
    });
    this.esgComponent.esg.actionPlans = [];
    this.esgService.getESGActionPlanList(this.selectedDeal.id, 1, this.nbOfActionPlans).subscribe((res) => {
      this.esgComponent.totalRecords = null;
      res['results'].map((action) => {
        let actPlan: ActionPlan = new ActionPlan();
        actPlan.convertToActionPlan(action);
        this.esgComponent.esg.actionPlans.push(actPlan);
      });
      this.esgComponent.totalRecords = res['count'];
      this.esgComponent.table.totalRecords = res['count'];
    });
    this.esgService.getESGImpacts(this.selectedDeal.id).subscribe((res) => {
      this.setESGImpacts(res);
    });
  }

  setESGImpacts(data) {
    this.esgComponent.impacts = [];
    if (data != null) {
      data.map((impact) => {
        let esgImpact: Impact = new Impact();
        esgImpact.convert(impact);
        this.esgComponent.impacts.push(esgImpact);
      });
    }
  }

  setESGAsdg(data) {
    this.esgComponent.esg.affordableAndCleanEnergy = false;
    this.esgComponent.esg.cleanWaterandSanitation = false;
    this.esgComponent.esg.climateAction = false;
    this.esgComponent.esg.decentWorkandEconomicGrowth = false;
    this.esgComponent.esg.genderEquality = false;
    this.esgComponent.esg.goodHealthandWellBeingforPeople = false;
    this.esgComponent.esg.industryInnovationandInfrastructure = false;
    this.esgComponent.esg.lifeBelowWater = false;
    this.esgComponent.esg.lifeOnLand = false;
    this.esgComponent.esg.noPoverty = false;
    this.esgComponent.esg.partnershipsfortheGoals = false;
    this.esgComponent.esg.peaceJusticeandStrongInstitutions = false;
    this.esgComponent.esg.qualityEducation = false;
    this.esgComponent.esg.reducedInequalities = false;
    this.esgComponent.esg.responsibleConsumptionandProduction = false;
    this.esgComponent.esg.sustainableCitiesandCommunities = false;
    this.esgComponent.esg.zeroHunger = false;
    if (data != null) {
      if (data.affordableAndCleanEnergy) {
        this.esgComponent.esg.affordableAndCleanEnergy = true;
      }
      if (data.cleanWaterandSanitation) {
        this.esgComponent.esg.cleanWaterandSanitation = true;
      }
      if (data.climateAction) {
        this.esgComponent.esg.climateAction = true;
      }
      if (data.decentWorkandEconomicGrowth) {
        this.esgComponent.esg.decentWorkandEconomicGrowth = true;
      }
      if (data.genderEquality) {
        this.esgComponent.esg.genderEquality = true;
      }
      if (data.goodHealthandWellBeingforPeople) {
        this.esgComponent.esg.goodHealthandWellBeingforPeople = true;
      }
      if (data.industryInnovationandInfrastructure) {
        this.esgComponent.esg.industryInnovationandInfrastructure = true;
      }
      if (data.lifeBelowWater) {
        this.esgComponent.esg.lifeBelowWater = true;
      }
      if (data.lifeOnLand) {
        this.esgComponent.esg.lifeOnLand = true;
      }
      if (data.noPoverty) {
        this.esgComponent.esg.noPoverty = true;
      }
      if (data.partnershipsfortheGoals) {
        this.esgComponent.esg.partnershipsfortheGoals = true;
      }
      if (data.peaceJusticeandStrongInstitutions) {
        this.esgComponent.esg.peaceJusticeandStrongInstitutions = true;
      }
      if (data.qualityEducation) {
        this.esgComponent.esg.qualityEducation = true;
      }
      if (data.reducedInequalities) {
        this.esgComponent.esg.reducedInequalities = true;
      }
      if (data.responsibleConsumptionandProduction) {
        this.esgComponent.esg.responsibleConsumptionandProduction = true;
      }
      if (data.sustainableCitiesandCommunities) {
        this.esgComponent.esg.sustainableCitiesandCommunities = true;
      }
      if (data.zeroHunger) {
        this.esgComponent.esg.zeroHunger = true;
      }
    }
  }

  setESGAps(data) {
    this.esgComponent.esg.bioConvAndSustNatResMan = false;
    this.esgComponent.esg.commHealthSafeSec = false;
    this.esgComponent.esg.culturalHeritage = false;
    this.esgComponent.esg.indigenousPeoples = false;
    this.esgComponent.esg.labAndworkCond = false;
    this.esgComponent.esg.landAquiAndInvolReset = false;
    this.esgComponent.esg.pollPrevent = false;
    this.esgComponent.esg.socialAndEnvirAssess = false;
    if (data != null) {
      if (data.bioConvAndSustNatResMan) {
        this.esgComponent.esg.bioConvAndSustNatResMan = true;
      }
      if (data.commHealthSafeSec) {
        this.esgComponent.esg.commHealthSafeSec = true;
      }
      if (data.culturalHeritage) {
        this.esgComponent.esg.culturalHeritage = true;
      }
      if (data.indigenousPeoples) {
        this.esgComponent.esg.indigenousPeoples = true;
      }
      if (data.labAndworkCond) {
        this.esgComponent.esg.labAndworkCond = true;
      }
      if (data.landAquiAndInvolReset) {
        this.esgComponent.esg.landAquiAndInvolReset = true;
      }
      if (data.pollPrevent) {
        this.esgComponent.esg.pollPrevent = true;
      }
      if (data.socialAndEnvirAssess) {
        this.esgComponent.esg.socialAndEnvirAssess = true;
      }
    }
  }

  setEsgIncidents(incidents: any) {
    this.esgComponent.esg.incidents = [];
    incidents.map((incid) => {
      let incident: Incident = new Incident();
      incident.convert(incid);
      this.esgComponent.esg.incidents.push(incident);
    });
  }

  setEsgVisitHistory(visits: any) {
    this.esgComponent.esg.visitHistory = [];
    visits.map((vis) => {
      let visit: VisitHistory = new VisitHistory();
      visit.convert(vis);
      this.esgComponent.esg.visitHistory.push(visit);
    });
  }

  setEsgriskRatings(risks: any) {
    this.esgComponent.esg.risks = [];
    risks.map((risk) => {
      let rsk: RiskRating = new RiskRating();
      rsk.convert(risk);
      this.esgComponent.esg.risks.push(rsk);
    });
  }

  setEsgCertifications(certifs: any) {
    this.esgComponent.esg.certifications = [];
    certifs.map((certif) => {
      let certific: Certification = new Certification();
      certific.convert(certif);
      this.esgComponent.esg.certifications.push(certific);
    });
  }

  setEsgEnhancements(enhancements: any) {
    this.esgComponent.esg.enhancements = [];
    enhancements.map((enh) => {
      let enhanc: Enhancement = new Enhancement();
      enhanc.convert(enh);
      this.esgComponent.esg.enhancements.push(enhanc);
    });
  }

  getInvestmentCashflowsDetails() {
    this.investmentCashflowsService.getDealDetails(this.selectedDeal.id).subscribe((res) => {
      this.company = res.company;
      if (!isNil(this.metricComponentRef)) {
        this.setRootViewContainerRef(this.metricComponentRef);
        this.rootViewContainer.clear();
        const metricfactory = this.componentFactoryResolver.resolveComponentFactory(MetricComponent);
        const metricComponent = metricfactory.create(this.rootViewContainer.parentInjector);
        this.metricComponent = metricComponent.instance;
        this.metricComponent.company = this.company;
        this.rootViewContainer.insert(metricComponent.hostView);
      }

      this.investmentCashflowsService
        .getFundCashflowByFundIdAndCompanyId(res.fund.id, res.company.id)
        .subscribe((res) => {
          if (this.selectedTabIndex == 3) {
            this.cashflowComponent.fundCashflows = [];
            res.map((entry) => {
              let fundCash: FundCashflow = new FundCashflow();
              fundCash.convert(entry);
              this.cashflowComponent.fundCashflows.push(fundCash);
            });
            this.cashflowComponent.totalRecords = this.cashflowComponent.fundCashflows.length;
            this.calculateCashflowGraphData(res);
          } else {
            if (this.selectedTabIndex == 0) {
              this.overviewComponent.fundCashflows = [];
              res.map((entry) => {
                let fundCash: FundCashflow = new FundCashflow();
                fundCash.convert(entry);
                this.overviewComponent.fundCashflows.push(fundCash);
              });
              res.sort((cshflw, cashflow) => {
                return <any>new Date(cshflw.date) - <any>new Date(cashflow.date);
              });
              this.overviewComponent.overview.investmentDate = res[0].date;
              this.calculateOverviewInvestGraphData(res);
            }
          }
        });
    });
  }

  getInvestmentCashflowsDetailswithLastValuation() {
    this.investmentCashflowsService.getDealDetails(this.selectedDeal.id).subscribe((res) => {
      this.investmentCashflowsService.getLastValuation(res.fund.id, res.company.id).subscribe((res) => {
        if (this.selectedTabIndex == 3) {
          this.cashflowComponent.fundCashflows = [];
          res.results.map((entry) => {
            let fundCash: FundCashflow = new FundCashflow();
            fundCash.convert(entry);
            this.cashflowComponent.fundCashflows.push(fundCash);
          });
          this.calculateCashflowGraphData(res.results);
        } else {
          if (this.selectedTabIndex == 0) {
            this.overviewComponent.fundCashflows = [];
            res.results.map((entry) => {
              let fundCash: FundCashflow = new FundCashflow();
              fundCash.convert(entry);
              this.overviewComponent.fundCashflows.push(fundCash);
            });
            res.results.sort((cshflw, cashflow) => {
              return <any>new Date(cshflw.date) - <any>new Date(cashflow.date);
            });
            this.overviewComponent.overview.investmentDate = res.results[0].date;
            this.calculateOverviewInvestGraphData(res.results);
          }
        }
      });
    });
  }

  getInvestmentCashflowsDetailsChoice() {
    console.log('getInvestmentCashflowsDetailsChoise');
    this.lastValuation ? this.getInvestmentCashflowsDetailswithLastValuation() : this.getInvestmentCashflowsDetails();
  }

  /*   public getFundCashflowByFundIdAndCompanyId(fundId: number,companyId: number): Observable<any> {
    let uri = this.baseResourceURI + '/fund-cashflows/last-valution/fund'
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + fundId+'/company/'+companyId , options);
  }

  public getLastValuation():Observable<any>{
    let uri = this.baseResourceURI + '/deals/inv-portal/lastValuation';
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri,options);
  } */

  calculateCashflowGraphData(data: any) {
    this.cashflowComponent.investmentVal = 0;
    this.cashflowComponent.divestmentVal = 0;
    this.cashflowComponent.currentProcVal = 0;
    this.cashflowComponent.valuationVal = 0;
    data
      .filter((cash) => cash.transactionNature.type == 'INVESTMENT')
      .map((cashflow) => {
        this.cashflowComponent.investmentVal += cashflow.amountInFcy;
      });
    data
      .filter((cash) => cash.transactionNature.type == 'CURRENT_PROCEEDS')
      .map((cashflow) => {
        this.cashflowComponent.currentProcVal += cashflow.amountInFcy;
      });
    this.cashflowComponent.valuationVal = this.getLastValuationValue(data);
    data
      .filter((cash) => cash.transactionNature.type == 'DIVESTMENT')
      .map((cashflow) => {
        this.cashflowComponent.divestmentVal += cashflow.amountInFcy;
      });
    this.cashflowComponent.updateChartSeries();
  }

  getLastValuationValue(data: any[]) {
    let equityValuationValue: number = null;
    let debtValuationValue: number = null;
    let minDebtDate: Date = null;
    let minEquityDate: Date = null;
    data.map((cashflow) => {
      if (
        cashflow.transactionNature.type == 'VALUATION' &&
        cashflow.transactionNature.instrument == 'EQUITY' &&
        new Date(cashflow.date) > minEquityDate
      ) {
        equityValuationValue = cashflow.amountInFcy;
        minEquityDate = new Date(cashflow.date);
      } else if (
        cashflow.transactionNature.type == 'VALUATION' &&
        cashflow.transactionNature.instrument == 'DEBT' &&
        new Date(cashflow.date) > minDebtDate
      ) {
        debtValuationValue = cashflow.amountInFcy;
        minDebtDate = new Date(cashflow.date);
      }
    });
    return (
      (equityValuationValue != null ? equityValuationValue : 0) + (debtValuationValue != null ? debtValuationValue : 0)
    );
  }

  calculateOverviewInvestGraphData(data: any) {
    this.overviewComponent.investmentVal = 0;
    this.overviewComponent.divestmentVal = 0;
    this.overviewComponent.currentProcVal = 0;
    this.overviewComponent.valuationVal = 0;
    data
      .filter((cash) => cash.transactionNature.type == 'INVESTMENT')
      .map((cashflow) => {
        this.overviewComponent.investmentVal += cashflow.amountInFcy;
      });
    data
      .filter((cash) => cash.transactionNature.type == 'CURRENT_PROCEEDS')
      .map((cashflow) => {
        this.overviewComponent.currentProcVal += cashflow.amountInFcy;
      });
    this.overviewComponent.valuationVal = this.getLastValuationValue(data);
    data
      .filter((cash) => cash.transactionNature.type == 'DIVESTMENT')
      .map((cashflow) => {
        this.overviewComponent.divestmentVal += cashflow.amountInFcy;
      });
    this.overviewComponent.updateChartSeries();
  }

  async getOverviewDetails() {
    await this.overviewService
      .getDealOverview(this.selectedDeal.id)
      .toPromise()
      .then((res) => {
        this.selectedCompanyId = res.company.id;
        const portfolioOverview: PortfolioOverview = new PortfolioOverview();
        portfolioOverview.convert(res);
        this.overviewComponent.overview = portfolioOverview;
        this.overviewComponent.insertFinancialAtEntryComponent(portfolioOverview.id);
        this.dealComponent.insertFinancialAtEntryComponent(portfolioOverview.id);
        this.getInvestmentCashflowsDetails();
      });
    this.setCompanyView();
    this.dealService.getCoInvestorsList(this.selectedDeal.id).subscribe((res) => {
      this.setOverviewCoInvestors(res);
    });
    this.esgService.getFicheESG(this.selectedCompanyId).subscribe((res) => {
      this.setOverviewRiskRatings(res.riskRatings);
      this.setOverviewRiskLevels(res.riskLevels);
      this.setOverviewAps(res.aps);
    });
    this.overviewComponent.es = '';
    this.companyService.getDealCompanyPortal(this.selectedDeal.id).subscribe((res) => {
      if (res.eAndgCategory != null) {
        this.overviewComponent.es = res.eAndgCategory.value;
        this.overviewComponent.businessDescription = res.businessDescription;
      }
    });
    this.overviewService.getBoardsOverview(this.selectedDeal.id).subscribe((res) => {
      console.log(res);

      this.overviewComponent.representatives.convert(res);
      console.log(this.overviewComponent.representatives);
    });
    /* todo: */
    this.companyService.getCompanyShareholders(this.selectedCompanyId).subscribe((res) => {
      if (this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.LIMITED_DATA')) {
        this.setOverviewShareholdersSecondVersion(res);
      } else {
        this.setOverviewShareholders(res);
      }
    });
    this.overviewComponent.financial = new Financial();
    this.overviewService.getFinancialsOverview(this.selectedDeal.id).subscribe((res) => {
      this.overviewComponent.financial.convert(res);
      this.overviewComponent.updateFinancialChart();
    });
    this.dealService.getDealPerformance(this.selectedDeal.id).subscribe((res) => {
      this.overviewComponent.overview.equity = res.investedInEquity;
      this.overviewComponent.overview.debt = res.investedInDebt;
      this.overviewComponent.overview.totalInvested = res.totalInvested;
    });
  }

  setOverviewAps(data) {
    this.overviewComponent.bioConvAndSustNatResMan = false;
    this.overviewComponent.commHealthSafeSec = false;
    this.overviewComponent.culturalHeritage = false;
    this.overviewComponent.indigenousPeoples = false;
    this.overviewComponent.labAndworkCond = false;
    this.overviewComponent.landAquiAndInvolReset = false;
    this.overviewComponent.pollPrevent = false;
    this.overviewComponent.socialAndEnvirAssess = false;
    if (data != null) {
      if (data.bioConvAndSustNatResMan) {
        this.overviewComponent.bioConvAndSustNatResMan = true;
      }
      if (data.commHealthSafeSec) {
        this.overviewComponent.commHealthSafeSec = true;
      }
      if (data.culturalHeritage) {
        this.overviewComponent.culturalHeritage = true;
      }
      if (data.indigenousPeoples) {
        this.overviewComponent.indigenousPeoples = true;
      }
      if (data.labAndworkCond) {
        this.overviewComponent.labAndworkCond = true;
      }
      if (data.landAquiAndInvolReset) {
        this.overviewComponent.landAquiAndInvolReset = true;
      }
      if (data.pollPrevent) {
        this.overviewComponent.pollPrevent = true;
      }
      if (data.socialAndEnvirAssess) {
        this.overviewComponent.socialAndEnvirAssess = true;
      }
    }
  }
  setOverviewShareholdersSecondVersion(res) {
    this.overviewComponent.updateShareholderPie(res, true);
    this.companyComponent.updateShareholderPie(res, true);
  }
  setOverviewShareholders(res) {
    let shareholdersData: CompanyShareholder[] = [];
    res.map((shr) => {
      let compshr: CompanyShareholder = new CompanyShareholder();
      compshr.convertToShareholder(shr);
      shareholdersData.push(compshr);
    });

    let shares: any[] = [];
    let shareholders: string[] = [];
    shareholdersData.map((shr) => {
      let entry: any = { name: '', date: null, share: null };
      if (shareholders.indexOf(shr.name) == -1) {
        shareholdersData.map((share) => {
          if (share.name == shr.name) {
            if (entry.date == null) {
              entry.name = share.name;
              entry.date = share.date;
              entry.share = share.nbShares;
            } else {
              let d: Date = new Date(share.date);
              let diff = Math.abs(new Date().getTime() - d.getTime());
              let diffDays = Math.ceil(diff / (1000 * 3600 * 24));
              let de: Date = new Date(entry.date);
              let diffe = Math.abs(new Date().getTime() - de.getTime());
              let diffDayse = Math.ceil(diffe / (1000 * 3600 * 24));
              if (diffDays < diffDayse) {
                entry.date = share.date;
                entry.share = share.nbShares;
              }
            }
          }
        });
        shares.push(entry);
      }
      shareholders.push(shr.name);
    });
    this.overviewComponent.updateShareholderPie(shares);
  }

  setOverviewRiskRatings(data: any) {
    this.overviewComponent.risks = [];
    data.map((risk) => {
      let rsk: RiskRating = new RiskRating();
      rsk.convert(risk);
      this.overviewComponent.risks.push(rsk);
    });
  }

  setOverviewRiskLevels(data: any) {
    this.overviewComponent.riskLevels = new RiskLevels();
    let riskLevels: RiskLevels = new RiskLevels();
    if (!isNil(data)) {
      if (!isNil(data.environmentalRisk)) riskLevels.environmentalRisk = data.environmentalRisk.value;
      if (!isNil(data.governanceRisk)) riskLevels.governanceRisk = data.governanceRisk.value;
      if (!isNil(data.socialRisk)) riskLevels.socialRisk = data.socialRisk.value;
    }

    this.overviewComponent.riskLevels = riskLevels;
  }

  setOverviewCoInvestors(data: any) {
    this.overviewComponent.coInvestors = [];
    data.map((coInvestor) => {
      let coInv: CoInvestor = new CoInvestor();
      coInv.convertToCoInvestor(coInvestor);
      this.overviewComponent.coInvestors.push(coInv);
    });
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        console.log('Overview');
        this.getOverviewDetails();
        this.selectedTabIndex = 0;
        break;
      }
      case 1: {
        console.log('Deal');
        this.getCompanyDealDetails();
        this.selectedTabIndex = 1;
        break;
      }
      case 2: {
        console.log('Company');
        this.getCompanyDetails();
        this.selectedTabIndex = 2;
        break;
      }
      case 3: {
        this.lastValuation
          ? this.getInvestmentCashflowsDetailswithLastValuation()
          : this.getInvestmentCashflowsDetails();
        this.selectedTabIndex = 3;
        break;
      }
      case 4: {
        console.log('ESG');
        if (!isNil(this.esgComponent.table)) {
          this.esgComponent.table.first = 0;
        }
        this.getESGDetails();
        this.selectedTabIndex = 4;
        break;
      }
      default: {
        break;
      }
    }
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1000;
    options.height = 700;
    return options;
  }
}
