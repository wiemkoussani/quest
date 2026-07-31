app.controller('dealsManagementController',function($scope,$uibModal,$timeout,$state ,$location,NotificationMsg,Deal,DealProcess,RedirectionFactory ){
	/** Initialization **/
	$scope.noSubMenuArrays = ["Investment And Cashflows","Team","Financials","Exit Outlook","Checklists"] ;
	$scope.principalMenu = true ;
	$scope.esgMenu = false ;
	$scope.profileMenu = false ;
	$scope.alertsAndReceivables = false ;
	$scope.financialMenu = false ;
	$scope.exit = false ;

	var DealStatusEnum={
			IDENTIFIED : 0, 
			SCREENING_COMMITTEE : 1,
			TERM_SHEET:2,
			DUE_DILIGENCE:3,
			SIGNING : 4,
			IN_PORTFOLIO:5,
			EXITED :6, 
			ON_HOLD:7,
			DEAD:8
	} ; 
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.investmentTypes = {COINV: 'Co Investment',INITIALINV: 'Initial Investment',CROSSINV: 'Cross Investment' };
	$scope.investmentTypesKeys = Object.keys($scope.investmentTypes);
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	$scope.deal= {icApproval:false, investmentType : undefined, dealQuality : undefined, hotDeal : undefined , currency : undefined,operationType: undefined, sourceType : undefined, seller: undefined , hasFollowOn: undefined} ; 

	var dealFactory = new Deal();
	var dealProcessFactory = new DealProcess() ; 
	$scope.openSubMenu = function (menuItem){
		switch (menuItem) {
			case 'principalMenu': 
				$scope.principalMenu = true ;
				$scope.profileMenu =false ;
		    	$scope.esgMenu = false ;
		    	$scope.alertsAndReceivables = false ;
		    	$scope.financialMenu = false ;
		    	$scope.exit = false;
		    	break;
		    case 'profile':
		    	$scope.principalMenu = true ;
		    	$scope.profileMenu =true ;
		    	$scope.esgMenu = false ;
		    	$scope.alertsAndReceivables = false ;
		    	$scope.financialMenu = false ;
		    	$scope.exit = false;
		        break;
		    case 'esg':
		    	$scope.principalMenu = true ;
		    	$scope.esgMenu = true ;
		    	$scope.profileMenu = false ;
		    	$scope.alertsAndReceivables = false ;
		    	$scope.financialMenu = false ;
		    	$scope.exit = false;
		    	break;
		    case 'alertsAndReceivables' :
		    	$scope.principalMenu = true ;
		    	$scope.alertsAndReceivables = true ;	
		    	$scope.profileMenu = false ;
		    	$scope.esgMenu = false ;
		    	$scope.financialMenu = false ;
		    	$scope.exit = false;
		    	break ;
		    case 'exit' :
		    	$scope.principalMenu = true ;
		    	$scope.exit = true;
		    	$scope.alertsAndReceivables = false ;	
		    	$scope.profileMenu = false ;
		    	$scope.esgMenu = false ;
		    	$scope.financialMenu = false ;
		    	break ;
		}
	}
	
	/** Active class **/
	$scope.openView = function (item) {
		if($scope.noSubMenuArrays.indexOf(item) > -1) {
			$scope.openSubMenu('principalMenu');
		}
		$scope.selected = item ; 
	}
	$scope.isActive = function(item) {
		return $scope.selected === item;
	}
	
	$scope.getCurrentState = function () {
		var currentUrlArray = $state.$current.url.source.split("/") ;
		
		if ($state.$current.params.name !== undefined)
			var currentView = $state.$current.params.name.config['value'] ;
		
		if(currentUrlArray.length == 4 || currentUrlArray.length == 3)
			$scope.openSubMenu(currentUrlArray[2]);

		$scope.openView(currentView);
		$scope.isActive(currentView);
	}
	
	$scope.getCurrentState() ;
	
	/** Get Fund Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId() ;
	
	$scope.refresh = function(){
		dealFactory. getDealById($scope.dealId).then(function(data){
			$scope.deal = data;
			$scope.title = data.company.name + "_" + data.fund.name + (data.cofund ? "_" + data.cofund.name: "") ;
		})
	}
	
	$scope.refresh();
	/***	change deal status	****/
	var changeDealStatusCallbk = function(newStatus){
		var messageToShow;
		var popupType;
		var showReasonOfRejection = false;	
		if($scope.deal.followOnDeal == null){
			if($scope.deal.dead == true){
				messageToShow = "The deal has the status 'DEAD'. You cannot go to any other status";
				popupType = popupTypesEnum.WARNING;		
			}else if($scope.deal.onHold == true && DealStatusEnum[newStatus]!=DealStatusEnum[$scope.deal.dealStatus]){
				messageToShow = "The deal is On Hold. you can only go to the current Status." ;
				popupType = popupTypesEnum.WARNING;		
			}else if(DealStatusEnum[newStatus]==DealStatusEnum[$scope.deal.requestedStatus]){
				messageToShow = "You have already sent a request with this status" ;
				popupType = popupTypesEnum.WARNING;		
			}
			else if((DealStatusEnum[newStatus]==DealStatusEnum[$scope.deal.dealStatus])){
				if($scope.deal.onHold == true){
					messageToShow = "would you really exit from the 'ON HOLD' Mode";
					popupType = popupTypesEnum.CONFIRMATION; 
					
				}
				else{
					messageToShow = "The deal is already on the requested status";
					popupType = popupTypesEnum.WARNING;	
				}
			}
			else if(DealStatusEnum[$scope.deal.dealStatus] == DealStatusEnum.IN_PORTFOLIO && DealStatusEnum[newStatus] != DealStatusEnum.EXITED){
				messageToShow  = "The deal has the status 'IN PORTFOLIO'. You cannot go to the requested Status";
				popupType = popupTypesEnum.WARNING;
			}
			else if(DealStatusEnum[$scope.deal.dealStatus]==DealStatusEnum.EXITED){
				messageToShow = "The deal has the status 'EXITED'. You cannot go to any other status";
				popupType = popupTypesEnum.WARNING;	
			}
			else if(DealStatusEnum[newStatus]==DealStatusEnum.ON_HOLD){
				messageToShow = "Would you really go the 'ON HOLD' Status";
				popupType = popupTypesEnum.CONFIRMATION;
				showReasonOfRejection = true;
			}
			else if((DealStatusEnum[newStatus] < DealStatusEnum[$scope.deal.dealStatus]) || (DealStatusEnum[newStatus] != DealStatusEnum[$scope.deal.dealStatus]+1) && (DealStatusEnum[newStatus] != DealStatusEnum.DEAD)){
				messageToShow = "You cannot go to the requested status";
				popupType = popupTypesEnum.WARNING;
			}
			else {
				showReasonOfRejection = DealStatusEnum[newStatus]==DealStatusEnum.DEAD;
				messageToShow = "Would you really go to the requested status";
				popupType = popupTypesEnum.CONFIRMATION;
			}
		}
		else{
			if(DealStatusEnum[newStatus]==DealStatusEnum[$scope.deal.requestedStatus]){
				messageToShow = "You have already sent a request with this status" ;
				popupType = popupTypesEnum.WARNING;	
			}else if(DealStatusEnum[newStatus] == DealStatusEnum.IN_PORTFOLIO && DealStatusEnum[$scope.deal.followOnDeal.dealStatus] != DealStatusEnum.IN_PORTFOLIO ){
				messageToShow = "Would you really go to the requested status";
				popupType = popupTypesEnum.CONFIRMATION;
			} else if(DealStatusEnum[newStatus] == DealStatusEnum.SCREENING_COMMITTEE && DealStatusEnum[$scope.deal.followOnDeal.dealStatus] == DealStatusEnum.SCREENING_COMMITTEE && $scope.deal.followOnDeal.onHold===true){
					messageToShow = "Would you really exit from the 'ON HOLD' Mode";
					popupType = popupTypesEnum.CONFIRMATION;
			} else if(DealStatusEnum[newStatus] == DealStatusEnum.ON_HOLD && DealStatusEnum[$scope.deal.followOnDeal.dealStatus] == DealStatusEnum.SCREENING_COMMITTEE && $scope.deal.followOnDeal.onHold===false){
					messageToShow = "Would You really go to the 'ON HOLD' status";
					popupType = popupTypesEnum.CONFIRMATION;
					showReasonOfRejection = true;
			} else{
				messageToShow = "You cannot go to the requested status";
				popupType = popupTypesEnum.WARNING;
			}
		}
		var modalInstance = $uibModal.open({
			    templateUrl: 'changeDealStatus.html',
				backdrop : false,
				windowClass: 'modal-1',
				resolve : {
				messageToShow: function(){
			    	return messageToShow;
			    },
				popupType: function(){
					return popupType;
				},
		        newStatus: function(){
					return status;
				},
				showReasonOfRejection: function(){
					return showReasonOfRejection;
				}
			},
			controller : 'changeDealStatusController',
		  });
					
		modalInstance.result.then(function(result){
			if(popupType != popupTypesEnum.WARNING){
				if(DealStatusEnum[newStatus]==DealStatusEnum.IDENTIFIED){
					//TODO go back to identified status
					dealProcessFactory.exitFromOnHoldMode($scope.deal.id).then(function(data){
						NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
						$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': null, 'onHold':false});

						$scope.refresh();
					});
				}else if(DealStatusEnum[newStatus]==DealStatusEnum.SCREENING_COMMITTEE){
					//TODO if followOnDeal then go back to SC status principal on hold ==> go back to SC else poststatusmodificationrequest
					if($scope.deal.followOnDeal != null){
						dealProcessFactory.exitFromOnHoldMode($scope.deal.followOnDeal.id).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.refresh();
						});
					} else if($scope.deal.onHold == true){
						dealProcessFactory.exitFromOnHoldMode($scope.deal.id).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': null, 'onHold':false});
							$scope.refresh();
						});
					}else if($scope.deal.investmentType == "CROSSINV" ){
						dealProcessFactory.postStatusModificationRequest($scope.deal.id,newStatus).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.refresh();
						});
					}else {
						RedirectionFactory.redirectToComplianceChecklist($scope.deal.id) ;
					}
				}else if(DealStatusEnum[newStatus]==DealStatusEnum.TERM_SHEET){
					//TODO if onhold then go back to TS else poststatusmodificationrequest
					if($scope.deal.onHold == true){
						dealProcessFactory.exitFromOnHoldMode($scope.deal.id).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': null, 'onHold':false});
							$scope.refresh();
						});
					}else {
						dealProcessFactory.postStatusModificationRequest($scope.deal.id,newStatus).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.refresh();
						});
					}
				}
				else if(DealStatusEnum[newStatus]==DealStatusEnum.DUE_DILIGENCE){
					//TODO if onhold then go back to TS else poststatusmodificationrequest
					if($scope.deal.onHold == true){
						dealProcessFactory.exitFromOnHoldMode($scope.deal.id).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': null, 'onHold':false});
							$scope.refresh();
						});
					}else {
						dealProcessFactory.postStatusModificationRequest($scope.deal.id,newStatus).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.refresh();
						});
					}
				}
				else if(DealStatusEnum[newStatus]==DealStatusEnum.SIGNING){
					//TODO if onhold then go back to TS else poststatusmodificationrequest
					if($scope.deal.onHold == true){
						dealProcessFactory.exitFromOnHoldMode($scope.deal.id).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': null, 'onHold':false});
							$scope.refresh();
						});
					}else {
						RedirectionFactory.redirectToSigningChecklist($scope.deal.id);
					}
				}else if(DealStatusEnum[newStatus]==DealStatusEnum.IN_PORTFOLIO){
					//TODO if followonInvestment then psotStatusmodificationrequest(foi) else postStatusModificationRequest(principalDeal)
					if($scope.deal.followOnDeal != null){
						RedirectionFactory.redirectToDisbursementChecklist($scope.deal.id, $scope.deal.followOnDeal.id);
					} else{
						RedirectionFactory.redirectToDisbursementChecklist($scope.deal.id);
					}
				}else if(DealStatusEnum[newStatus]==DealStatusEnum.EXITED){
					//TODO postStatusModificationRequest(principalDeal)
					RedirectionFactory.redirectToExitChecklist($scope.deal.id);
				}else if(DealStatusEnum[newStatus]==DealStatusEnum.ON_HOLD){
					if($scope.deal.followOnDeal == null)
						dealProcessFactory.goToOnHoldMode($scope.deal.id, result.reasonOfRejection).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfRejection': result.reasonOfRejection, 'onHold':true});
							$scope.refresh();
						});
					else
						dealProcessFactory.goToOnHoldMode($scope.deal.followOnDeal.id,result.reasonOfRejection).then(function(data){
							NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
							$scope.$broadcast('reasonOfRejectionEdited', {'reasonOfrejection': result.reasonOfRejection, 'onHold':true});
							$scope.refresh();
						});
					
				}
				else if(DealStatusEnum[newStatus]==DealStatusEnum.DEAD){
					//TODO postStatusModificationRequest(principalDeal)
					dealProcessFactory.postStatusModificationRequest($scope.deal.id,newStatus, result.reasonOfRejection).then(function(data){
						NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
						$scope.refresh();
					});
				}
				
				
			}
		})
	}
	
	var alertPopup = function(msg,type,status){
		var modalInstance = $uibModal.open({
	        templateUrl: 'changeDealStatus.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	messageToShow: function(){
		        	return msg;
		        },
				popupType: function(){
					return type;
				},
		        newStatus: function(){
					return status;
				},
				showReasonOfRejection : function(){
					return null;
				}
	        },
	        controller : 'changeDealStatusController',
	      });
		modalInstance.result.then(function(){
			if(status == "SCREENING_COMMITTEE"){
				$scope.sreening = true;
				$scope.fields = "Sector (GICS), E&S category, Company currency, Date, Turnover, Equity, EBITDA, Net Income, Total Assets";
			}else if(status == "TERM_SHEET"){
				$scope.termsheet = true;
			}else if(status == "DUE_DILIGENCE"){
				$scope.duediligence = true;
			}else if(status == "SIGNING"){
				$scope.signing = true;
			}else if(status == "IN_PORTFOLIO"){
				$scope.portfolio = true;
				$scope.fields = "Countries of operations, Adress, Incorporation date, Date of start activity, Website, Legal form, Auditors"
			}
		})
	}
	
	var addFieldsForStatusChanging = function(newStatus){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFieldsValueForStatusChanging.html',
	        backdrop : false,
	        windowClass: 'modal-1 deal-modal',
	        size: 'lg',
	        resolve : {
	        	dealId: function(){
		        	return $scope.dealId;
		        },
		        newStatus: function(){
					return newStatus;
				}
	        },
	        controller : 'addFieldsValueForStatusChangingController',
	      });
		modalInstance.result.then(function(){
		})
	}
	
	$scope.changeDealStatus = function(newStatus){
		dealFactory.validateDefinedTeam($scope.deal.id).then(function(res){
			$scope.isRequestDone = true;
			if((DealStatusEnum[newStatus] != DealStatusEnum.DEAD && DealStatusEnum[newStatus] != DealStatusEnum.ON_HOLD) && 
					DealStatusEnum[newStatus] != DealStatusEnum[$scope.deal.dealStatus] &&res.teamDefined == false){
				var msg  = "The deal team is not defined. Please make sure that you have been defined the deal Team before changing the status !";
				var type = popupTypesEnum.WARNING;
				alertPopup(msg,type);
			}else if($scope.deal.dead == true){
				var msg = "The deal has the status 'DEAD'. You cannot go to any other status";
				var type = popupTypesEnum.WARNING;	
				alertPopup(msg,type);
			}else{
				var current	= DealStatusEnum[$scope.deal.dealStatus];
				var news = DealStatusEnum[newStatus];
				current = current+1;
				dealProcessFactory.isfieldsValidated($scope.dealId,newStatus).then(function(data){
					if(!data.isValidated && (DealStatusEnum[newStatus] > DealStatusEnum[$scope.deal.dealStatus]) && news== current){
						var messageToShow = "Please check that you have saved the required fields to realize this operation";
						var popupType = popupTypesEnum.WARNING;
						addFieldsForStatusChanging(newStatus);
					}else{
						changeDealStatusCallbk(newStatus);
					}
				})
			}
		});
	}
	
	
	/** Get impactId Url Params**/
	$scope.getImpactId = function(){
		var params = $location.search();
		if(params && params.impactId){
			return params.impactId;
		}
		return null;
	};
	
	/** Get financialId Url Params**/
	$scope.getFinancialId = function(){
		var params = $location.search();
		if(params && params.financialId){
			return params.financialId;
		}
		return null;
	};
	
	/** show Investement **/
	$scope.checkCondition = function(){
		dealFactory. getDealById($scope.dealId).then(function(data){
			$scope.deal = data;
			if(data.dealStatus == "IN_PORTFOLIO" || data.dealStatus == "EXITED"){
				RedirectionFactory.redirectToInvestementCashflows($scope.dealId);
				location.reload();
			}
			else{
				var msg  = "The deal status is not IN PORTFOLIO !";
				var type = popupTypesEnum.WARNING;
				$uibModal.open({
			        templateUrl: 'changeDealStatus.html',
			        backdrop : false,
			        windowClass: 'modal-1',
			        resolve : {
			        	messageToShow: function(){
				        	return msg;
				        },
						popupType: function(){
							return type;
						},
						newStatus: function(){
							return null;
						},
						showReasonOfRejection : function(){
							return null;
						}
			        },
			        controller : 'changeDealStatusController',
			      });
			}
				
		})
	}
	
});