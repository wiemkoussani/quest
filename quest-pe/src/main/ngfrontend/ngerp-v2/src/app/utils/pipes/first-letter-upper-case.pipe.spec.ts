import { FirstLetterUppercasePipe } from './first-letter-upper-case.pipe';

describe('FisrtLetterUpperCasePipe', () => {
  it('create an instance', () => {
    const pipe = new FirstLetterUppercasePipe();

    expect(pipe).to.exist;
  });
});
