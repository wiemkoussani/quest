export class ESGActionPlansFilter {
  id: number;
  companies: number[] = [];
  startDate: string;
  endDate: string;

  constructor() {
    this.startDate = formatDate(new Date(new Date().getFullYear(), 0, 1));
    this.endDate = formatDate(new Date(new Date().getFullYear(), 12, 0));
  }
}

function formatDate(date) {
  let d = date,
    month = `${d.getMonth() + 1}`,
    day = `${d.getDate()}`,
    year = d.getFullYear();

  if (month.length < 2) month = `0${month}`;
  if (day.length < 2) day = `0${day}`;

  return [day, month, year].join('/');
}
