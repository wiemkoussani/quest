import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ExcelLikeMetricsEditOnlyComponent } from './excel-like-metrics-edit-only.component';

describe('ExcelLikeMetricsEditOnlyComponent', () => {
  let component: ExcelLikeMetricsEditOnlyComponent;
  let fixture: ComponentFixture<ExcelLikeMetricsEditOnlyComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ExcelLikeMetricsEditOnlyComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExcelLikeMetricsEditOnlyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
