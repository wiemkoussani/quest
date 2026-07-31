import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { VisitHistoryOptionsComponent } from './visit-history-options.component';

describe('VisitHistoryOptionsComponent', () => {
  let component: VisitHistoryOptionsComponent;
  let fixture: ComponentFixture<VisitHistoryOptionsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [VisitHistoryOptionsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitHistoryOptionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
