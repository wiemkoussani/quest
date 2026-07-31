import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { GovernanceMeetingsDialogComponent } from './governance-meetings-dialog.component';

describe('GovernanceMeetingsDialogComponent', () => {
  let component: GovernanceMeetingsDialogComponent;
  let fixture: ComponentFixture<GovernanceMeetingsDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [GovernanceMeetingsDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GovernanceMeetingsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
