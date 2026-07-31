app.factory('Fund',['InvestorPortalResources',function(InvestorPortalResources){
	
    function Fund(fundData) {
        if (fundData) {
            this.setData(fundData);
        }
    };
	
    Fund.prototype ={
			//funds by investor
			getFundsByInvestor : function(page,date,itemPerPage){
				return InvestorPortalResources.fundsByInvestor.get({page : page,date : date,itemPerPage :itemPerPage}).$promise;
			},
			//deal by fund
			getPortfolioByFund : function(fundId,date,fcy){
				return InvestorPortalResources.portfolioByFund.query({id : fundId,date : date,fcy : fcy}).$promise;
			},
			getFundParameters : function() {
	            return InvestorPortalResources.fund.get({criteria:'parameters'}).$promise;
	        },
	        getFund : function(fundId){
				return InvestorPortalResources.fund.get({criteria : fundId}).$promise;
			},
			//fund contacts
			getFundContactParameters : function() {
                return InvestorPortalResources.fundContacts.get({criteria:'parameters'}).$promise;
            },
            getFundContactByPage : function(page){
				return InvestorPortalResources.fundContacts.get({page : page}).$promise;
			},
			getFundContact : function(fundContactId){
				return InvestorPortalResources.fundContacts.get({criteria : fundContactId}).$promise;
			},
            getFundContactByFundId : function(fundId){
				return InvestorPortalResources.fundContacts.query({criteria : 'fundId',id : fundId}).$promise;
			},
			//capital call and dists
			getCapitalCallParameters : function() {
                return InvestorPortalResources.capitalCallAndDist.get({criteria:'parameters'}).$promise;
            },
            getCapitalCallAndDistsByPage : function(page){
				return InvestorPortalResources.capitalCallAndDist.get({page : page}).$promise;
			},
			getCapitalCallAndDist : function(capitalCallAndDistId){
				return InvestorPortalResources.capitalCallAndDist.get({criteria : capitalCallAndDistId}).$promise;
			},
            getCapitalCallAndDistByFundId : function(fundId){
				return InvestorPortalResources.capitalCallAndDist.query({criteria : 'fundId',id : fundId}).$promise;
			},
			//fund shareholding
			getFundShareholdingParameters : function() {
                return InvestorPortalResources.fundShareholding.get({criteria:'parameters'}).$promise;
            },
            getFundShareholdingByPage : function(page,itemPerPage){
				return InvestorPortalResources.fundShareholding.get({page : page,itemPerPage :itemPerPage}).$promise;
			},
			getFundShareholding : function(fundShareholdingId){
				return InvestorPortalResources.fundShareholding.get({criteria : fundShareholdingId}).$promise;
			},
            getFundShareholdingByFundId : function(fundId,date){
				return InvestorPortalResources.fundShareholdingByDate.query({id : fundId,date : date}).$promise;
			},
			//fund valuation
	        getFundValuation : function(fundId,page,itemPerPage) {
	            return InvestorPortalResources.valuationHistoryByFund.get({fundId:fundId, page : page,itemPerPage :itemPerPage}).$promise;
	        },
	        getAllValuation : function(page,itemPerPage) {
	            return InvestorPortalResources.valuationHistory.get({page : page,itemPerPage :itemPerPage}).$promise;
	        },
	        //fund cashflow
	    	getFundCashflowParameters : function() {
                return InvestorPortalResources.fundCashflow.get({criteria:'parameters'}).$promise;
            },
            getFundCashflowByPage : function(page,itemPerPage){
				return InvestorPortalResources.fundCashflow.get({page : page,itemPerPage :itemPerPage}).$promise;
			},
			getFundCashflow : function(fundCashflowId){
				return InvestorPortalResources.fundCashflow.get({criteria : fundCashflowId}).$promise;
			},
            getFundCashflowByFundId : function(fundId){
				return InvestorPortalResources.fundCashflow.query({criteria : 'fund',id : fundId}).$promise;
			},
			fundAndCompanyValidation : function(fId,cId){
				return InvestorPortalResources.fundAndCompany.get({fundId : fId ,companyId  : cId}).$promise;
			},
			//fund portfolio
			getPortfolioByFund : function(fundId,date,fcy){
				return InvestorPortalResources.portfolioByFund.query({id : fundId,date : date,fcy : fcy}).$promise;
			},
			getPortfolio : function(page,date,fcy,itemPerPage){
				return InvestorPortalResources.portfolio.get({page : page,date : date,fcy : fcy,itemPerPage :itemPerPage}).$promise;
			},
			//valuation by investor
			getCashflowByInvestor : function(page,itemPerPage){
				return InvestorPortalResources.fundCashflowByInvestor.get({page : page,itemPerPage :itemPerPage}).$promise;
			},
 
			
    }
    return Fund;
}])