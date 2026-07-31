import { Component, OnInit } from '@angular/core';
import { isNil } from 'lodash';
import { Window } from 'window-lib';

@Component({
  selector: 'app-sector-tree-percentage-distribution',
  templateUrl: './sector-tree-percentage-distribution.component.html',
  styleUrls: ['./sector-tree-percentage-distribution.component.css'],
})
export class SectorTreePercentageDistributionComponent extends Window implements OnInit {
  isEqualDistribution: boolean = false;
  clonedElements: any[] = [];
  type: string;
  validTotalPercentage: boolean = true;
  updateConfig: any = {};
  parentElements: any[] = [];
  orderedElements: any[] = [];
  treeData: any[] = [];
  originalTreeData: any[] = [];
  parentNodes: any[] = [];
  clonedElementsToSave: any[] = [];

  constructor() {
    super();
  }

  ngOnInit() {
    this.clonedElements = [...this.data.elements];
    this.treeData = this.data.treeData;
    this.setParentNode(this.treeData);
    this.initializeData();
    this.clonedElements = this.removeDuplicates();
    this.clonedElements.forEach((element: any) => {
      if (isNil(element.children) || element.children.length === 0) {
        this.updateDataDistribution(element);
      }
    });
    this.getExpandedNode();
  }

  initializeData() {
    this.orderedElements = [];
    this.clonedElements.forEach((element) => {
      this.getParent(element.id, this.treeData);
    });
    this.clonedElements.forEach((clonedElement) => {
      this.parentNodes.forEach((element) => {
        if (element != undefined) {
          if (element.children.find((el) => el.id == clonedElement.id) != undefined) {
            clonedElement.parent = element;
          }
        }
      });
    });
    this.clonedElements.forEach((element) => {
      this.pushOrderedNode(element);
      let i: number = 0;
      this.parentElements.reverse().forEach((element) => {
        element.level = i;
        this.orderedElements.push(element);
        i++;
      });
      this.parentElements = [];
    });
    this.clonedElements = [...this.orderedElements];
  }

  removeDuplicates(): any[] {
    let result: any[] = [];
    this.clonedElements.forEach((element) => {
      if (result.find((el) => el.id == element.id) == undefined) {
        result.push(element);
        if (element.children != undefined) {
          element.children.forEach((childElement) => {
            if (this.clonedElements.find((el) => el.id == childElement.id)) {
              result.push(this.clonedElements.find((el) => el.id == childElement.id));
              const foundChild = this.clonedElements.find((el) => el.id == childElement.id);

              if (foundChild && foundChild.children) {
                foundChild.children.forEach((childOfchildElement) => {
                  if (this.clonedElements.find((el) => el.id == childOfchildElement.id)) {
                    result.push(this.clonedElements.find((el) => el.id == childOfchildElement.id));
                    const foundGrandchild = this.clonedElements.find((el) => el.id == childOfchildElement.id);

                    if (foundGrandchild && foundGrandchild.children) {
                      foundGrandchild.children.forEach((childOfElement) => {
                        if (this.clonedElements.find((el) => el.id == childOfElement.id)) {
                          result.push(this.clonedElements.find((el) => el.id == childOfElement.id));
                        }
                      });
                    }
                  }
                });
              }
            }
          });
        }
      }
    });
    return result;
  }

  getParent(id: number, tree: any[]): any {
    let result: any;
    tree.forEach((element) => {
      if (element.id == id) {
        result = element;
        this.parentNodes.push(element.parent);
        return result;
      } else if (element.children != undefined && result == undefined) {
        this.getParent(id, element.children);
      }
    });
    return result;
  }

  setParentNode(tree: any[]) {
    tree.forEach((element) => {
      if (element.children != undefined) {
        if (!element.selectable) {
          element.data = 0;
        }
        element.children.forEach((el) => {
          el.parent = element;
        });
        this.setParentNode(element.children);
      }
    });
  }

  pushOrderedNode(node: any) {
    if (!isNil(node)) {
      this.parentElements.push(node);
      if (!isNil(node.parent)) {
        this.pushOrderedNode(node.parent);
      }
    }
  }

  updateDataDistribution(node: any) {
    if (!isNil(node?.parent)) {
      if (!isNil(node.parent.children)) {
        let somme = 0;
        node.parent.children.forEach((child) => {
          this.clonedElements
            .filter((element) => element.id == child.id)
            .map((element) => {
              somme += element.data;
            });
        });
        node.parent.data = somme;
        this.clonedElements
          .filter((element) => element.id == node.parent.id)
          .map((element) => {
            element.data = node.parent.data;
            //element.displayLabel = `${node.parent.label} ${node.parent.data}%`;
          });
        this.updateDataDistribution(node.parent);
      }
    }
  }

  getExpandedNode() {
    this.clonedElements.forEach((element) => {
      if (element.children != undefined)
        element.children.forEach((childElement) => {
          if (this.clonedElements.find((el) => el.id == childElement.id) != undefined) {
            element.expanded = true;
          }
        });
    });
  }

  updatePercentage(node: any, value: any) {
    node.data = value;
    this.isEqualDistribution = false;
    this.updateDataDistribution(node);

    this.clonedElements.forEach((element) => {
      this.updateConfig.node = element;
      this.updateConfig.operation = 'update';
      this.data.event.emit(this.updateConfig);
    });

    this.validateTotalPercentage();
  }

  equalizePercentage(isEqualDistribution) {
    this.clonedElementsToSave = [];
    this.clonedElements.forEach((el) => {
      if (el.parent == undefined && this.clonedElementsToSave.find((node) => node.id == el.id) == undefined) {
        this.clonedElementsToSave.push(el);
      }
    });
    if (isEqualDistribution) {
      // this.clonedElements.map((element) => {
      //   if (element.parent == undefined) {
      //     const numberOfDigits = 2;
      //     element.data = (100 / this.clonedElementsToSave.length).toFixed(numberOfDigits).toString();
      //     element.displayLabel = '';
      //     element.displayLabel = `${element.label} ${element.data}% `;
      //   }
      // });
    } else {
      this.clonedElements.map((element) => {
        element.data = 0;
        element.displayLabel = element.label;
      });
    }

    // for (let i = 0; i < this.clonedElements.length; i++) {
    //   let k: number = 0;
    //   for (let j = 0; j < this.clonedElements.length; j++) {
    //     if (
    //       this.clonedElements[i].level == this.clonedElements[j].level &&
    //       this.clonedElements[j].level != 0 &&
    //       this.clonedElements[i].parent.id == this.clonedElements[j].parent.id
    //     ) {
    //       k++;
    //     }
    //   }
    //   this.clonedElements[i].brothers = k;
    //   k = 0;
    // }
    // for (let j = 0; j < this.clonedElements.length; j++) {
    //   if (this.clonedElements[j].level != 0) {
    //     this.clonedElements[j].data =
    //       this.clonedElements.find((el) => el.id == this.clonedElements[j].parent.id).data /
    //       this.clonedElements[j].brothers;
    //   }
    // }
    console.log(this.data);
    let selectedOrPartiallySelectedNodes: any[] = this.treeData.filter(
      (el) => el?.selectable == true || el?.partialSelected == true,
    );
    let parentPercentage = 100 / selectedOrPartiallySelectedNodes.length;
    this.treeData.forEach((el) => {
      this.addPerecentageToNodes(el, parentPercentage);
    });

    this.clonedElements.forEach((node) => {
      if (!isNil(node?.children) && node.children.length > 0) node = node.children[0].parent;

      this.updateConfig.node = node;
      this.updateConfig.operation = 'update';
      this.data.event.emit(this.updateConfig);
    });
    this.validTotalPercentage = true;
  }

  addPerecentageToNodes(node, percentage) {
    if (node?.selectable == true || node?.partialSelected == true) {
      node.data = percentage;
      let foundNode = this.clonedElements.find((selectedNode) => selectedNode.id === node.id);
      foundNode.data = percentage;

      if (!isNil(node?.children) && node.children.length != 0) {
        let selectedOrPartiallySelectedChilds: any[] = node.children.filter(
          (el) => el?.selectable == true || el?.partialSelected == true,
        );
        let childPercentage = percentage / selectedOrPartiallySelectedChilds.length;

        node.children.forEach((child) => {
          this.addPerecentageToNodes(child, childPercentage);
        });
      }
    }
  }

  validateTotalPercentage() {
    let k: number = 0;
    this.clonedElements.forEach((element) => {
      if (element.level == 0) {
        k += element.data;
      }
    });
    if (Math.round(k) == 100) {
      this.validTotalPercentage = true;
    } else {
      this.validTotalPercentage = false;
    }
    return this.validTotalPercentage;
  }

  saveDistribution() {
    if (this.validTotalPercentage) {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    }
  }

  closeWindow() {
    this.closeEvent.emit();
  }

  log(text: string) {
    console.log(text);
  }
}
