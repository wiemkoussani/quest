import { Injectable } from '@angular/core';
import { map, switchMap } from 'rxjs/operators';
import { ContactDetailsComponent } from '../../crm-contact/components/contact-details/contact-details.component';
import { LARGE } from 'utils-lib';
import { CompanyDetailsComponent } from '../../company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from '../../pipeline/pipeline.config';
import { FundDetailsComponent } from '../../fund/components/fund-details/fund-details.component';
import { FUND_DETAILS_CONFIG } from '../../fund/fund.config';
import { defer, Observable, of } from 'rxjs';
import { PipelineService } from '../../pipeline/services/pipeline.service';
import { ContactService } from '../../crm-contact/services/contact.service';
import { DealService } from '../../deal/services/deal.service';
import { DynamicWindowComponent, WindowConfigService, WindowService } from 'window-lib';
import { EntityRelatedDto } from '../../bidirectional-relations/models/EntityRelatedDto';
import { EntityDetailsWindowConfig } from '../../bidirectional-relations/services/bidirectional-relation.service';
import { ActiveFundsService } from '../../fund/services/active-funds.service';
import { CompanyService } from '../../company/services/company.service';
import { InvestorsService } from '../../investors/services/investors.service';
import { InvestorDetailsComponent } from '../../investors/components/investor-details/investor-details.component';
import { INVESTOR_DETAILS_CONFIG } from '../../investors/investors.config';

@Injectable({
  providedIn: 'root',
})
/**
 * subscribe to the buildEntityWindow or one of the public methods
 * then open the window :
 * .subscribe(componentConfig=>this.windowService.openWindowDeprecated(componentConfig.component,componentConfig.data,componentConfig.windowConfig)
 */
export class EntityComponentBuilderService {
  constructor(
    private dealService: DealService,
    private windowService: WindowService,
    private investorsService: InvestorsService,
    private windowConfigService: WindowConfigService,
    private contactService: ContactService,
    private companyService: CompanyService,
    private activeFundsService: ActiveFundsService,
    private pipelineService: PipelineService,
  ) {}

  /**
   * to be used only when the entity is not Known
   * @param entityRelatedDto
   */
  buildEntityWindow(
    entityRelatedDto: EntityRelatedDto,
  ): Observable<
    EntityDetailsWindowConfig<
      FundDetailsComponent | CompanyDetailsComponent | InvestorDetailsComponent | ContactDetailsComponent
    >
  > {
    switch (entityRelatedDto.entityRelatedType) {
      case 'CONTACT':
        return this.buildContactEntityComponent(entityRelatedDto.entityRelatedId);
      case 'COMPANY':
        return this.buildCompanyEntityComponent(entityRelatedDto.entityRelatedId);
      case 'FUND':
        return this.buildFundEntityComponent(entityRelatedDto.entityRelatedId);
      case 'INVESTOR':
        return this.buildInvestorEntityComponent(entityRelatedDto.entityRelatedId);
      case 'VEHICLE':
        return this.buildInvestorEntityComponent(entityRelatedDto.entityRelatedId);
      default:
        return this.buildEmptyComponent();
    }
  }

  /**
   * to be used only when the entity is not Known
   * @param entityRelatedDto
   */
  openEntityWindow(entityRelatedDto: EntityRelatedDto): Promise<DynamicWindowComponent> {
    switch (entityRelatedDto.entityRelatedType) {
      case 'CONTACT':
        return this.openContactWindowDetails(entityRelatedDto.entityRelatedId);
      case 'COMPANY':
        return this.openCompanyWindowDetails(entityRelatedDto.entityRelatedId);
      case 'FUND':
        return this.openFundWindowDetails(entityRelatedDto.entityRelatedId);
      case 'INVESTOR':
        return this.openInvestorWindowDetails(entityRelatedDto.entityRelatedId);
      case 'VEHICLE':
        return this.openVehicleWindowDetails(entityRelatedDto.entityRelatedId);
      default:
        return this.openEntityWindow(entityRelatedDto);
    }
  }

  /**.
   * build the component when  you know the fund id
   * @param entityRelatedId
   */
  public buildFundEntityComponent(
    entityRelatedId: number,
  ): Observable<EntityDetailsWindowConfig<FundDetailsComponent>> {
    return this.getFundDetails(entityRelatedId).pipe(
      map((data) => {
        return {
          data: { fund: data },
          component: FundDetailsComponent,
          windowConfig: this.windowConfigService.createConfig(FUND_DETAILS_CONFIG, data?.name),
        };
      }),
    );
  }

  /**
   * build the component when  you know the company id
   * @param entityRelatedId
   */
  public buildCompanyEntityComponent(
    entityRelatedId: number,
  ): Observable<EntityDetailsWindowConfig<CompanyDetailsComponent>> {
    return this.getCompanyDetails(entityRelatedId).pipe(
      map((data) => {
        return {
          data,
          component: CompanyDetailsComponent,
          windowConfig: this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, data?.shortName),
        };
      }),
    );
  }

  /**
   * build the component when  you know the contact id
   * @param entityRelatedId
   */
  buildContactEntityComponent(entityRelatedId: number): Observable<EntityDetailsWindowConfig<ContactDetailsComponent>> {
    return this.getContactDetails(entityRelatedId).pipe(
      map((data) => {
        return {
          data,
          component: ContactDetailsComponent,
          windowConfig: this.windowConfigService.createConfig(LARGE, `${data?.firstName} ${data?.lastName}`),
        };
      }),
    );
  }

  /**
   * build the component when  you know the contact id
   * @param entityRelatedId
   */
  buildInvestorEntityComponent(
    entityRelatedId: number,
  ): Observable<EntityDetailsWindowConfig<InvestorDetailsComponent>> {
    let windowConf = { ...INVESTOR_DETAILS_CONFIG };
    return this.getInvestorDetails(entityRelatedId).pipe(
      map((data) => {
        return {
          data,
          component: InvestorDetailsComponent,
          windowConfig: this.windowConfigService.createConfig(windowConf, data?.name),
        };
      }),
    );
  }

  /**
   * build the component when  you know the contact id
   * @param entityRelatedId
   */
  buildVehicleEntityComponent(
    entityRelatedId: number,
  ): Observable<EntityDetailsWindowConfig<InvestorDetailsComponent>> {
    let windowConf = { ...INVESTOR_DETAILS_CONFIG };
    return this.getInvestorDetails(entityRelatedId).pipe(
      map((data) => {
        return {
          data: { ...data, isInvestorVehicle: true, investorVehicle: data },
          component: InvestorDetailsComponent,
          windowConfig: this.windowConfigService.createConfig(windowConf, data?.name),
        };
      }),
    );
  }

  /**
   * open Investor Window Directly with id
   * @param investorId
   */
  openInvestorWindowDetails(investorId: number) {
    return this.buildInvestorEntityComponent(investorId)
      .pipe(
        switchMap((componentConfig) =>
          defer(() => {
            return this.windowService.openWindowDeprecated(
              componentConfig.component,
              componentConfig.data,
              componentConfig.windowConfig,
            );
          }),
        ),
      )
      .toPromise();
  }

  /**
   * open vehicle window directly with vehicle id
   * @param investorId
   */
  openVehicleWindowDetails(investorId: number) {
    return this.buildVehicleEntityComponent(investorId)
      .pipe(
        switchMap((componentConfig) =>
          defer(() => {
            return this.windowService.openWindowDeprecated(
              componentConfig.component,
              componentConfig.data,
              componentConfig.windowConfig,
            );
          }),
        ),
      )
      .toPromise();
  }

  /**
   * open fund window directly with fund id
   * @param fundId
   */
  openFundWindowDetails(fundId: number) {
    return this.buildFundEntityComponent(fundId)
      .pipe(
        switchMap((componentConfig) =>
          defer(() => {
            return this.windowService.openWindowDeprecated(
              componentConfig.component,
              componentConfig.data,
              componentConfig.windowConfig,
            );
          }),
        ),
      )
      .toPromise();
  }

  /**
   * open contact window directly with fund id
   * @param contactId
   */
  openContactWindowDetails(contactId: number) {
    return this.buildContactEntityComponent(contactId)
      .pipe(
        switchMap((componentConfig) =>
          defer(() => {
            return this.windowService.openWindowDeprecated(
              componentConfig.component,
              componentConfig.data,
              componentConfig.windowConfig,
            );
          }),
        ),
      )
      .toPromise();
  }

  /**
   * open company window directly with fund id
   * @param companyId
   */
  openCompanyWindowDetails(companyId: number) {
    return this.buildCompanyEntityComponent(companyId)
      .pipe(
        switchMap((componentConfig) =>
          defer(() => {
            return this.windowService.openWindowDeprecated(
              componentConfig.component,
              componentConfig.data,
              componentConfig.windowConfig,
            );
          }),
        ),
      )
      .toPromise();
  }

  private getFundDetails(fundId: number): Observable<any> {
    return this.activeFundsService.getSummaryOfFund(fundId);
  }

  private getCompanyDetails(companyId: number) {
    return this.companyService.getCompany(companyId);
  }

  private getContactDetails(contactId: number) {
    return this.pipelineService.getContactById(contactId);
  }

  private getInvestorDetails(investorId: number) {
    return this.investorsService.getSummaryOfInvestor(investorId);
  }

  private buildEmptyComponent(): Observable<
    EntityDetailsWindowConfig<FundDetailsComponent | CompanyDetailsComponent | ContactDetailsComponent>
  > {
    return of({
      data: null,
      component: null,
      windowConfig: null,
    });
  }
}
export enum entityBuilderTypeEnum {
  CONTACT = 'CONTACT',
  COMPANY = 'COMPANY',
  FUND = 'FUND',
  INVESTOR = 'INVESTOR',
  VEHICLE = 'VEHICLE',
}

function getKeyOfObject<T>(enumObject: T): string[] {
  return Object.keys(enumObject);
}
/**
 *
 * @param referenceEnum should be valid enum
 * @param element an object that have a key equal to one of the enum keys
 * @param keyOfElement should be a key of element object
 */
export function getValueWithKeyEqual<T, K>(referenceEnum: K, element: T, keyOfElement: string) {
  let enumKeys = getKeyOfObject<K>(referenceEnum);
  return enumKeys.some((key) => key === element[keyOfElement]) ? element : null;
}
