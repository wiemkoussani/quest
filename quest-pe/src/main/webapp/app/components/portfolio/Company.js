app.factory('Company',['PortfolioResources',function(PortfolioResources){
	function Company(companyData){
		if(companyData){
			this.setData(companyData);
		}
	}
	scope = this;
	Company.prototype = {
			setData : function(dealData){
				angular.extend(this, dealData);
			},
			getESGActionPlanParameters : function(){
				return PortfolioResources.companyESGActionPlanParameters.get().$promise;
			}, 
			saveESGActionPlan : function(dealId, esgActionPlan){
				if(esgActionPlan.plannedStartDate && esgActionPlan.plannedStartDate.getTime)
					esgActionPlan.plannedStartDate =esgActionPlan.plannedStartDate.getTime() ;
				
				if( esgActionPlan.plannedCompletionDate && esgActionPlan.plannedCompletionDate.getTime)
					esgActionPlan.plannedCompletionDate=esgActionPlan.plannedCompletionDate.getTime() ;
				
				return PortfolioResources.companyESGActionPlan.save({dealId:dealId}, esgActionPlan).$promise;
			}, 
			saveImpactBanking : function(impact){
				return PortfolioResources.companyImpact.save({criteria : 'impactBankings'},impact).$promise; 
			},
			saveImpactInsurance : function(impact){
				return PortfolioResources.companyImpact.save({criteria : 'impactInsurances'},impact).$promise; 
			},
			saveImpactClassic : function(impact){
				return PortfolioResources.companyImpact.save({criteria : 'impactClassics'},impact).$promise; 
			},
			removeImpact : function (impactId){
				return PortfolioResources.deleteImpact.remove({impactId : impactId}).$promise;
			},
			
			getAlertParameters : function(){
				return PortfolioResources.companyAlertParameters.get().$promise ; 
			},
			saveAlert : function(dealId, alert){
				if(alert.startDate && alert.startDate.getTime)
					alert.startDate = alert.startDate.getTime() ; 
				if(alert.endDate && alert.endDate.getTime)
					alert.endDate = alert.endDate.getTime() ; 
				return PortfolioResources.companyAlert.save({dealId:dealId}, alert).$promise ; 
			}, 
			getReceivableParameters : function(){
				return PortfolioResources.companyReceivableParameters.get().$promise ; 
			},
			saveReceivable : function(dealId,receivable){
				if(receivable.invoiceDate && receivable.invoiceDate.getTime)
					receivable.invoiceDate = receivable.invoiceDate.getTime() ; 
				if(receivable.paymentDate && receivable.paymentDate.getTime)
					receivable.paymentDate = receivable.paymentDate.getTime() ;
				return PortfolioResources.companyReceivable.save({dealId:dealId}, receivable).$promise ; 
			},
			getShareholderParameters : function(){
				return PortfolioResources.companyShareholderParameters.get().$promise ; 
			}, 
			saveShareholder : function(dealId,shareholder){
				if(shareholder.shareholder.date && shareholder.shareholder.date.getTime)
					shareholder.shareholder.date = shareholder.shareholder.date.getTime() ; 
				return PortfolioResources.companyShareholder.save({id : dealId}, shareholder).$promise;
			},
			getShareholdersList : function(dealId){
				return PortfolioResources.companyShareholder.query({id : dealId}).$promise;
			},
			deleteShareholding : function(shareholdingId){
				return PortfolioResources.shareholding.remove({shareholdingId : shareholdingId}).$promise;
			},
			removeShareholding : function (shareholdingId){
				return PortfolioResources.deleteShareholding.remove({shareholdingId : shareholdingId}).$promise;
			},
	};
	return Company ;
}]);