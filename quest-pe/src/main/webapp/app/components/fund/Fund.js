app.factory('Fund',['FundResources',function(FundResources){
	
    function Fund(fundData) {
        if (fundData) {
            this.setData(fundData);
        }
    };
	
    Fund.prototype ={
            getFundParameters : function() {
                return FundResources.fund.get({criteria:'parameters'}).$promise;
            },
            getFundsByPage : function(page,date,itemPerPage){
				return FundResources.allFunds.get({page : page,date : date,itemPerPage :itemPerPage}).$promise;
			},
			saveFund : function(fund){
				return FundResources.fund.save(fund).$promise;
			},
			getFund : function(fundId){
				return FundResources.fund.get({criteria : fundId}).$promise;
			},
			getPortfolioByFund : function(fundId,date,fcy,page,itemPerPage){
				return FundResources.portfolioByFund.get({id : fundId,date : date,fcy : fcy,page : page,itemPerPage :itemPerPage}).$promise;
			},
			getPortfolio : function(page,date,fcy,itemPerPage,sortParam){
				return FundResources.portfolio.get({page : page,date : date,fcy : fcy,itemPerPage :itemPerPage,sortParam : sortParam}).$promise;
			},
			getFilterParameters : function(){
            	return FundResources.filterParameter.get().$promise ;
            },
            getFilteredPortfolio : function(filter,date,fcy,page,itemsPerPage){
            	return FundResources.filteredPortfolio.save({page : page,date : date,fcy : fcy,itemsPerPage :itemsPerPage},filter).$promise ;
            },
            verifieFundExistence : function (fundId){
				return FundResources.verifieExistence.get({fundId : fundId}).$promise;
			},
			removeFund : function (fundId){
				return FundResources.deleteFund.remove({fundId : fundId}).$promise;
			},
			exportFilteredPortfolio : function(dateAndFcyAndFilter){
            	return FundResources.exportFilteredPortfolios.save(dateAndFcyAndFilter).$promise ;
            },
            exportAllPortfolio : function(dateAndFcy){
            	return FundResources.exportAllPortfolios.save(dateAndFcy).$promise ;
            },
			
    }
    return Fund;
}])