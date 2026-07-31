package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Audited
@Getter
@Setter
public class CompanyProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany(targetEntity = GICS.class)
    @JoinTable(name = "COMPANIES_PROFILE_SECTORS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_ID", referencedColumnName = "id"))
    private List<GICS> sectors;
    @ManyToMany(targetEntity = GICS.class)
    @JoinTable(name = "COMPANY_PROFILE_SECTORS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
    private List<GICS> companySector;
    @ManyToMany(targetEntity = GICS.class)
    @JoinTable(name = "COMPANIES_PROFILE_INDUSTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
    private List<GICS> companyGroupIndustry;
    @ManyToMany(targetEntity = GICS.class)
    @JoinTable(name = "COMPANIES_PROFILE_SUB_INDUSTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SUB_INDUSTRY_ID", referencedColumnName = "id"))
    private List<GICS> companyIndustry;
    @ManyToMany(targetEntity = GICS.class)
    @JoinTable(name = "COMPANIES_PROFILE_SUB_INDUSTRIES", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SUB_INDUSTRIES_ID", referencedColumnName = "id"))
    private List<GICS> companySubIndustry;
    @ManyToMany(targetEntity = Location.class)
    @JoinTable(name = "COMPANIES_PROFILE_COUNTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "LOCATION_ID", referencedColumnName = "id"))
    private List<Location> countries;

    @ManyToOne(fetch = FetchType.LAZY)
    private Office office;

    @ManyToMany
    @JoinTable(name = "COMPANY_PROFILE_FUNDS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"))
    private List<Fund> funds;

    private String description;

    public CompanyProfile() {
        this.sectors = new ArrayList<GICS>();
        this.countries = new ArrayList<Location>();
        this.funds = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<GICS> getSectors() {
        return sectors;
    }

    public void setSectors(List<GICS> sectors) {
        this.sectors = sectors;
    }

    public List<Location> getCountries() {
        return countries;
    }

    public void setCountries(List<Location> countries) {
        this.countries = countries;
    }

    public Office getOffice() {
        return office;
    }

    public void setOffice(Office office) {
        this.office = office;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Fund> getFunds() {
        return funds;
    }

    public void setFunds(List<Fund> funds) {
        this.funds = funds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompanyProfile)) {
            return false;
        }
        CompanyProfile that = (CompanyProfile) o;
        return getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
