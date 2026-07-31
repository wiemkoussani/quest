import { Component, Input, OnInit } from '@angular/core';
import * as Highcharts from 'highcharts';
import HC_networkgraph from 'highcharts/modules/networkgraph';
import { PrimeIcons } from 'primeng/api';
import { Activity, Contact } from 'models-lib';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';
import { ContactService } from '../../services/contact.service';
import { ImgUtilsService } from 'utils-lib';
import { StaticCategory } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/crm-contact/StaticCategory';
import { ActivityService } from '../../../crm-activity/services/activity.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { BidirectionalRelationService } from '../../../bidirectional-relations/services/bidirectional-relation.service';
import { TranslateService } from '@ngx-translate/core';
import { ConversationService } from '../../../real-time-chat/services/conversation.service';
import { PermissionService } from 'src/app/utils/services/permission.service';

HC_networkgraph(Highcharts);
@Component({
  selector: 'app-contact-dashboard',
  templateUrl: './contact-dashboard.component.html',
  styleUrls: ['./contact-dashboard.component.css'],
})
export class ContactDashboardComponent implements OnInit {
  @Input() data: any;
  @Input() accessRightsViewSet: any;
  contact: Contact = new Contact();
  Highcharts: typeof Highcharts = Highcharts;
  cols: any[];
  profilePicture: string | ArrayBuffer;
  linksAndCategories: StaticCategory[] = [];
  events = [];
  activities: Activity[];
  isLoaded: boolean = false;
  relations: [string, string][] = [];
  groupedRelations: string[] = [];
  relationsInfo: any[] = [];
  relationIcons: Map<string, string> = new Map<string, string>([
    ['CONTACT', 'url(assets/img/contact-icon.png)'],
    ['FUND', 'url(assets/img/prf-fund-icon.png)'],
    ['INVESTOR', 'url(assets/img/prf-ivestor-icon.png)'],
    ['USER', 'url(assets/img/prf-contact-icon.png)'],
    ['COMPANY', 'url(assets/img/prf-company-icon.png)'],
    ['DEAL', 'url(assets/img/prf-deal-icon.png)'],
  ]);
  translatedData: any;
  fullAddress: string;

  showEmail: boolean = true;
  showPhones: boolean = true;

  constructor(
    private conversationService: ConversationService,
    private translateService: TranslateService,
    private relationService: BidirectionalRelationService,
    private activityService: ActivityService,
    private contactService: ContactService,
    private imgUtilsService: ImgUtilsService,
    public permissionService: PermissionService,
  ) {
    this.translateService.get('CONTACTS').subscribe((res) => {
      this.translatedData = res;
      this.initializeContactTimeLine();
    });
  }

  private initializeContactTimeLine() {
    this.events = [
      {
        name: this.translatedData.INTRODUCED_ON,
        date: null,
        icon: PrimeIcons.CHECK,
        color: 'rgb(156 95 167)',
        hasAccess: true,
      },
      {
        name: this.translatedData.FIRST_ACTIVITY,
        date: null,
        icon: PrimeIcons.CHECK_SQUARE,
        color: 'rgb(157 101 0)',
        hasAccess: true,
      },
      {
        name: this.translatedData.LAST_ACTIVITY,
        date: null,
        icon: PrimeIcons.CHECK_CIRCLE,
        color: 'rgb(66 170 175)',
        hasAccess: true,
      },
    ];
  }

  async ngOnInit() {
    let operations = await this.permissionService.getCurrentOperations().toPromise();
    this.showEmail = operations.filter((role) => role.operation == 'showPrivateEmail').length > 0;
    this.showPhones = operations.filter((role) => role.operation == 'showPrivatePhone').length > 0;
    if (this.data.id != null) {
      this.relationService.loadRelations(this.data.id).subscribe(async (res) => {
        await this.constructRelationGraph(res, true);
      });
      this.relationService.getAllDynamicLinksWithEntityId(this.data.id).subscribe(async (res) => {
        await this.constructRelationGraph(res, false);
      });
      this.getContactById(this.data.id, this.data.revisionId)
        .toPromise()
        .then(async (res) => {
          this.contact = res;
          await this.addContactRelations();
          this.sortActivitiesByIntroducedDate();
          this.getPictureOrCard();
          this.linksAndCategories = this.processData([...this.contact.categories]);
          this.events[0].date = this.contact.introducedDate;
          this.events = [...this.events];
          this.isLoaded = true;
          this.fullAddress = this.getFullAddress();
        });
      this.getLastActivityDate().subscribe((date) => {
        this.events[1].date = date;
        this.events[1].hasAccess = this.hasActivitiesViewAccessRights();
        this.events = [...this.events];
      });
      this.getFirstActivityDate().subscribe((date) => {
        this.events[2].date = date;
        this.events[2].hasAccess = this.hasActivitiesViewAccessRights();
        this.events = [...this.events];
      });
    }
  }

  private sortActivitiesByIntroducedDate() {
    this.contact.activities.sort((a, b) => {
      const dateA = new Date(a.introducedDate).getTime();
      const dateB = new Date(b.introducedDate).getTime();
      return dateB - dateA;
    });
  }

  private async addContactRelations() {
    this.groupedRelations.forEach((r) => {
      this.relations.push([r, `${this.contact.firstName} ${this.contact.lastName}: CONTACT`]);
    });
    this.chartOptions.series[0].data = this.relations;
    this.chartOptions.series[0].nodes = this.relationsInfo;
    let imageUrl = '';
    if (this.contact.profilePicture) {
      await this.conversationService.getMemberImageBlobPath(this.contact.profilePicture);
      imageUrl = this.contact.profilePicture.blobPath;
    } else imageUrl = 'assets/img/user1.png';
    this.chartOptions.series[0].nodes.push({
      id: `${this.contact.firstName} ${this.contact.lastName}: CONTACT`,
      marker: {
        top: 100,
        symbol: `url(${imageUrl})`,
        width: 40,
        height: 40,
      },
      dataLabels: {
        enabled: false,
      },
    });
    this.chartOptions = { ...this.chartOptions };
  }

  private async constructRelationGraph(res, isStatic: boolean) {
    for (const elt of res) {
      if (!isStatic && elt.linkType.trim() == 'Investor') continue;

      let translated = '';
      let key = elt.linkSubType ? elt.linkSubType.trim() : elt.linkType.trim();

      await this.translateService
        .get(key)
        .toPromise()
        .then((res) => {
          translated = res;
        });

      const entityName = isStatic ? elt.entity.name : elt.entityName;
      const entityType = isStatic ? elt.entity.type : elt.entityType;

      this.relations.push([translated, `${entityName}: ${entityType}`]);
      this.groupedRelations.push(translated);

      this.relationsInfo.push({
        id: translated,
        marker: {
          symbol: 'url(assets/img/icons8-lien-100.png)',
          top: 100,
          width: 30,
          height: 30,
        },
      });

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

  getLastActivityDate() {
    if (!isNil(this.data.revisionId))
      return this.activityService.getlastActivityDateAtSpecificRevision(this.data.id, this.data.revisionId);
    return this.activityService.getlastActivityDate(this.data.id);
  }

  getFirstActivityDate() {
    if (!isNil(this.data.revisionId))
      return this.activityService.getFirstActivityDateAtSpecificRevision(this.data.id, this.data.revisionId);
    return this.activityService.getFirstActivityDate(this.data.id);
  }
  processData(data: any[]) {
    const grouped = new Map();

    // Group by value
    data.forEach((item) => {
      if (!grouped.has(item.value)) {
        grouped.set(item.value, []);
      }
      grouped.get(item.value).push(item);
    });

    const result = [];
    // Process each value group
    grouped.forEach((items, value) => {
      const allSubcategories = new Map();

      // Aggregate all subcategories and decide dynamic status
      items.forEach((item) => {
        item.subCategories.forEach((subCategory) => {
          if (!allSubcategories.has(subCategory.value) || subCategory.dynamic) {
            allSubcategories.set(subCategory.value, subCategory.dynamic);
          }
        });
      });

      // Construct the new item
      const newItem = {
        value,
        subCategories: Array.from(allSubcategories).map(([value, dynamic]) => ({
          value,
          dynamic,
        })),
        dynamic: Array.from(allSubcategories.values()).some((dyn) => dyn === true),
      };

      result.push(newItem);
    });

    return result;
  }
  getPictureOrCard() {
    if (this.contact.profilePicture != null) {
      let reader = new FileReader();
      reader.addEventListener(
        'load',
        () => {
          this.profilePicture = reader.result;
        },
        false,
      );
      this.imgUtilsService.getProfilePictureFromService(this.contact.profilePicture.id, reader);
    }
  }
  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactOverviewById(id);
    }
    return this.contactService.getContactOverviewByIdAtSpecificRevision(id, revisionId);
  }

  chartOptions: {
    plotOptions: {
      networkgraph: {
        dataLabels: { enabled: boolean; linkFormat: string };
        keys: string[];
        layoutAlgorithm: { enableSimulation: boolean };
      };
    };
    series: {
      dataLabels: {
        formatter: () => string | any;
        verticalAlign: string;
        color: string;
        textPath: { enabled: boolean };
        y: number;
        style: { fontFamily: string; fontSize: string };
        align: string;
        enabled: boolean;
        linkFormat: string;
      };
      nodes: any[];
      data: any[];
      marker: { radius: number };
      type: string;
    }[];
    title: { text: string };
    chart: { width: string; type: string; height: string };
  } = {
    chart: {
      type: 'networkgraph',
      height: '250',
      width: '500',
    },
    title: {
      text: '',
    },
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
        marker: {
          radius: 30,
        },
        type: 'networkgraph',
        dataLabels: {
          textPath: {
            enabled: false,
          },
          enabled: true,
          linkFormat: '',
          color: '#505050',
          style: {
            fontSize: '12px',
            fontFamily: 'OpenSans SemiBold',
          },
          align: 'center',
          y: -10,
          verticalAlign: 'bottom',
          formatter() {
            let label = this.point.name;
            let index = label.indexOf(':');
            if (index != -1 && label.length > index + 1) {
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
  generateTooltip(activity): string {
    let tooltip = ` ${this.translatedData.A} ${activity.type?.value || ''}`;
    if (activity.subject) {
      tooltip += ` ${this.translatedData.FOR}  ${activity.subject}`;
    }
    if (activity.relatedTo?.length > 0) {
      const relatedNames = activity.relatedTo.map((rt) => rt.name).join(', ');
      tooltip += ` ${this.translatedData.RELATED_TO} ${relatedNames}`;
    }
    if (activity.internalParticipants?.length > 0 || activity.externalParticipants?.length > 0) {
      tooltip += ` ${this.translatedData.SCHEDULED_WITH}`;
      if (activity.internalParticipants?.length > 0) {
        const internalNames = activity.internalParticipants
          .map((internal) => `${internal.firstName} ${internal.lastName}`)
          .join(', ');
        tooltip += ` ${this.translatedData.INTERNAL_PARTICIPANTS} ${internalNames}`;
      }
      if (activity.internalParticipants?.length > 0 && activity.externalParticipants?.length > 0) {
        tooltip += ` ${this.translatedData.AND} `;
      }
      if (activity.externalParticipants?.length > 0) {
        const externalNames = activity.externalParticipants
          .map((external) => `${external.firstName} ${external.lastName}`)
          .join(', ');
        tooltip += ` ${this.translatedData.EXTERNAL_PARTICIPANTS} ${externalNames}`;
      }
    }
    return `${tooltip}.`;
  }

  showPanel($event, panel: OverlayPanel) {
    panel.toggle($event);
  }

  getFullAddress(): string {
    let address = '';
    const fullAddress = this.contact.addresses[0];
    if (
      fullAddress == null ||
      (!fullAddress.address &&
        !fullAddress.city &&
        !fullAddress.state &&
        !fullAddress.zip &&
        fullAddress.country === null)
    ) {
      return '';
    }
    if (fullAddress.address) {
      address += `${fullAddress.address} , `;
    }
    if (fullAddress.city) {
      address += `${fullAddress.city} , `;
    }
    if (fullAddress.state) {
      address += `${fullAddress.state} , `;
    }
    if (fullAddress.zip !== null) {
      address += `${fullAddress.zip} , `;
    }
    if (fullAddress.country !== null && fullAddress.country.name !== '') {
      address += fullAddress.country.name;
    }
    address = address.replace(/ , $/, '');

    return address;
  }
  hasRelationViewAccessRights() {
    return this.accessRightsViewSet.includes('CONTACT_RELATIONS');
  }
  hasActivitiesViewAccessRights() {
    return this.accessRightsViewSet.includes('CONTACT_ACTIVITIES');
  }
}
