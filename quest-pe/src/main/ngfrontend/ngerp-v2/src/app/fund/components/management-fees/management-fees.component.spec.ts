import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ManagementFeesComponent } from './management-fees.component';

describe('ManagementFeesComponent', () => {
  let component: ManagementFeesComponent;
  let fixture: ComponentFixture<ManagementFeesComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ManagementFeesComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManagementFeesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
