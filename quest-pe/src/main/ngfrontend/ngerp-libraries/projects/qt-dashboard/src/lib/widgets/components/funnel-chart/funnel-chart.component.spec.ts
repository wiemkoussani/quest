import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FunnelChartComponent } from './funnel-chart.component';

describe('FunnelChartComponent', () => {
  let component: FunnelChartComponent;
  let fixture: ComponentFixture<FunnelChartComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
    declarations: [FunnelChartComponent],
    teardown: { destroyAfterEach: false }
})
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FunnelChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
