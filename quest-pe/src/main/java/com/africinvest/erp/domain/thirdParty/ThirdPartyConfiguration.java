package com.africinvest.erp.domain.thirdParty;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "third_party_configuration", uniqueConstraints = {
        @UniqueConstraint(columnNames = "name")})
public class ThirdPartyConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String name;

    @Column(columnDefinition = "TEXT")
    private String relatedOwnerEmail;

    @Column(columnDefinition = "TEXT")
    private String configuration;

    @Column
    private Date creationDate;

    @Column
    private String provider;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean isDefault;

    @OneToMany(mappedBy = "thirdPartyConfiguration",cascade = CascadeType.MERGE)
    private List<ExternalCalendar> externalCalendars;

    public ThirdPartyConfiguration(String name, String relatedOwnerEmail, String configuration, Date creationDate, String provider) {
        this.name = name;
        this.relatedOwnerEmail = relatedOwnerEmail;
        this.configuration = configuration;
        this.creationDate = creationDate;
        this.provider = provider;
    }
}
