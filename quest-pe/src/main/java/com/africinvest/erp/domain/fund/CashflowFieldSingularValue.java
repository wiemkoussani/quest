package com.africinvest.erp.domain.fund;


import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

/**
 * Represents a single value for a `CashflowFieldValues`.
 * <p>
 * Can store textual or numeric/multi-currency amounts.
 */
@Entity
@Setter
@Getter
@Audited
public class CashflowFieldSingularValue {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String value;

    @Column(columnDefinition = "TEXT")
    private String frenchValue;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amountIC", column = @Column(name = "amountValue_IC")),
            @AttributeOverride(name = "amountCC", column = @Column(name = "amountValue_CC")),
            @AttributeOverride(name = "amountFC", column = @Column(name = "amountValue_FC"))
    })
    private MultiCurrencyAmount amountValue;

}
