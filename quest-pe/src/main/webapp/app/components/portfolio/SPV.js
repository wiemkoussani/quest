app.factory('SPV',['PortfolioResources',function(PortfolioResources){
	
    function SPV(spvData) {
        if (spvData) {
            this.setData(spvData);
        }
    };
	
    SPV.prototype ={
    		getSPVsByPage : function(page,itemPerPage){
				return PortfolioResources.allSPV.get({page : page,itemPerPage :itemPerPage}).$promise;
			},
			saveSPV : function(spv){
				return PortfolioResources.spv.save(spv).$promise;
			},
			getSPVParameters : function(){
            	return PortfolioResources.spvParameters.get().$promise ;
            },
            getSPVDetails : function(id){
            	return PortfolioResources.spvDetails.get({id:id}).$promise ;
            },
            //Shareholder
            saveShareholder : function(spvId,shareholder){
				if(shareholder.shareholder.date && shareholder.shareholder.date.getTime)
					shareholder.shareholder.date = shareholder.shareholder.date.getTime() ; 
				return PortfolioResources.spvShareholder.save({id : spvId}, shareholder).$promise;
			},
			getShareholdersList : function(spvId){
				return PortfolioResources.spvShareholder.query({id : spvId}).$promise;
			},
			removeShareholding : function (shareholdingId){
				return PortfolioResources.deleteShareholding.remove({shareholdingId : shareholdingId}).$promise;
			},
			//shareholdingStats
			getShareholdingStats : function(spvId){
				return PortfolioResources.spvShareholdingStats.get({id : spvId}).$promise;
			},
			saveShareholdingStats : function(spvId,shareholdingStats){
				return PortfolioResources.spvShareholdingStats.save({id : spvId}, shareholdingStats).$promise;
			},
			//bankAccount
			saveBankAccount : function(BankAccount){
				return PortfolioResources.spvBankAccount.save(BankAccount).$promise;
			},
			getBankAccountsList : function(spvId){
				return PortfolioResources.spvBankAccounts.query({id : spvId}).$promise;
			},
			//Financial
            saveFinancial : function(spvId,financial){
				return PortfolioResources.spvFinancial.save({id : spvId}, financial).$promise;
			},
			getFinancialById : function(financialId){
				return PortfolioResources.spvFinancialById.get({id:financialId}).$promise;
			},
			getFinancialsList : function(spvId,page,itemPerPage){
				return PortfolioResources.spvFinancial.query({id : spvId}).$promise;
			},
			removeFinancial : function (financialId){
				return PortfolioResources.deleteFinancial.remove({financialId : financialId}).$promise;
			},
			removeBankAccount : function (bankAccountId){
				return PortfolioResources.deleteBankAccount.remove({bankAccountId : bankAccountId}).$promise;
			},
			removeDocument : function (documentId){
				return PortfolioResources.deleteDocument.remove({documentId : documentId}).$promise;
			},
			removeSpv : function (spvId){
				return PortfolioResources.deleteSpv.remove({spvId : spvId}).$promise;
			},
			verifieSpvDealExistence : function (spvId){
				return PortfolioResources.verifieSpvDealExistence.get({spvId : spvId}).$promise;
			}
			
    }
    return SPV;
}]
)