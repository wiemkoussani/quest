import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditExternalAccountComponent } from './edit-external-account.component';

describe('EditExternalAccountComponent', () => {
  let component: EditExternalAccountComponent;
  let fixture: ComponentFixture<EditExternalAccountComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditExternalAccountComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(EditExternalAccountComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
