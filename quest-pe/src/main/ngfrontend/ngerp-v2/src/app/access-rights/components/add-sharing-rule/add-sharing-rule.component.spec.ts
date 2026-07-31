import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddSharingRuleComponent } from './add-sharing-rule.component';

describe('AddSharingRuleComponent', () => {
  let component: AddSharingRuleComponent;
  let fixture: ComponentFixture<AddSharingRuleComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddSharingRuleComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddSharingRuleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
