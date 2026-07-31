import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ActionsStepsDialogComponent } from './actions-steps-dialog.component';

describe('ActionsStepsDialogComponent', () => {
  let component: ActionsStepsDialogComponent;
  let fixture: ComponentFixture<ActionsStepsDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ActionsStepsDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ActionsStepsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
