import { ContactName } from './contact-name';
import { Location } from './location';
import { GICS } from './gics';
import { Parameter } from './parameter';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';

export class FicheEsgParameter {
  contacts: Array<ContactName>;
  companyName: String;
  country: Location;
  description: Text;
  impactThesis: Text;
  environmentalCategory: Parameter = new Parameter(1, '', true);
  industrySectors: Array<any>;
  investmentAmount: number;
  eandsCategories: any[] = [];
  actionPlanStatus: Parameter[];
  scorings: any[] = [];
  grades: any[] = [];
  sector: any[] = [];
  groupIndustry: any[] = [];
  displayedSectors: String[] = [];
  displayedGroupIndustry: string[] = [];
  siteCategories: Parameter[] = [];
  isGics: boolean = true;

  constructor(public featureToggleService: FeatureToggleService) {}

  public convertFicheEsgSectors() {
    if (this.isGics) {
      this.industrySectors.map((s) => {
        this.displayedGroupIndustry.push(`${s.name}, `);
        this.displayedSectors.push(`${s.name}, `);
      });
    } else {
      this.sector.map((sector) => this.displayedSectors.push(`${sector.name}, `));
      this.groupIndustry.map((gpIndustry) => this.displayedGroupIndustry.push(`${gpIndustry.name}, `));
    }
    this.displayedSectors = [...this.displayedSectors];
    this.displayedGroupIndustry = [...this.displayedGroupIndustry];
  }
}
