package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.formBuilder.CustomField;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;


@Entity
@Getter
@Setter
@NoArgsConstructor
@Audited
public class CashflowFieldOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String optionName;

    @Column
    private int optionOrder;

    @Column
    private String frenchOptionName;

    @Column(name = "defaultValue", columnDefinition = "boolean default false")
    private boolean defaultValue = false;
}