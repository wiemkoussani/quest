import { Directive, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { Subject } from 'rxjs';
import { isNil } from 'lodash';
import { DailyTimeSheet } from '../models/daily-time-sheet';
import { Util } from 'window-lib';

@Directive({
  selector: '[total]',
  exportAs: 'total',
})
export class TotalDirective implements OnInit {
  @Input() totalOf: number;
  @Input() dailyTimeSheet: DailyTimeSheet;
  @Input() categories: any;
  @Input() cellDataChanged: Subject<any>;
  @Input() dailyTimeSheetList: any[];
  @Input() monthlyTimeSheet: any;
  @Input() annualTimeSheet: any;
  @Input() header: any;
  oldMonthlyTimeSheet: any;
  subTotal = 0;
  total = 0;

  constructor() {}

  ngOnInit(): void {
    this.categories.map((node) => {
      this.calculateTotal(node);
      this.getNode(node);
    });
    this.cellDataChanged.asObservable().subscribe((id) => {
      this.subTotal = 0;
      this.total = 0;
      this.updateMonthlyTimeSheet(id);
      this.updateAnnualTimeSheet(id);
      this.categories.map((node) => {
        this.calculateTotal(node);
        this.getNode(node);
      });
    });
  }

  haveSubCategories(node: any): boolean {
    return !isNil(node.subCategories) && node.subCategories.length != 0;
  }

  getNode(node: any) {
    if (!isNil(this.totalOf)) {
      if (node.id == this.totalOf) {
        let model = this.dailyTimeSheet.workLoadDistribution.find((wd) => wd.category.id == this.totalOf);
        model.volume = 0;
        this.calculateSubTotal(node, model);
      } else if (this.haveSubCategories(node)) {
        node.subCategories.map((subNode) => this.getNode(subNode));
      }
    }
  }

  calculateSubTotal(node, model) {
    if (this.haveSubCategories(node))
      node.subCategories.map((subNode) => {
        if (this.haveSubCategories(subNode)) {
          subNode.subCategories.map((sn) => this.calculateSubTotal(sn, model));
        } else {
          model.volume += this.getValue(subNode.id);
          model.volume = Math.round(model.volume * 100) / 100;
        }
      });
    else model.volume += this.getValue(node.label);
    model.volume = Math.round(model.volume * 100) / 100;
  }

  calculateTotal(node) {
    if (this.haveSubCategories(node)) node.subCategories.map((subNode) => this.calculateTotal(subNode));
    else this.total += this.getValue(node.id);
    this.total = Math.round(this.total * 100) / 100;
    this.dailyTimeSheet.total = this.total;
  }

  getValue(id: number): number {
    let index = this.dailyTimeSheet.workLoadDistribution.findIndex((wl) => wl.category.id == id);
    if (index != -1) return this.dailyTimeSheet.workLoadDistribution[index].volume;
    return 0;
  }

  updateMonthlyTimeSheet(id) {
    this.oldMonthlyTimeSheet = Util.copy(this.monthlyTimeSheet);
    let categoryVolume: number = 0;
    if (!isNil(this.dailyTimeSheetList)) {
      this.dailyTimeSheetList.map((dts) => {
        categoryVolume += dts.workLoadDistribution.find((wl) => wl.category.id == id).volume;
        categoryVolume = Math.round(categoryVolume * 100) / 100;
      });
    }
    if (!isNil(this.monthlyTimeSheet)) {
      this.monthlyTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume = categoryVolume;
    }
  }

  updateAnnualTimeSheet(id) {
    let categoryDiff: number = 0;
    if (!isNil(this.monthlyTimeSheet) && !isNil(this.oldMonthlyTimeSheet)) {
      categoryDiff =
        this.monthlyTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume -
        this.oldMonthlyTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume;
    }
    if (!isNil(this.annualTimeSheet)) {
      this.annualTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume += categoryDiff;
      this.annualTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume =
        Math.round(this.annualTimeSheet.workLoadDistribution.find((wl) => wl.category.id == id).volume * 100) / 100;
    }
  }
}
