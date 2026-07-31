import { Component, OnInit, Input, EventEmitter, Output, ViewChild } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-dropdown-tree',
  templateUrl: './dropdown-tree.component.html',
  styleUrls: ['./dropdown-tree.component.css'],
})
export class DropdownTreeComponent implements OnInit {
  @Input() Data: any[];
  @Output() valueChange = new EventEmitter();
  @ViewChild('pannel', { static: true }) op: OverlayPanel;

  tree: any[] = [];
  selectedModels: any[] = [];
  show: boolean = false;
  filter: string = '';
  models: string[] = [];
  constructor() {}

  ngOnInit() {
    this.tree = this.Data;
  }

  onChange(event) {
    if (!(event.label == 8 || event.label == 46)) {
      return false;
    }
  }

  checkChildren(data) {
    data.map((child) => {
      child.selectable = true;
      if (this.selectedModels.indexOf(child.label) == -1) {
        this.selectedModels.push(child.id);
      }
      if (child.children != undefined) {
        this.checkChildren(child.children);
      }
    });
  }

  uncheckChildren(data) {
    data.map((child) => {
      child.selectable = false;
      this.selectedModels.splice(this.selectedModels.indexOf(child.id), 1);
      if (child.children != undefined) {
        this.uncheckChildren(child.children);
      }
    });
  }

  uncheckParent(parent) {
    if (parent.selectable) {
      parent.selectable = false;
      this.selectedModels.splice(this.selectedModels.indexOf(parent.id), 1);
    }
    if (parent.parent != undefined) {
      this.uncheckParent(parent.parent);
    }
  }

  checkParent(parent) {
    let allSelected: boolean = true;
    parent.children.map((child) => {
      if (child.selectable != true) {
        allSelected = false;
      }
    });
    if (allSelected) {
      parent.selectable = true;
      this.selectedModels.push(parent.id);
    }
    if (parent.parent != undefined) {
      this.checkParent(parent.parent);
    }
  }

  change(event, node) {
    if (event) {
      this.selectedModels.push(node.id);
      if (node.children != undefined) {
        this.checkChildren(node.children);
      }
      if (node.parent != undefined) {
        this.checkParent(node.parent);
      }
    } else {
      if (node.children != undefined) {
        this.uncheckChildren(node.children);
      }
      if (node.parent != undefined) {
        this.uncheckParent(node.parent);
      }
      this.selectedModels.map((country) => {
        if (country == node.label) {
          this.selectedModels.splice(this.selectedModels.indexOf(country), 1);
        }
      });
      node.data = '';
    }
    this.models = [...this.selectedModels];
    this.valueChange.emit(this.selectedModels);
  }
  search() {
    this.initTree(this.tree);
    if (this.filter.length != 0) {
      this.tree.map((node) => {
        let aux: boolean = false;
        aux = this.searchChildren(node);
        if (!aux) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          node.expanded = true;
        }
      });
    } else {
      this.initTree(this.tree);
    }
  }

  searchChildren(node: TreeNode): boolean {
    let aux: boolean = false;
    if (!aux && node.label.toLowerCase().includes(this.filter.toLowerCase())) {
      node.styleClass = '';
      node.expanded = false;
      aux = true;
    } else {
      if (node.children == undefined) {
        if (!node.label.toLowerCase().includes(this.filter.toLowerCase())) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          aux = true;
        }
      } else {
        let bool: boolean = false;
        node.children.map((child) => {
          aux = this.searchChildren(child);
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

  removeChip(event) {
    let node: TreeNode = this.getNodeFromTree(event.value);
    this.unselectNode(event.value, this.tree);
    if (node != null && node.children != undefined) {
      this.uncheckChildren(node.children);
    }
    if (node != null && node.parent != undefined) {
      this.uncheckParent(node.parent);
    }
    this.selectedModels.splice(this.selectedModels.indexOf(event.value), 1);
    this.models = [...this.selectedModels];
    this.valueChange.emit(this.models);
  }

  unselectNode(name: string, tree: TreeNode[]) {
    tree.map((node) => {
      if (node.label == name) {
        node.selectable = false;
      }
      if (node.children != undefined) {
        this.unselectNode(name, node.children);
      }
    });

    //this.valueChange.emit(this.selectedModels);
  }

  getNodeFromTree(name): TreeNode {
    let res: TreeNode = null;
    this.tree.map((parent) => {
      if (parent.label == name) {
        res = parent;
      }
      if (parent.children != undefined && res == null) {
        let childNode: TreeNode = this.getChilNodeFromTree(parent.children, name);
        if (childNode != null) {
          res = childNode;
        }
      }
    });
    return res;
  }

  getChilNodeFromTree(data, name): TreeNode {
    let res: TreeNode = null;
    data.map((chld) => {
      if (chld.label == name) {
        res = chld;
      }
      if (res == null && chld.children != undefined) {
        let ch: TreeNode = this.getChilNodeFromTree(chld.children, name);
        if (ch != null) {
          res = ch;
        }
      }
    });
    return res;
  }
}
