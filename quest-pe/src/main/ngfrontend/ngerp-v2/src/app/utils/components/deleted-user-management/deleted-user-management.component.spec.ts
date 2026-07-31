import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedUserManagementComponent } from './deleted-user-management.component';

describe('DeletedUserManagementComponent', () => {
  let component: DeletedUserManagementComponent;
  let fixture: ComponentFixture<DeletedUserManagementComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedUserManagementComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedUserManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
