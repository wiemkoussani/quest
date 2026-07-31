import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddFromCalculatedMetricComponent } from './add-from-calculated-metric.component';

describe('AddFromCalculatedMetricComponent', () => {
  let component: AddFromCalculatedMetricComponent;
  let fixture: ComponentFixture<AddFromCalculatedMetricComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddFromCalculatedMetricComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddFromCalculatedMetricComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
