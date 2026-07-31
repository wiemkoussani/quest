package com.africinvest.erp.service.flyway;

public interface IFlywayService {

  void executeMigration(StringBuilder version);

  void closeConnection();


}
