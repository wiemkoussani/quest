import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ExitOutlookComponent } from './exit-outlook.component';

describe('ExitOutlookComponent', () => {
  let component: ExitOutlookComponent;
  let fixture: ComponentFixture<ExitOutlookComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ExitOutlookComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExitOutlookComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
