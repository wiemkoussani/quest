import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedInvestorsComponent } from './deleted-investors.component';

describe('DeletedInvestorsComponent', () => {
  let component: DeletedInvestorsComponent;
  let fixture: ComponentFixture<DeletedInvestorsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedInvestorsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedInvestorsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
