import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { RoleAddEditComponent } from './role-add-edit.component';

describe('RoleAddEditComponent', () => {
  let component: RoleAddEditComponent;
  let fixture: ComponentFixture<RoleAddEditComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [RoleAddEditComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleAddEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
