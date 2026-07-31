import { MetricsMonitoringModule } from './metrics-monitoring.module';

describe('MetricsMonitoringModule', () => {
  let metricsMonitoringModule: MetricsMonitoringModule;

  beforeEach(() => {
    metricsMonitoringModule = new MetricsMonitoringModule();
  });

  it('should create an instance', () => {
    expect(metricsMonitoringModule).to.exist;
  });
});
