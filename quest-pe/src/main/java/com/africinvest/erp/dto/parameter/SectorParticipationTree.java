package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SectorParticipationTree {

  private HashMap<GICSDto, ReportingDistributionDto> sectorParticipationTreeMap;
  private double totalInvestedAmount;

  public SectorParticipationTree() {
    sectorParticipationTreeMap = new HashMap<>();
  }

  public SectorParticipationTree(HashMap<GICSDto, ReportingDistributionDto> tree, double amount) {
    sectorParticipationTreeMap = tree;
    totalInvestedAmount = amount;
  }

  public HashMap<GICSDto, ReportingDistributionDto> getSectorParticipationTreeMap() {
    return sectorParticipationTreeMap;
  }

  public void setSectorParticipationTreeMap(
      HashMap<GICSDto, ReportingDistributionDto> sectorParticipationTreeMap) {
    this.sectorParticipationTreeMap = sectorParticipationTreeMap;
  }

  public double getTotalInvestedAmount() {
    return totalInvestedAmount;
  }

  public void setTotalInvestedAmount(double totalInvestedAmount) {
    this.totalInvestedAmount = totalInvestedAmount;
  }

  public void insertNodeInTree(GICSDto key, ReportingDistributionDto value) {
    ReportingDistributionDto node;
    GICSDto ancestor = key.rootParent();
    Deque<GICSDto> sectorAncestorsDeque = key.ancestorsDeque();
    ReportingDistributionDto distributionValue = null;
    if (!this.sectorParticipationTreeMap.containsKey(ancestor)) {
      distributionValue = new ReportingDistributionDto(ancestor.getName(), value.getAmount());
      this.sectorParticipationTreeMap.put(ancestor, distributionValue);
    }
    if (distributionValue == null) {
      distributionValue = this.sectorParticipationTreeMap.get(ancestor);
      distributionValue.addToAmount(value.getAmount());
    }
    //if(sectorAncestorsDeque.size()==1)
    //distributionValue.addToAmount(value.getAmount());

    //remove sector level from deque
    GICSDto dequeHead = sectorAncestorsDeque.removeFirst();
    while (dequeHead != null && !sectorAncestorsDeque.isEmpty()) {
      dequeHead = sectorAncestorsDeque.removeFirst();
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
    for (Map.Entry<GICSDto, ReportingDistributionDto> entry : this.sectorParticipationTreeMap.entrySet()) {
      totalInvested += entry.getValue().getAmount();
    }
    this.totalInvestedAmount = totalInvested;
  }

  public void calculateSectorTreePercentages() {
    HashMap<GICSDto, ReportingDistributionDto> totalInvestmentsBySector = new HashMap<>();
    ReportingDistributionDto percentageObj = null;
    GICSDto gicsDto = null;
    double totalInvested = this.totalInvestedAmount;
    for (Map.Entry<GICSDto, ReportingDistributionDto> entry : this.sectorParticipationTreeMap.entrySet()) {
      gicsDto = entry.getKey();
      percentageObj = entry.getValue();
      percentageObj.setPercentage(
          (Double.valueOf(totalInvested).equals(0.0)) ? 0
              : (float) (percentageObj.getAmount() / totalInvested));

      if (!percentageObj.getNodes().isEmpty()) {
        for (ReportingDistributionDto groupIndustry : percentageObj.getNodes()) {
          groupIndustry.setPercentage((Double.valueOf(percentageObj.getAmount()).equals(0.0)) ? 0
              : (float) (groupIndustry.getAmount() / percentageObj.getAmount()));
          for (ReportingDistributionDto industry : groupIndustry.getNodes()) {
            industry.setPercentage((Double.valueOf(groupIndustry.getAmount()).equals(0.0)) ? 0
                : (float) (industry.getAmount() / groupIndustry.getAmount()));
            for (ReportingDistributionDto subIndustry : industry.getNodes()) {
              subIndustry.setPercentage((Double.valueOf(industry.getAmount()).equals(0.0)) ? 0
                  : (float) (subIndustry.getAmount() / industry.getAmount()));
            }
          }
        }
      }
    }
  }

}
