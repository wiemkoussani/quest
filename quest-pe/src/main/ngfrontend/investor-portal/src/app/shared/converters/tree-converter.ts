import { isUndefined } from 'lodash';
import { Category } from '../models/category';

export class TreeConverter {
  toTreeCountry(data: any[], onlyLowestLevel: boolean) {
    let treeData: any = [];
    let countries: any = [];
    data.map((region) => {
      if (region['active']) {
        let reg = {
          id: region['id'],
          label: region['name'],
          children: [],
          data: '',
          checkable: !onlyLowestLevel,
        };
        region['subRegions'].map((subRegion) => {
          if (subRegion['active']) {
            let subReg = {
              id: subRegion['id'],
              label: subRegion['name'],
              children: [],
              data: '',
              checkable: !onlyLowestLevel,
            };
            subRegion['countries'].map((country) => {
              if (country['active']) {
                let location = {
                  id: country['id'],
                  label: country['name'],
                  children: [],
                  data: '',
                  checkable: true,
                  displayLabel: country['name'],
                };
                subReg['children'].push(location);
                countries.push(location);
              }
            });
            reg['children'].push(subReg);
          }
        });
        treeData.push(reg);
      }
    });
    return { treeData, countries };
  }

  toTreeSector(data: any[]) {
    let treeData: any = [];
    let sectors: any = [];
    data.map((gics) => {
      if (gics['active']) {
        let sector = {
          id: gics['id'],
          label: gics['name'],
          children: [],
          data: '',
          checkable: true,
        };
        gics['groupIdustries'].map((groupIndustry) => {
          if (groupIndustry['active']) {
            let gpIndus = {
              id: groupIndustry['id'],
              label: groupIndustry['name'],
              children: [],
              data: '',
              checkable: true,
            };
            groupIndustry['industries'].map((industry) => {
              if (industry['active']) {
                let indus = {
                  id: industry['id'],
                  label: industry['name'],
                  children: [],
                  data: '',
                  checkable: true,
                };
                industry['subIdustries'].map((subIndustry) => {
                  if (subIndustry['active']) {
                    let convertedSector = {
                      id: subIndustry['id'],
                      label: subIndustry['name'],
                      children: [],
                      data: '',
                      checkable: true,
                    };
                    indus['children'].push(convertedSector);
                    sectors.push(subIndustry);
                  }
                });
                gpIndus['children'].push(indus);
              }
            });
            sector['children'].push(gpIndus);
          }
        });
        treeData.push(sector);
      }
    });
    return { treeData, sectors };
  }

  toTreeCategory(data: Category[]) {
    let folders: any[] = [];
    data
      .filter((folder) => folder.active == true)
      .map((folder) => {
        let parent: any = { label: '' };
        if (folder.folders.length == 0) {
          parent.id = folder.id;
          parent.label = folder.name;
          parent.data = '';
          parent.checkable = true;
        } else {
          parent = this.getChildFolders(folder);
          parent.id = folder.id;
          parent.label = folder.name;
          parent.data = '';
          parent.checkable = true;
        }
        folders.push(parent);
      });
    return folders;
  }

  toTreeCustom(data: any[]) {
    let result: any[] = [];
    data.map((element) => {
      let node: any = { label: '' };
      node.id = element.id;
      node.label = !isUndefined(element.name) ? element.name : element.value;
      node.data = '';
      node.checkable = true;
      result.push(node);
    });
    return result;
  }

  toMetricsTreeCustom(data: any[], templateDetails: any) {
    let result: any[] = [];
    data.map((element) => {
      let node: any = { label: '' };
      node.id = element.id;
      node.type = 'template';
      node.label = !isUndefined(element.name) ? element.name : element.value;
      node.data = '';
      node.checkable = true;
      node.children = this.extractTemplateGroup(data, templateDetails, element.id);
      result.push(node);
    });
    return result;
  }

  private extractTemplateGroup(data: any[], templateDetails: any, id: any) {
    let result: any[] = [];
    result = templateDetails[id];
    result.forEach((value) => {
      value.children = value.metrics;
      value.type = 'group';
      value.children.forEach((value) => {
        value.checkable = true;
        value.type = 'metric';
      });
      value.checkable = true;
    });
    return result;
  }

  getChildFolders(folder) {
    let parent: any = { label: '' };
    parent.children = [];
    folder.folders
      .filter((folder) => folder.active == true)
      .map((child) => {
        let childF: any = { label: '' };
        if (child.folders.length == 0) {
          childF.id = child.id;
          childF.label = child.name;
          childF.data = '';
          childF.checkable = true;
        } else {
          childF = this.getChildFolders(child);
          childF.id = child.id;
          childF.label = child.name;
          childF.data = '';
          childF.checkable = true;
        }
        parent.children.push(childF);
      });
    return parent;
  }
}
