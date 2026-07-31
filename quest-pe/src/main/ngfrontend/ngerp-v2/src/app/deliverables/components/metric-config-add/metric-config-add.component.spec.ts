import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MetricConfigAddComponent } from './metric-config-add.component';

describe('MetricConfigAddComponent', () => {
  let component: MetricConfigAddComponent;
  let fixture: ComponentFixture<MetricConfigAddComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MetricConfigAddComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MetricConfigAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
