package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.comparator.MetricComparatorBlocDto;
import com.africinvest.erp.dto.comparator.MetricComparatorConfigurationDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.deliverable.*;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.IMetricsComparatorConfigurationService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MetricsComparatorConfigurationServiceImpl implements IMetricsComparatorConfigurationService {

  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;
  private final MetricComparatorConfigurationRepository metricComparatorConfigurationRepository;
  private final ComparatorChartPointRepository comparatorChartPointRepository;
  private final MetricComparatorChartConfigurationRepository metricComparatorChartConfigurationRepository;
  private final MetricComparatorIndicatorBlocRepository metricComparatorIndicatorBlocRepository;
  private final MetricComparatorBlocRepository metricComparatorBlocRepository;
  private final MetricComparatorOperationBlocRepository metricComparatorOperationBlocRepository;
  private final ParameterRepository parameterRepository;
  private final CompanyMapper companyMapper;

  @Override
  @Transactional
  public MetricComparatorConfigurationDto saveComparatorConfiguration(
      MetricComparatorConfigurationDto comparatorConfiguration) {

    MetricComparatorConfiguration comparatorConfig = metricTemplateInstanceMapper
        .metricComparatorConfigurationDtoToMetricComparatorConfiguration(comparatorConfiguration);
    MetricComparatorConfiguration comparatorDom = metricComparatorConfigurationRepository.save(
        comparatorConfig);

    comparatorDom.setCompanies(
        comparatorConfiguration.getCompanies().stream().map(companyMapper::companyNameDtoToCompany).collect(Collectors.toList()));

    comparatorDom.setFilteredCompanies(
        comparatorConfiguration.getFilteredCompanies().stream().map(companyMapper::companyNameDtoToCompany).collect(Collectors.toList()));

    comparatorDom.setCountries(comparatorConfiguration.getCountries().stream().map(Location::new).collect(Collectors.toList()));

    comparatorDom.setSectorsGICS(comparatorConfiguration.getSectorsGICS().stream().map(GICS::new).collect(Collectors.toList()));

    comparatorDom.setFunds(
        comparatorConfiguration.getFunds().stream().map(AfricinvestEntityDto::getId).map(Fund::new).collect(Collectors.toList()));

    if (comparatorConfiguration.getChartConfiguration() != null) {
      MetricComparatorChartConfiguration chartConfiguration = getMetricComparatorChartConfiguration(
          comparatorConfiguration);
      comparatorDom.setChartConfiguration(metricComparatorChartConfigurationRepository.save(chartConfiguration));
    }

    comparatorDom.getBlocs().clear();

    List<MetricComparatorBloc> metricComparatorBlocs = getMetricComparatorBlocs(comparatorConfiguration);
    comparatorDom.setBlocs(metricComparatorBlocs);
    comparatorDom = metricComparatorConfigurationRepository.save(comparatorDom);
    return metricTemplateInstanceMapper.
        metricComparatorConfigurationToMetricComparatorConfigurationDto(comparatorDom);
  }

  public List<MetricComparatorBloc> getMetricComparatorBlocs(MetricComparatorConfigurationDto comparatorConfiguration) {
    Iterator<MetricComparatorBlocDto> blocs = comparatorConfiguration.getBlocs().iterator();
    MetricComparatorBlocDto currentblocDto;
    MetricComparatorBloc currentbloc;
    List<MetricComparatorBloc> metricComparatorBlocs = new ArrayList<>();
    while (blocs.hasNext()) {
      currentblocDto = blocs.next();
      currentbloc = new MetricComparatorBloc();
      if (currentblocDto.getIndicatorBloc() != null) {
        MetricComparatorIndicatorBloc indicatorBloc = metricComparatorIndicatorBlocRepository
            .save(
                metricTemplateInstanceMapper.comparatorIndicatorBlocDtoToMetricComparatorIndicatorBloc(
                    currentblocDto.getIndicatorBloc()));
        currentbloc.setIndicatorBloc(indicatorBloc);
        currentbloc.setOperationBloc(null);
        currentbloc = metricComparatorBlocRepository.save(currentbloc);
        metricComparatorBlocs.add(currentbloc);
      } else {
        MetricComparatorOperationBloc operationbloc = new MetricComparatorOperationBloc();
        if (currentblocDto.getOperationBloc().getFirstBloc() != null) {
          MetricComparatorIndicatorBloc firstBlocDom = metricComparatorIndicatorBlocRepository
              .save(
                  metricTemplateInstanceMapper.comparatorIndicatorBlocDtoToMetricComparatorIndicatorBloc(
                      currentblocDto.getOperationBloc().getFirstBloc()));
          operationbloc.setFirstBloc(firstBlocDom);
        }
        if (currentblocDto.getOperationBloc().getFirstBloc() != null) {
          MetricComparatorIndicatorBloc secondBlocDom = metricComparatorIndicatorBlocRepository
              .save(
                  metricTemplateInstanceMapper.comparatorIndicatorBlocDtoToMetricComparatorIndicatorBloc(
                      currentblocDto.getOperationBloc().getSecondBloc()));
          operationbloc.setSecondBloc(secondBlocDom);
        }
        if (currentblocDto.getOperationBloc().getOperation() != null) {
          operationbloc.setOperation(currentblocDto.getOperationBloc().getOperation());
        }
        operationbloc = metricComparatorOperationBlocRepository.save(operationbloc);
        currentbloc.setOperationBloc(operationbloc);
        currentbloc = metricComparatorBlocRepository.save(currentbloc);
        metricComparatorBlocs.add(currentbloc);
      }
    }
    return metricComparatorBlocs;
  }

  public MetricComparatorChartConfiguration getMetricComparatorChartConfiguration(
      MetricComparatorConfigurationDto comparatorConfiguration) {
    MetricComparatorChartConfiguration chartConfiguration = new MetricComparatorChartConfiguration();
    if (comparatorConfiguration.getChartConfiguration().getXTitle() != null) {
      chartConfiguration.setXTitle(comparatorConfiguration.getChartConfiguration().getXTitle());
    }
    if (comparatorConfiguration.getChartConfiguration().getYTitle() != null) {
      chartConfiguration.setYTitle(comparatorConfiguration.getChartConfiguration().getYTitle());
    }
    chartConfiguration.getChartPoints().clear();
    if (!comparatorConfiguration.getChartConfiguration().getXValues().isEmpty()) {
      for (int i = 0; i < comparatorConfiguration.getChartConfiguration().getXValues().size();
          i++) {
        ComparatorChartPoint point = new ComparatorChartPoint();
        point.setX(comparatorConfiguration.getChartConfiguration().getXValues().get(i));
        point.setY(comparatorConfiguration.getChartConfiguration().getYValues().get(i));
        point.setName(comparatorConfiguration.getChartConfiguration().getPointNames().get(i));
        point = comparatorChartPointRepository.save(point);
        chartConfiguration.getChartPoints().add(point);
      }
    }
    return chartConfiguration;
  }

  @Override
  public List<MetricComparatorConfigurationDto> getConfigurationByMetricCategory(String category) {
    List<MetricComparatorConfigurationDto> configurationDtos = new ArrayList<>();
    Parameter metricCategory = parameterRepository
        .findParameterByValueAndTypeAndActiveTrue(category, ParameterTypeEnum.METRIC_CATEGORY)
        .get(0);
    List<MetricComparatorConfiguration> configs = metricComparatorConfigurationRepository
        .findAllByCategory(metricCategory);
    for (MetricComparatorConfiguration config : configs) {
      configurationDtos.add(
          metricTemplateInstanceMapper.metricComparatorConfigurationToMetricComparatorConfigurationDto(
              config));
    }
    return configurationDtos;
  }
}
