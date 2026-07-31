import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricGlobalConfigComponent } from './metric-global-config.component';

describe('MetricGlobalConfigComponent', () => {
  let component: MetricGlobalConfigComponent;
  let fixture: ComponentFixture<MetricGlobalConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricGlobalConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricGlobalConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
