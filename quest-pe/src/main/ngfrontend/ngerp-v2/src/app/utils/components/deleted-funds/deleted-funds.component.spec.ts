import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedFundsComponent } from './deleted-funds.component';

describe('DeletedFundsComponent', () => {
  let component: DeletedFundsComponent;
  let fixture: ComponentFixture<DeletedFundsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedFundsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedFundsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
