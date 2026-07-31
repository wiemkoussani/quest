import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { OperationByRoleComponent } from './operation-by-role.component';

describe('OperationByRoleComponent', () => {
  let component: OperationByRoleComponent;
  let fixture: ComponentFixture<OperationByRoleComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [OperationByRoleComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OperationByRoleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
