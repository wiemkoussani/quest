import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import * as Highcharts from 'highcharts';
import hcNetworkgraph from 'highcharts/modules/networkgraph';
import { CompanyDetails } from 'models-lib';
import { Subject, forkJoin, of, Observable, from, firstValueFrom } from 'rxjs';
import { catchError, map, switchMap, takeUntil, tap } from 'rxjs/operators';
import { isNil } from 'lodash';
import { CompanyService } from '../../services/company.service';
import { ActivityService } from '../../../crm-activity/services/activity.service';
import { BidirectionalRelationService } from '../../../bidirectional-relations/services/bidirectional-relation.service';
import { TranslateService } from '@ngx-translate/core';
import { ImgUtilsService } from 'utils-lib';

hcNetworkgraph(Highcharts);
@Component({
  selector: 'app-company-dashboard',
  templateUrl: './company-dashboard.component.html',
  styleUrls: ['./company-dashboard.component.css'],
})
export class CompanyDashboardComponent implements OnInit, OnDestroy {
  @Input() data!: { id: number; revisionId?: number; readOnly?: boolean };
  @Input() accessRightsViewSet: any;
  Highcharts: typeof Highcharts = Highcharts;
  company: CompanyDetails = new CompanyDetails();
  isLoaded = false;

  // image related
  companyLogo: string | ArrayBuffer | null = null;
  //timeline related
  events: Array<{ year: number; label: string }> = [];

  // Relations graph
  relations: [string, string][] = [];
  groupedRelations: string[] = [];
  relationsInfo: any[] = [];

  chartOptions = {
    chart: {
      type: 'networkgraph',
      height: '250',
      width: '500',
    },
    title: { text: '' },
    plotOptions: {
      networkgraph: {
        keys: ['from', 'to'],
        layoutAlgorithm: {
          enableSimulation: false,
        },
        dataLabels: {
          enabled: false,
          linkFormat: '',
        },
      },
    },
    series: [
      {
        marker: { radius: 30 },
        type: 'networkgraph',
        dataLabels: {
          textPath: { enabled: false },
          enabled: true,
          linkFormat: '',
          color: '#505050',
          style: {
            fontSize: '12px',
            fontFamily: 'OpenSans SemiBold',
          },
          align: 'center',
          // eslint-disable-next-line id-length
          y: -10,
          verticalAlign: 'bottom',
          formatter() {
            let label = this.point.name;
            let index = label.indexOf(':');
            if (index !== -1 && label.length > index + 1) {
              return label.substring(0, index);
            }
            return label;
          },
        },
        nodes: [],
        data: [],
      },
    ],
  };

  private destroy$ = new Subject<void>();

  relationIcons: Map<string, string> = new Map<string, string>([
    ['CONTACT', 'url(assets/img/contact-icon.png)'],
    ['FUND', 'url(assets/img/prf-fund-icon.png)'],
    ['INVESTOR', 'url(assets/img/prf-ivestor-icon.png)'],
    ['USER', 'url(assets/img/prf-contact-icon.png)'],
    ['COMPANY', 'url(assets/img/prf-company-icon.png)'],
    ['DEAL', 'url(assets/img/prf-deal-icon.png)'],
  ]);

  constructor(
    private translateService: TranslateService,
    private relationService: BidirectionalRelationService,
    private activityService: ActivityService,
    private companyService: CompanyService,
    private imgUtilsService: ImgUtilsService,
  ) {}

  /*   data helpers  */
  hasCompanyCategory(): boolean {
    return !!this.company?.category;
  }

  hasCompanyDescription(): boolean {
    return !!this.companyDescription && this.companyDescription.length > 0;
  }

  hasWebsite(): boolean {
    return !!this.websiteUrl;
  }
  showPanel(event: Event, panel: any): void {
    panel.toggle(event);
  }
  hasPrimarySector(): boolean {
    return Array.isArray(this.company?.companySector) && this.company.companySector.length > 0;
  }
  hasSecondarySector(): boolean {
    return Array.isArray(this.company?.groupIndustry) && this.company.groupIndustry.length > 0;
  }

  hasMainContact(): boolean {
    return !!this.mainContactsLabels && this.mainContactsLabels.length > 0;
  }

  hasCompanyOwner(): boolean {
    return !!this.companyOwnersLabels && this.companyOwnersLabels.length > 0;
  }

  ngOnInit(): void {
    if (!this.data?.id) return;
    this.activityService.companyId.next(this.data.id);

    forkJoin({
      companyRaw: this.getCompanyById(this.data.id, this.data.revisionId),
      activities: this.loadCompanyActivities(),
      staticRelations: this.hasRelationViewAccessRights()
        ? this.relationService.loadRelations(this.data.id).pipe(catchError(() => of([])))
        : of([]),
      dynamicRelations: this.hasRelationViewAccessRights()
        ? this.relationService.getAllDynamicLinksWithEntityId(this.data.id).pipe(catchError(() => of([])))
        : of([]),
    })
      .pipe(
        takeUntil(this.destroy$),
        map((res) => {
          const company = new CompanyDetails();
          company.convertToCompany(res.companyRaw);
          this.company = company;
          this.activities = [...res.activities];
          this.sortActivitiesByIntroducedDate();
          return res;
        }),
        switchMap(({ staticRelations, dynamicRelations }) => {
          this.resetRelationsGraph();

          return forkJoin([
            from(this.constructRelationGraph(staticRelations as any[], true)),
            from(this.constructRelationGraph(dynamicRelations as any[], false)),
          ]).pipe(
            tap(() => {
              this.buildTimeline(this.company);
              this.isLoaded = true;
              this.getPictureOrCard();
            }),
          );
        }),
      )
      .subscribe();
  }

  getPictureOrCard(): void {
    if (this.company?.companyLogo?.id) {
      const reader = new FileReader();

      reader.addEventListener(
        'load',
        () => {
          this.companyLogo = reader.result;
          this.addCompanyRelations();
        },
        false,
      );

      this.imgUtilsService.getProfilePictureFromService(this.company.companyLogo.id, reader);
    } else {
      this.addCompanyRelations();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get companyDescription(): string {
    return (this.company as any)?.companyDescription ?? '';
  }

  get websiteUrl(): string | null {
    const url = (this.company as any)?.website;
    if (!url) return null;
    return url.startsWith('http') ? url : `http://${url}`;
  }

  get mainContactsLabels(): string[] {
    const contacts = (this.company?.contacts ?? []) as any[];
    return contacts
      .map((contact) => {
        const fullName = `${contact.firstName ?? ''} ${contact.lastName ?? ''}`.trim();
        return fullName || contact.name || '';
      })
      .filter(Boolean);
  }
  get companyOwnersLabels(): string[] {
    const owners = (this.company?.companyOwners ?? []) as any[];
    return owners
      .map((owner) => {
        const fullName = `${owner.firstName ?? ''} ${owner.lastName ?? ''}`.trim();
        return fullName || owner.name || '';
      })
      .filter(Boolean);
  }

  hasRelationViewAccessRights() {
    return this.accessRightsViewSet?.includes('COMPANY_RELATIONS');
  }
  private getCompanyById(id: number, revisionId?: number): Observable<any> {
    return isNil(revisionId)
      ? this.companyService.getCompany(id)
      : this.companyService.getCompanyAtSpecificRevision(id, revisionId);
  }

  private buildTimeline(company: any): void {
    if (!Array.isArray(company?.companyKeys)) {
      this.events = [];
      return;
    }

    this.events = company.companyKeys
      .filter((key: any) => key?.date && key?.companyKeyParameter?.value)
      .map((key: any) => {
        const year = this.toYear(key.date);

        return {
          year,
          label: key.companyKeyParameter.value,
        };
      })
      .filter((event) => event.year > 0)
      .sort((first, second) => first.year - second.year);
  }

  private toYear(value: any): number {
    if (!value) return 0;
    const date = new Date(value);
    return isNaN(date.getTime()) ? 0 : date.getFullYear();
  }

  private resetRelationsGraph(): void {
    this.relations = [];
    this.groupedRelations = [];
    this.relationsInfo = [];
    this.chartOptions.series[0].data = [];
    this.chartOptions.series[0].nodes = [];
  }
  private async constructRelationGraph(res, isStatic: boolean) {
    for (const elt of res) {
      if (!isStatic && elt.linkType?.trim() === 'Investor') continue;

      let translated = '';
      let key = elt.linkSubType ? elt.linkSubType.trim() : elt.linkType?.trim();
      translated = await firstValueFrom(this.translateService.get(key));
      const entityName = isStatic ? elt.entity?.name : elt.entityName;
      const entityType = isStatic ? elt.entity?.type : elt.entityType;

      this.relations.push([translated, `${entityName}: ${entityType}`]);
      this.groupedRelations.push(translated);
      if (!this.relationsInfo.some((node) => node.id === translated)) {
        this.relationsInfo.push({
          id: translated,
          marker: {
            symbol: 'url(assets/img/icons8-lien-100.png)',
            top: 100,
            width: 30,
            height: 30,
          },
        });
      }

      if (!this.relationsInfo.some((node) => node.id === `${entityName}: ${entityType}`)) {
        this.relationsInfo.push({
          id: `${entityName}: ${entityType}`,
          marker: {
            top: 100,
            symbol: this.relationIcons.get(entityType),
            width: 30,
            height: 30,
          },
        });
      }
    }
  }
  private async addCompanyRelations() {
    this.groupedRelations.forEach((relation) => {
      this.relations.push([relation, `${this.company.name}: COMPANY`]);
    });

    const imageUrl = this.companyLogo ?? 'assets/img/prf-company-icon.png';
    this.chartOptions = {
      ...this.chartOptions,
      series: [
        {
          ...this.chartOptions.series[0],
          data: [...this.relations],
          nodes: [
            ...this.relationsInfo,
            {
              id: `${this.company.name}: COMPANY`,
              marker: {
                top: 100,
                symbol: `url(${imageUrl})`,
                width: 40,
                height: 40,
              },
              dataLabels: { enabled: false },
            },
          ],
        },
      ],
    };
  }

  activities: any[] = [];
  hasActivitiesViewAccessRights(): boolean {
    return this.accessRightsViewSet?.includes('COMPANY_PROFILE');
  }
  private sortActivitiesByIntroducedDate(): void {
    this.activities.sort((first, second) => {
      const dateA = new Date(first.introducedDate).getTime();
      const dateB = new Date(second.introducedDate).getTime();
      return dateB - dateA;
    });
  }
  private loadCompanyActivities(): Observable<any[]> {
    return this.activityService
      .loadActivities({
        pageSize: 3,
        pageNumber: 1,
        relatedTo: [
          {
            id: this.data.id,
            type: 'COMPANY',
          },
        ],
      } as any)
      .pipe(map((res: any) => res?.results ?? []));
  }

  getActivityIcon(activity: any): string {
    switch (activity.type?.value) {
      case 'COMPANY.ACTIVITY_MEETING':
        return 'fa-calendar-alt';
      case 'COMPANY.ACTIVITY_DINNER':
        return 'fa-utensils';
      case 'COMPANY.ACTIVITY_CALL':
        return 'fa-phone';
      default:
        return 'fa-ellipsis-h';
    }
  }
  generateTooltip(activity: any): string {
    let tooltip = ` ${this.translateService.instant('CONTACTS.A')} ${activity.type?.value || ''}`;

    if (activity.subject) {
      tooltip += ` ${this.translateService.instant('CONTACTS.FOR')} ${activity.subject}`;
    }

    if (activity.relatedTo?.length) {
      tooltip += ` ${this.translateService.instant('CONTACTS.RELATED_TO')} ${activity.relatedTo
        .map((relation) => relation.name)
        .join(', ')}`;
    }

    if (activity.internalParticipants?.length || activity.externalParticipants?.length) {
      tooltip += ` ${this.translateService.instant('CONTACTS.SCHEDULED_WITH')}`;

      if (activity.internalParticipants?.length) {
        tooltip += ` ${this.translateService.instant('CONTACTS.INTERNAL_PARTICIPANTS')} ${activity.internalParticipants
          .map((participant) => `${participant.firstName} ${participant.lastName}`)
          .join(', ')}`;
      }

      if (activity.externalParticipants?.length) {
        tooltip += ` ${this.translateService.instant('CONTACTS.EXTERNAL_PARTICIPANTS')} ${activity.externalParticipants
          .map((participant) => `${participant.firstName} ${participant.lastName}`)
          .join(', ')}`;
      }
    }

    return `${tooltip}.`;
  }
}
