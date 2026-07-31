package com.africinvest.erp.domain.position;


import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

/**
 * Represents a value of a position field for a specific Position.
 * <p>
 * Each PositionFieldValues belongs to a Position and references a PositionField.
 * It can store numeric quantities and multi-currency amounts.
 */
@Entity
@Audited
@Getter
@Setter
public class PositionFieldValues {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private PositionFields positionField;

    @Column
    private Double quantityValue;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amountIC", column = @Column(name = "amountValue_IC")),
            @AttributeOverride(name = "amountCC", column = @Column(name = "amountValue_CC")),
            @AttributeOverride(name = "amountFC", column = @Column(name = "amountValue_FC"))
    })
    private MultiCurrencyAmount amountValue;

}
