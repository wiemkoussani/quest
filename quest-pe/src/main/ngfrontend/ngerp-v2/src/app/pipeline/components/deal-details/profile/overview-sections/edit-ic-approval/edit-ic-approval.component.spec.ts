import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditIcApprovalComponent } from './edit-ic-approval.component';

describe('EditIcApprovalComponent', () => {
  let component: EditIcApprovalComponent;
  let fixture: ComponentFixture<EditIcApprovalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditIcApprovalComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditIcApprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
