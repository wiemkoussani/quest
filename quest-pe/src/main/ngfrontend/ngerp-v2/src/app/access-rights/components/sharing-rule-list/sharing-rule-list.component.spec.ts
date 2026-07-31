import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SharingRuleListComponent } from './sharing-rule-list.component';

describe('SharingRuleListComponent', () => {
  let component: SharingRuleListComponent;
  let fixture: ComponentFixture<SharingRuleListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SharingRuleListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SharingRuleListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
