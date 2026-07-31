import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { OperationAccessDetailsComponent } from './operation-access-details.component';

describe('OperationAccessDetailsComponent', () => {
  let component: OperationAccessDetailsComponent;
  let fixture: ComponentFixture<OperationAccessDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [OperationAccessDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OperationAccessDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
