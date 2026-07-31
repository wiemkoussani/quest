import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { IncidentsOptionsComponent } from './incidents-options.component';

describe('IncidentsOptionsComponent', () => {
  let component: IncidentsOptionsComponent;
  let fixture: ComponentFixture<IncidentsOptionsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [IncidentsOptionsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(IncidentsOptionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
