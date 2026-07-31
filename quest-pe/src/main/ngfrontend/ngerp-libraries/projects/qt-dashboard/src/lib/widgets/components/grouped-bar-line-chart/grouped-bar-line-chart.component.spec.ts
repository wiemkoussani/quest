import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { GroupedBarLineChartComponent } from './grouped-bar-line-chart.component';

describe('GroupedBarLineChartComponent', () => {
  let component: GroupedBarLineChartComponent;
  let fixture: ComponentFixture<GroupedBarLineChartComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
    declarations: [GroupedBarLineChartComponent],
    teardown: { destroyAfterEach: false }
})
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GroupedBarLineChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
