import { TreeNode } from 'primeng/api';
import { MetricSection } from '../models/metric-section';
import { isNil } from 'lodash';

export class MetricConverter {
  constructor() {}

  toMetricSection(catalog: TreeNode[]) {
    let catalogDto: MetricSection[] = [];
    catalog.map((treeSec) => {
      let treeSection = treeSec[0];
      let sectionDto: MetricSection = new MetricSection();
      sectionDto = treeSection.data.entity;
      sectionDto.subSections = [];
      if (!isNil(treeSection.data.entity.id)) sectionDto.id = treeSection.data.entity.id;
      treeSection.children.map((subSection) => {
        let subSectionDto: MetricSection;
        subSectionDto = isNil(subSection.data.entity) ? new MetricSection() : subSection.data.entity;
        subSectionDto.metrics = [];
        subSection.children.map((metric) => {
          if (metric.type != 'addMetric') {
            subSectionDto.metrics.push(metric.data.entity);
          }
        });
        sectionDto.subSections.push(subSectionDto);
      });
      catalogDto.push(sectionDto);
    });
    return catalogDto;
  }

  toMetricSectionTree(catalog: MetricSection[], isEditable: boolean) {
    let catalogTree: any[] = [];
    let sectionIndex = 0;
    catalog.map((section) => {
      let sectionTree: TreeNode = {
        label: section.name,
        data: { entity: section, index: sectionIndex, showEdit: false },
        children: [],
        expanded: true,
        type: 'SECTION',
        key: `section_${section.id}`,
      };
      let subSectionIndex = 0;
      section.subSections.map((subSection) => {
        if (subSection.active) {
          let subSectionTree: TreeNode = {
            label: subSection.name,
            data: { entity: subSection, index: subSectionIndex, showEdit: false },
            children: [],
            expanded: true,
            type: 'SUBSECTION',
            key: `subSection_${subSection.id}`,
          };
          let metricIndex = 0;
          subSection.metrics.map((metric) => {
            if (metric.active) {
              let metricTree: TreeNode = {
                label: metric.name,
                data: { entity: metric, index: metricIndex, showEdit: false },
                type: 'METRIC',
                key: `metric_${metric.id}`,
              };
              subSectionTree.children.push(metricTree);
              metricIndex++;
            }
          });
          sectionTree.children.push(subSectionTree);
          subSectionIndex++;
        }
      });
      let sec: TreeNode[] = [];
      sec.push(sectionTree);
      catalogTree.push(sec);
      sectionIndex++;
    });
    return catalogTree;
  }
}
