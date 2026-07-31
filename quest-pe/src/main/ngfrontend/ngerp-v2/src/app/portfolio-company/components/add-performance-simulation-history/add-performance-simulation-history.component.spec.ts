import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddPerformanceSimulationHistoryComponent } from './add-performance-simulation-history.component';

describe('AddPerformanceSimulationHistoryComponent', () => {
  let component: AddPerformanceSimulationHistoryComponent;
  let fixture: ComponentFixture<AddPerformanceSimulationHistoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddPerformanceSimulationHistoryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddPerformanceSimulationHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
