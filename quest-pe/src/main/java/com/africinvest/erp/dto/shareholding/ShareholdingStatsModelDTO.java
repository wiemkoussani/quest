package com.africinvest.erp.dto.shareholding;

import lombok.*;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShareholdingStatsModelDTO {

    private double shareCapital;
    private double totalNbOfShares;
    private Double numberOfBoardSeats;
    private Double ekuityCapitalAtTheBoardOfDirectors;
    private Double shareholding;
    private double nominalValue;
    private double remainingNumberOfShares;
}
