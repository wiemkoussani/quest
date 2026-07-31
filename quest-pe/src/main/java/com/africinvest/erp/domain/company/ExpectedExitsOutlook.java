package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ExpectedExitsOutlook {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date dateStartProcess;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "ExpectedExitOutlook_ExpectedExit", joinColumns = @JoinColumn(name = "ExpectedExitOutlook_id"), inverseJoinColumns = @JoinColumn(name = "ExpectedExit_id"))
  private List<Parameter> expectedExits = new ArrayList<>();

  @Column
  private String exitMultiples;

   /* @ManyToOne
    private ExitOutlook exitOutlook;*/
}
