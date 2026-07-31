import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddHeldHistoryComponent } from './add-held-history.component';

describe('AddHeldHistoryComponent', () => {
  let component: AddHeldHistoryComponent;
  let fixture: ComponentFixture<AddHeldHistoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddHeldHistoryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddHeldHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
