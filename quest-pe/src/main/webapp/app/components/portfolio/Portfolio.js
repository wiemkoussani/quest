app.factory('Portfolio',['PortfolioResources', function(PortfolioResources){
	function Portfolio (portfolioData){
		if(portfolioData){
			this.setData(portfolioData);
		}
	};
	Portfolio.prototype = {
            getWatchList : function(page,itemPerPage){
            	return PortfolioResources.portfolio.get({criteria:'watchList', page:page ,itemPerPage :itemPerPage}).$promise ;
            },
//            getPortfolio : function(page,itemPerPage,sortParam){
//            	return PortfolioResources.portfolio.get({page:page ,itemPerPage :itemPerPage, sortParam : sortParam}).$promise ;
//            },
            getPortfolio : function(page,date,fcy,itemPerPage,sortParam){
				return PortfolioResources.portfolioFund.get({page : page,date : date,fcy : fcy,itemPerPage :itemPerPage,sortParam : sortParam}).$promise;
			},
			getFilterParameters : function(){
            	return PortfolioResources.filterParameter.get().$promise ;
            },
            getFilteredPortfolio : function(filter,date,fcy,page,itemsPerPage){
            	return PortfolioResources.filteredPortfolio.save({page : page,date : date,fcy : fcy,itemsPerPage :itemsPerPage},filter).$promise ;
            },
            exportFilteredPortfolio : function(dateAndFcyAndFilter){
            	return FundResources.exportFilteredPortfolios.save(dateAndFcyAndFilter).$promise ;
            },
            exportAllPortfolio : function(dateAndFcy){
            	return FundResources.exportAllPortfolios.save(dateAndFcy).$promise ;
            },
            getAlerts : function(page,itemPerPage,displayAlertsParam){
            	return PortfolioResources.portfolio.get({criteria:'alerts', page:page,itemPerPage :itemPerPage,displayAlertsParam:displayAlertsParam }).$promise ;
            },
            getReceivables : function(page,itemPerPage,sortParam,displayReceivablesParam){
            	return PortfolioResources.portfolio.get({criteria:'receivables', page:page ,itemPerPage :itemPerPage, sortParam : sortParam,displayReceivablesParam:displayReceivablesParam}).$promise ;
            },
            saveAlert : function(alert){
            	return PortfolioResources.portfolioAlert.save(alert).$promise ;
            },
            saveReceivable : function(receivable){
            	return PortfolioResources.portfolioReceivable.save(receivable).$promise ;
            },
            getActionPlans : function(page,itemPerPage,sortParam){
            	return PortfolioResources.portfolio.get({criteria:'actionPlans', page:page,itemPerPage :itemPerPage, sortParam : sortParam }).$promise ;
            },
            saveActionPlan : function(esgActionPlan){
            	if(esgActionPlan.plannedStartDate && esgActionPlan.plannedStartDate.getTime)
					esgActionPlan.plannedStartDate =esgActionPlan.plannedStartDate.getTime() ;
				
				if( esgActionPlan.plannedCompletionDate && esgActionPlan.plannedCompletionDate.getTime)
					esgActionPlan.plannedCompletionDate=esgActionPlan.plannedCompletionDate.getTime() ;
				
				if( esgActionPlan.reviewDate && esgActionPlan.reviewDate.getTime)
					esgActionPlan.reviewDate=esgActionPlan.reviewDate.getTime() ;
				
            	return PortfolioResources.portfolioESGActionPlan.save(esgActionPlan).$promise ;
            },
            getImpacts : function(page,itemPerPage,sortParam){
            	return PortfolioResources.portfolio.get({criteria:'impacts', page:page ,itemPerPage :itemPerPage,sortParam : sortParam}).$promise ;
            },
            getExitStarted : function(page,itemPerPage){
            	return PortfolioResources.portfolio.get({criteria:'exitStarted', page:page ,itemPerPage :itemPerPage}).$promise ;
            },
            getFinancialsParameters : function(){
            	return PortfolioResources.portfolio.get({criteria:'financialsParameter'}).$promise ;
            },
            getFinancials : function(analysis){
            	return PortfolioResources.portfolio.save({criteria:'financials'},analysis).$promise ;
            },
            getActivePortfolio : function(page,itemPerPage){
            	return PortfolioResources.portfolio.get({criteria:'activePortfolio', page:page ,itemPerPage :itemPerPage}).$promise ;
            },
            saveComparatorParameters : function(comparatorParameters){
            	return PortfolioResources.financialComparator.save({criteria:'comparator'},comparatorParameters).$promise ;
            },
            getAllFinancialComparator : function(page,itemPerPage){
            	return PortfolioResources.financialComparator.get({criteria:'comparatorParameters', page:page ,itemPerPage :itemPerPage}).$promise ;
            },
            getFinancialComparatorById : function(id){
            	return PortfolioResources.financialComparator.get({criteria:'comparator', comparatorId :id}).$promise ;
            },
            fundAndCompanyValidation : function(fundId,companyId){
            	return PortfolioResources.fundAndCompanyValidation.get({fundId : fundId , companyId :companyId}).$promise ;
            },
            
            addDealsAndCompaniesFromXLSFile:function(documentId){
            	return PortfolioResources.contactCSV.get({'documentId':documentId}).$promise ;
            },
            removeAlert : function (alertId){
				return PortfolioResources.deleteAlert.remove({alertId : alertId}).$promise;
			},  
			removeReceivable : function (receivableId){
				return PortfolioResources.deleteReceivable.remove({receivableId : receivableId}).$promise;
			},  
			removeActionPlan : function (actionPlanId){
				return PortfolioResources.deleteActionPlan.remove({actionPlanId : actionPlanId}).$promise;
			},  
			exportAllActionPlan : function(){
            	return PortfolioResources.exportAllActionPlan.save().$promise ;
            },
            getFilteredActionPlan : function(filter,page,itemPerPage){
            	return PortfolioResources.filteredActionPlan.save({page:page ,itemPerPage :itemPerPage},filter).$promise ;
            },
            getActionPlanParameters : function(){
            	return PortfolioResources.actionPlanParameters.get().$promise ;
            },
            
            getAlertFilterParmeters: function(){
            	return PortfolioResources.alertFilterParameters.get().$promise ;
            },
            getFilteredAlerts : function(filter,page, itemsPerPage){
            	return PortfolioResources.filteredAlerts.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
            getReceivableFilterParmeters: function(){
            	return PortfolioResources.receivableFilterParameters.get().$promise ;
            },
            getFilteredReceivables : function(filter,page, itemsPerPage){
            	return PortfolioResources.filteredReceivables.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
	}
	return Portfolio ;
}] )