package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryParticipationTree {

  private HashMap<LocationDto, ReportingDistributionDto> countryParticipationTreeMap;
  private double totalInvestedAmount;

  public CountryParticipationTree() {
    countryParticipationTreeMap = new HashMap<>();
  }

  public CountryParticipationTree(HashMap<LocationDto, ReportingDistributionDto> tree,
      double amount) {
    countryParticipationTreeMap = tree;
    totalInvestedAmount = amount;
  }

  public void insertNodeInTree(LocationDto key, ReportingDistributionDto value) {
    ReportingDistributionDto node;
    LocationDto ancestor = key.rootParent();
    Deque<LocationDto> locationAncestorsDeque = key.ancestorsDeque();
    ReportingDistributionDto distributionValue = null;
    if (!this.countryParticipationTreeMap.containsKey(ancestor)) {
      distributionValue = new ReportingDistributionDto(ancestor.getName(), value.getAmount());
      this.countryParticipationTreeMap.put(ancestor, distributionValue);
    }
    if (distributionValue == null) {
      distributionValue = this.countryParticipationTreeMap.get(ancestor);
      distributionValue.addToAmount(value.getAmount());
    }
    //if(sectorAncestorsDeque.size()==1)
    //distributionValue.addToAmount(value.getAmount());

    //remove sector level from deque
    LocationDto dequeHead = locationAncestorsDeque.removeFirst();
    while (dequeHead != null && !locationAncestorsDeque.isEmpty()) {
      dequeHead = locationAncestorsDeque.removeFirst();
      if (distributionValue.containsInNodes(dequeHead.getName())) {
        node = distributionValue.findNode(dequeHead.getName());
        node.addToAmount(value.getAmount());
      } else {
        node = new ReportingDistributionDto(dequeHead.getName(), value.getAmount());
        distributionValue.addToNodes(node);
      }
      distributionValue = node;
    }

  }

  public void calculateAndSetTotalInvested() {
    double totalInvested = 0;
    for (Map.Entry<LocationDto, ReportingDistributionDto> entry : this.countryParticipationTreeMap.entrySet()) {
      totalInvested += entry.getValue().getAmount();
    }
    this.totalInvestedAmount = totalInvested;
  }

  public void calculateSectorTreePercentages() {
    ReportingDistributionDto percentageObj = null;
    double totalInvested = this.totalInvestedAmount;
    for (Map.Entry<LocationDto, ReportingDistributionDto> entry : this.countryParticipationTreeMap.entrySet()) {
      percentageObj = entry.getValue();
      percentageObj.setPercentage(
          (Double.valueOf(totalInvested).equals(0.0)) ? 0
              : (float) (percentageObj.getAmount() / totalInvested));

      if (!percentageObj.getNodes().isEmpty()) {
        for (ReportingDistributionDto subRegion : percentageObj.getNodes()) {
          subRegion.setPercentage((Double.valueOf(percentageObj.getAmount()).equals(0.0)) ? 0
              : (float) (subRegion.getAmount() / percentageObj.getAmount()));
          for (ReportingDistributionDto country : subRegion.getNodes()) {
            country.setPercentage((Double.valueOf(subRegion.getAmount()).equals(0.0)) ? 0
                : (float) (country.getAmount() / subRegion.getAmount()));
          }
        }
      }
    }
  }

}
