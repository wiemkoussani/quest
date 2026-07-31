import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealStakeholderComponent } from './deal-stakeholder.component';

describe('DealStakeholderComponent', () => {
  let component: DealStakeholderComponent;
  let fixture: ComponentFixture<DealStakeholderComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealStakeholderComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealStakeholderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
