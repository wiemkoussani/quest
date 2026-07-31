app.factory('Investor',['InvestorsResources',function(InvestorsResources){
	function Investor(InvestorData){
		if (InvestorData){
			this.setData(InvestorData);
		}
	}
	
	Investor.prototype={
			setData : function(InvestorData){
				angular.extend(this,InvestorData);
			},
			
			getAllInvestors : function(page,itemPerPage,sortParam){
				return InvestorsResources.investors.get({page : page, itemPerPage : itemPerPage, sortParam : sortParam}).$promise;
			},
			getCurrentInvestors : function(page,itemPerPage){
				return InvestorsResources.current.get({page : page, itemPerPage : itemPerPage}).$promise;
			},
			getProspectiveInvestors : function(page,itemPerPage){
				return InvestorsResources.prospecive.get({page : page, itemPerPage : itemPerPage}).$promise;
			},
			getInvestorsParameters : function(investorId) {
				return InvestorsResources.investors.get({criteria:'parameters',investorId:investorId}).$promise;
			},
			saveInvestor : function(investor){
				return InvestorsResources.investors.save(investor).$promise;
			},
			getInvestor : function(investorId){
				return InvestorsResources.investors.get({criteria : investorId}).$promise;
			},
			updateInvestor : function(investor){
				if(investor.activities.length>0){
					for(var i=0;i<investor.activities.length;i++)
						if(investor.activities[i].introducedDate.getTime)
							investor.activities[i].introducedDate= investor.activities[i].introducedDate.getTime();
				}
				if(investor.fundRaising.length>0){
					for(var i=0;i<investor.fundRaising.length;i++)
						if(investor.fundRaising[i].nextActionDate.getTime)
							investor.fundRaising[i].nextActionDate= investor.fundRaising[i].nextActionDate.getTime();
				}
				return InvestorsResources.investors.update(investor).$promise;
			},
			getSearchParam : function(){
				return InvestorsResources.investors.get({criteria:'searchParam'}).$promise;
			},
			getFilteredInvestors : function(filter,page,itemsPerPage){
            	return InvestorsResources.investors.save( {criteria :'filtered', page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
            //----------------------------------------------------------------
            getInvestorProfileParameters : function(){
            	return InvestorsResources.investorsParameters.get().$promise ;
            },
            getVehiculeParameters : function(){
            	return InvestorsResources.vehiculeParameters.get().$promise ;
            },
            getFundRaisingParameters : function(investorId){
            	return InvestorsResources.fundRaisingParameters.get({investorId:investorId}).$promise ;
            }, 
            getRelationParameters : function(){
            	return InvestorsResources.relationParameters.get().$promise ;
            }, 
            getBankAccountParameters : function(investorId){
            	return InvestorsResources.bankAccountParameters.get({investorId:investorId}).$promise ;
            },
            getActivityParameters : function(){
            	return InvestorsResources.activityParameters.get().$promise ;
            }, 
            getActivityTypes : function(){
            	return InvestorsResources.activityType.query().$promise ;
            }, 
            getContactParameters : function(){
            	return InvestorsResources.contactParameters.get().$promise ;
            },
            getActivities : function(investorId,page,itemPerPage){
            	return InvestorsResources.activities.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getVehiclesByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.vehicles.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getBankAccountByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.bankAccounts.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
			saveInvestorActivity : function(activity){
				if(activity.introducedDate.getTime)
					activity.introducedDate = activity.introducedDate.getTime();
		    	return InvestorsResources.activity.save(activity).$promise ;
		    },
		    saveBankAccount : function(investorId,bank){
            	return InvestorsResources.bankAccount.save({id : investorId},bank).$promise ;
            },
            saveVehicle : function(investorId,vehicle){
            	return InvestorsResources.vehicle.save({id : investorId},vehicle).$promise ;
            },
            removeVehicle: function(vehicleId){
            	return InvestorsResources.deleteVehicle.remove({vehicleId : vehicleId}).$promise;
            },
            verifieFundShareholdingAndVehicleExistence: function(vehicleId){
            	return InvestorsResources.verifieVehicleExistence.get({vehicleId : vehicleId}).$promise;
            },
            getFundContactsByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.fundContacts.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
			saveFundContact : function(investorId,contact){
		    	return InvestorsResources.fundContact.save({id : investorId},contact).$promise ;
		    },
		    getContactsByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.contacts.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getFundRaisingOpportunitiesByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.fundRaisingOpportunities.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getFundRaisingActivitiesByInvestorId : function(investorId,page,itemPerPage){
            	return InvestorsResources.fundRaisingActivities.get({id : investorId,page : page, itemPerPage : itemPerPage}).$promise ;
            },
            getKyc : function(investorId){
            	return InvestorsResources.kycs.get({id : investorId}).$promise ;
            },
            saveKyc : function(investorId,kyc){
            	return InvestorsResources.kyc.save({id : investorId},kyc).$promise ;
            },
            getKycParameters : function(){
            	return InvestorsResources.kycParameters.query().$promise ;
            },
            saveKycDocuments : function(investorId,docs){
            	return InvestorsResources.kycDocument.save({id : investorId},docs).$promise ;
            },
            getSummary : function(investorId,page,itemPerPage,creationDate){
            	return InvestorsResources.investorSummary.get({id : investorId,page : page, itemPerPage : itemPerPage,date : creationDate}).$promise ;
            },
            verifieInvestorExistence : function (investorId){
				return InvestorsResources.verifieExistence.get({investorId : investorId}).$promise;
			},
			removeInvestor : function (investorId){
				return InvestorsResources.deleteInvestor.remove({investorId : investorId}).$promise;
			},
			removeInvestorActivity : function (activityId){
				return InvestorsResources.deleteActivity.remove({activityId : activityId}).$promise;
			},
			removeKycDocument : function (investorId,documentId){
				return InvestorsResources.deleteKycDocument.remove({investorId : investorId,documentId : documentId}).$promise;
			},
			exportFilteredInvestors : function(filter){
            	return InvestorsResources.exportFilteredInvestord.save(filter ).$promise;
            },
            exportAllInvestors : function(){
            	return InvestorsResources.exportAllInvestors.save().$promise;
            },
	};
	return Investor;
}])