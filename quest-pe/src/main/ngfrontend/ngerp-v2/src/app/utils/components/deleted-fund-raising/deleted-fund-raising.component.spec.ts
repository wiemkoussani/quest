import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedFundRaisingComponent } from './deleted-fund-raising.component';

describe('DeletedFundRaisingComponent', () => {
  let component: DeletedFundRaisingComponent;
  let fixture: ComponentFixture<DeletedFundRaisingComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedFundRaisingComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedFundRaisingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
