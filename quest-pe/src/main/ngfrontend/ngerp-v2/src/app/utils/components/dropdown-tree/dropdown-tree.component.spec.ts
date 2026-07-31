import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DropdownTreeComponent } from './dropdown-tree.component';

describe('DropdownTreeComponent', () => {
  let component: DropdownTreeComponent;
  let fixture: ComponentFixture<DropdownTreeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DropdownTreeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DropdownTreeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
