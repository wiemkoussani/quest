import { Component, OnInit, Input, Output, EventEmitter, ViewChild } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-custom-tree',
  templateUrl: './custom-tree.component.html',
  styleUrls: ['./custom-tree.component.css'],
})
export class CustomTreeComponent implements OnInit {
  @Input() countryDatas: any[];
  @Input() withInput: boolean;
  @Input() type: string;
  @Input() treeData: any[];

  @Output() valueChange = new EventEmitter();
  @Output() _updateSelectedElements = new EventEmitter<any>();
  selectedFiles: TreeNode[];
  countries: string[] = [];
  show: boolean = false;
  filter: string = '';
  searchArray: any[] = [];
  suggestedElements: any[] = [];
  selectedElements: any[] = [];
  touched: boolean = false;

  constructor() {}

  ngOnInit() {
    this.selectedFiles = this.selectedFiles;
    this.countryDatas = this.countryDatas;
  }

  searchElement(event) {
    this.suggestedElements = this.searchArray.filter((elt) => elt.label.toLowerCase().includes(event.query));
  }

  updateSelectedElements(event: any, node: any, tree: any) {
    if (event) {
      if (tree.toLowerCase() == 'auto complete') {
        this.selectNode(node.id, this.treeData);
      } else {
        node.displayLabel = node.label;
        this.selectedElements.push({ ...node });
      }
    } else {
      let index: number = this.selectedElements.findIndex((element) => element.id == node.id);
      if (index !== -1) {
        this.selectedElements.splice(index, 1);
        node.data = '';
      }
    }
    this._updateSelectedElements.emit(this.selectedElements);
  }

  removeChip(event) {
    this.unselectNode(event.id, this.treeData);
    this._updateSelectedElements.emit(this.selectedElements);
  }

  unselectNode(nodeId: number, tree: any[]) {
    tree.map((node) => {
      if (node.id == nodeId) {
        node.selectable = false;
        if (this.withInput) node.data = '';
      } else if (node.children != undefined) {
        this.unselectNode(nodeId, node.children);
      }
    });
  }

  change(event, node) {
    if (event) {
      this.countries.push(node);
    } else {
      if (this.countries.includes(node)) {
        this.countries.splice(this.countries.indexOf(node), 1);
      }
      node.data = '';
    }
    this.valueChange.emit(this.countries);
  }

  search() {
    if (this.filter.length != 0) {
      this.countryDatas.map((node) => {
        let aux: boolean = false;
        aux = this.searchChildren(node, this.filter);
        if (!aux) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          node.expanded = true;
        }
      });
    } else {
      this.initTree(this.countryDatas);
    }
  }

  searchChildren(node: TreeNode, word: string): boolean {
    let aux: boolean = false;
    if (!aux && node.label.toLowerCase().includes(word.toLowerCase())) {
      node.styleClass = '';
      node.expanded = false;
      aux = true;
    } else {
      if (node.children == undefined) {
        if (!node.label.toLowerCase().includes(word.toLowerCase())) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          aux = true;
        }
      } else {
        let bool: boolean = false;
        node.children.map((child) => {
          aux = this.searchChildren(child, word);
          if (aux) {
            bool = true;
          }
        });
        if (!bool) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          node.expanded = true;
          aux = true;
        }
      }
    }
    return aux;
  }

  initTree(tree: TreeNode[]) {
    tree.map((node) => {
      node.styleClass = '';
      if (node.children != undefined) {
        node.expanded = false;
        this.initTree(node.children);
      }
    });
  }

  // removeChip(event) {
  //   this.unselectNode(event.label, this.countryDatas);
  // }

  // unselectNode(name: string, tree: TreeNode[]) {
  //   tree.map(node => {
  //     if (node.label == name) {
  //       node.selectable = false;
  //     }
  //     if (node.children != undefined) {
  //       this.unselectNode(name, node.children);
  //     }
  //   });
  //   this.valueChange.emit(this.countries);
  // }

  selectNode(name: string, tree: TreeNode[]) {
    tree.map((node) => {
      if (node.label == name) {
        node.selectable = true;
      }
      if (node.children != undefined) {
        this.selectNode(name, node.children);
      }
    });
    this.valueChange.emit(this.countries);
  }

  addwithPerc(node: TreeNode) {
    this.countries
      .filter((count) => count.includes(node.label))
      .map((country) => {
        this.countries.splice(this.countries.indexOf(country), 1);
        if (node.data.length != 0) {
          country = `${node.label} ${node.data}%`;
        } else {
          country = node.label;
        }
        this.countries.push(country);
      });
    this.valueChange.emit(this.countries);
  }

  showPannel(event, overlaypanel: OverlayPanel) {
    this.show = !this.show;
    overlaypanel.toggle(event, 'chip');
  }
}
