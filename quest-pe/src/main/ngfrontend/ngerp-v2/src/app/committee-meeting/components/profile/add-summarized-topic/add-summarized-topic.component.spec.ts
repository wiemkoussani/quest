import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AddSummarizedTopicComponent } from './add-summarized-topic.component';

describe('AddSummarizedTopicComponent', () => {
  let component: AddSummarizedTopicComponent;
  let fixture: ComponentFixture<AddSummarizedTopicComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [AddSummarizedTopicComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddSummarizedTopicComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
