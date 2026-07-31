import { CustomTabView } from './custom-tab-view';

export class CustomSectionDetails {
  id: number;
  sectionName: string;
  visibilityKey: string;
  isEnabled: boolean;
  isDynamicSection: boolean;
  hasMultipleTabView: boolean;
  sectionOrder: number;
  customTabViews: CustomTabView[];
  icon: string;
}
