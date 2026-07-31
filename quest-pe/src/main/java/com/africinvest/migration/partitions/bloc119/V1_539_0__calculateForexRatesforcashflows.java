package com.africinvest.migration.partitions.bloc119;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.ForexRepository;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.impl.position.FieldValueHandlerService;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.*;

public class V1_539_0__calculateForexRatesforcashflows extends BaseJavaMigration {

    private final FundCashflowRepository fundCashflowRepository= SpringUtility.getBean( FundCashflowRepository.class);
    private final ForexRepository forexRepository= SpringUtility.getBean( ForexRepository.class);
    private final IForexService forexService= SpringUtility.getBean( IForexService.class);






    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        List<FundCashflow> cashflowsList = fundCashflowRepository.findAll();
        List<Forex> forexRates = forexRepository.findByActiveTrueOrderBySortRankAsc();
        List<FundCashflow> cashflowsToBeSavedList=new ArrayList<>();

        cashflowsList.forEach(cashflow -> {
            Currency fundCurrency =null;
            Currency companyCurrency =null;
            Currency instrumentCurrency =null;

            if(cashflow.getFund()!=null && cashflow.getFund().getCurrency()!=null )
            {
                fundCurrency=cashflow.getFund().getCurrency();
            }
            if(cashflow.getInstrument()!=null && cashflow.getInstrument().getCompanyCurrency()!=null )
            {
                companyCurrency=cashflow.getInstrument().getCompanyCurrency();
            }
            if(cashflow.getInstrument()!=null && cashflow.getInstrument().getCurrency()!=null )
            {
                instrumentCurrency=cashflow.getInstrument().getCurrency();
            }

            if(fundCurrency!=null && companyCurrency!=null && instrumentCurrency!=null)
            {
                if(cashflow.isEnableAutoConversion())
                {
                    Double forexRateICToCC=0.0;
                    Double forexRateICToFC=0.0;
                    Forex closestForex =getClosestForex(cashflow.getDate(),forexRates);
                    if(closestForex!=null)
                    {
                        forexRateICToCC = forexService.findMatchingRate(closestForex.getRates(), instrumentCurrency, companyCurrency);
                        forexRateICToFC = forexService.findMatchingRate(closestForex.getRates(), instrumentCurrency, fundCurrency);
                    }


                    cashflow.setForexRateICToCC(forexRateICToCC);
                    cashflow.setForexRateICToFC(forexRateICToFC);

                    cashflow.setEnableAutoConversion(false);
                }

                cashflowsToBeSavedList.add(cashflow);
            }



        });
        fundCashflowRepository.saveAll(cashflowsToBeSavedList);

    }
    public Forex getClosestForex(Date calculationDate, List<Forex> forexRates) {
        Forex closestForex = null;
        long minDifference = Long.MAX_VALUE;
        for (Forex forex : forexRates) {
            Date forexDate = forex.getDate();
            if (forexDate != null && !forexDate.after(calculationDate)) {
                long difference = calculationDate.getTime() - forex.getDate().getTime();
                if (difference < minDifference) {
                    minDifference = difference;
                    closestForex = forex;
                }
            }
        }
        return closestForex;
    }


}
