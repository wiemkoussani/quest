import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricExcelLikeComponent } from './metric-excel-like.component';

describe('MetricExcelLikeComponent', () => {
  let component: MetricExcelLikeComponent;
  let fixture: ComponentFixture<MetricExcelLikeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricExcelLikeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricExcelLikeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
