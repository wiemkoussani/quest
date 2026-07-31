import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricTagComponent } from './metric-tag.component';

describe('MetricTagComponent', () => {
  let component: MetricTagComponent;
  let fixture: ComponentFixture<MetricTagComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricTagComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricTagComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
