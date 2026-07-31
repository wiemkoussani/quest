import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricRulesComponent } from './metric-rules.component';

describe('MetricRulesComponent', () => {
  let component: MetricRulesComponent;
  let fixture: ComponentFixture<MetricRulesComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricRulesComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricRulesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
