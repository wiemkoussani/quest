export class ExternalCalendar {
  id: number;
  name: string;
  apiId: string;
  provider: string;
  specificCalendarName: string;
  description: string;
  thirdPartyConfiguration: any;

  static convertToExternalCalendar(data: any): ExternalCalendar {
    let externalCalendar = new ExternalCalendar();

    externalCalendar.name = data?.name;
    externalCalendar.apiId = data?.id;
    externalCalendar.provider = data?.provider;
    externalCalendar.specificCalendarName = data?.specificCalendarName;
    externalCalendar.thirdPartyConfiguration = data?.specificCalendarName;
    return externalCalendar;
  }

  static toExternalCalendar(
    name: string,
    provider: string,
    specificCalendarName: string,
    description: string,
    // thirdPartyConfiguration: any,
    apiId: string,
  ): ExternalCalendar {
    let externalCalendar = new ExternalCalendar();

    externalCalendar.name = name;
    externalCalendar.provider = provider;
    externalCalendar.specificCalendarName = specificCalendarName;
    externalCalendar.description = description;
    // externalCalendar.thirdPartyConfiguration = thirdPartyConfiguration
    externalCalendar.apiId = apiId;
    return externalCalendar;
  }
}
