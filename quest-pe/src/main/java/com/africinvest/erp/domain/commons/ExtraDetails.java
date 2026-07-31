package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

//You need to delete the ExtraDetails columns from database
// when you change any constructor of any class that extends from this class
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)

public class ExtraDetails implements Serializable {


}
