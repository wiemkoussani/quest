import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricRulesListComponent } from './metric-rules-list.component';

describe('MetricRulesListComponent', () => {
  let component: MetricRulesListComponent;
  let fixture: ComponentFixture<MetricRulesListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricRulesListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricRulesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
