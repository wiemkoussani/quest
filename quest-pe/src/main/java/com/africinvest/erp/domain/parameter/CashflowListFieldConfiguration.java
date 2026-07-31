package com.africinvest.erp.domain.parameter;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Audited
@Getter
@Setter
public class CashflowListFieldConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany
    @JoinColumn(name = "cashflowListFieldConfig_id")
    private List<InvestementCashflowType> currentTransactionTypeList;

    @ManyToOne
    private InvestementCashflowType transactionTypeFilter;

    private String displayLabel;
}
