import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { Review } from '../../models/review';

@Component({
  selector: 'app-review-details',
  templateUrl: './review-details.component.html',
  styleUrls: ['./review-details.component.css'],
})
export class ReviewDetailsComponent extends Window implements OnInit {
  isSaveClicked: boolean = false;
  review: Review = { description: '', date: null };
  reviewsList: Review[] = [{ description: '', date: new Date() }];
  multipleReview: false;
  constructor() {
    super();
  }

  ngOnInit() {
    if (
      this.data !== null &&
      this.data !== undefined &&
      this.data.multipleReview !== null &&
      this.data.multipleReview !== undefined
    )
      this.multipleReview = this.data.multipleReview;
  }

  cancel() {
    this.closeEvent.emit();
  }

  save(invalid: boolean) {
    this.isSaveClicked = true;
    if (invalid) {
      return;
    }
    this.dataChangeEvent.emit(this.review);
    this.closeEvent.emit();
  }
  saveList() {
    this.isSaveClicked = true;
    this.dataChangeEvent.emit(this.reviewsList);
    this.closeEvent.emit();
  }
  addSection() {
    this.reviewsList.push({ description: '', date: new Date() });
  }

  deleteSection(index: number) {
    if (this.reviewsList.length > 1) {
      this.reviewsList.splice(index, 1);
    } else if (this.reviewsList.length == 1) this.reviewsList = [{ description: '', date: new Date() }];
  }
}
