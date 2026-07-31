import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WhitelistManagementComponent } from './whitelist-management.component';

describe('WhitelistManagementComponent', () => {
  let component: WhitelistManagementComponent;
  let fixture: ComponentFixture<WhitelistManagementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WhitelistManagementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WhitelistManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
