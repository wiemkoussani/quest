app.controller('addFundRaisingController', function ($scope, $uibModalInstance,FundRaising,Fund,$uibModal, $timeout,entity,id,AfricinvestEntity){
	/**	Initialization **/
	$scope.dateOptions = {
			showWeeks:false
	}; 
	/***		initialization		***/
	/**	Initialization **/
	$scope.title = " Add Fund Raising Opportunity" ; 
	
	$scope.fundRaisingToSave = {};
	/**	Stop key propagation **/
	function stopRKey(evt) { 
		var evt = (evt) ? evt : ((event) ? event : null); 
		var node = (evt.target) ? evt.target : ((evt.srcElement) ? evt.srcElement : null); 
		if ((evt.keyCode == 13) && (node.nodeName=="INPUT")) 
			return false; 
	}; 
	document.onkeypress = stopRKey;
	
	$timeout(function(){
		$scope.draggableModal= {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	var africinvestFactory = new AfricinvestEntity();
	var fundFactory = new Fund();
	var fundRaisingFactory = new FundRaising();
	$scope.fund = true;
	$scope.fundRaisingParameters = {} ;
	fundRaisingFactory.getFundRaisingParameters().then(function(data){
		$scope.fundRaisingParameters = data;
	});
	
	if(entity) {		
		$scope.fundRaisingToSave = entity;
		$scope.title = "Edit activity" ;
	}
	
	else if(id == -1){
		$scope.fund = !$scope.fund;
		$scope.fundRaisingToSave = {source : [],leadContacts : [],placementAgent : [], investors : undefined,temperature :undefined,fundRaisingStatus :undefined,fundName :undefined};
		$scope.fundRaisingToSave.todoItems = [];
	}else{
		$scope.fundRaisingToSave = {source : [],leadContacts : [],placementAgent : [], investors : undefined,temperature :undefined,fundRaisingStatus :undefined,fundName :undefined};
		$scope.fundRaisingToSave.todoItems = [];
		fundFactory.getFund(id).then(function(data){
			$scope.fundRaisingToSave.fundName = data;
		})
	}
	$scope.fundRaisingToSave.nextActionDate = (new Date()).setHours(0,0,0,0);
	
	/** save **/
	$scope.ok = function () {
		fundRaisingFactory.saveFundRaising($scope.fundRaisingToSave).then(function(data){
			$uibModalInstance.close(data);
			},function(error){
				console.log(error);
			});
    };
    
    $scope.doesExist = false;
    $scope.checkFundRaisingExistance = function(){
    	if($scope.fundRaisingToSave.fundName && $scope.fundRaisingToSave.investor){
    		fundRaisingFactory.getFundRaisingExistance($scope.fundRaisingToSave.fundName.id,$scope.fundRaisingToSave.investor.id).then(function(data){
    			if(data.exist>0){
    				$scope.doesExist = true;
    			}else{
    				$scope.doesExist = false;
    			}
    		})
    	}
    }
    /** Cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    };
    
    /** Add Item To Do list **/
    $scope.items = [] ;
    $scope.addItem = function(event) {
    	if(event == 13 && $scope.nextAction) {
    		if($scope.editItemList){
    			$scope.makeEdition();
    		}
    		else {    			
    			$scope.fundRaisingToSave.todoItems.push({action:$scope.nextAction,done:false});
    			$scope.nextAction  = '';
    		}
    	}
    }
  
    /** Check All items **/
    $scope.selectAllItem = function(){
    	$scope.markAll =  !$scope.markAll ;
    	$scope.fundRaisingToSave.todoItems = $scope.fundRaisingToSave.todoItems.filter(function(item){
    		item.done = $scope.markAll ;
    		return item ;
    	});
    }
    
    /** Count selected items **/
    $scope.remains = function() {
    	var checkedItems = $scope.fundRaisingToSave.todoItems.reduce(function(count,item){
    		if(item.done)    		
    			count += 1;
    		return count ;
    	},0);
    	
    	if(checkedItems == $scope.fundRaisingToSave.todoItems.length)
    		$scope.markAll = true ;
    	else 
    		$scope.markAll = false ;
    	
    	return checkedItems ;
    }
    
    /** Edit item in items **/
    $scope.editItem = function(idx) {
    	$scope.indexItem = idx ;
    	$scope.nextAction = $scope.fundRaisingToSave.todoItems[$scope.indexItem].action;
    	$scope.editItemList = true ;
    }
    
    /** Make Edition of Item **/
    $scope.makeEdition = function() {
    	$scope.fundRaisingToSave.todoItems[$scope.indexItem].action = $scope.nextAction ;
    	$scope.nextAction = "";
    	$scope.editItemList = false ;
    	$scope.indexItem = 0 ;
    }
    
    /** Clear Selected Items **/
    $scope.clearItems = function () {
    	$scope.fundRaisingToSave.todoItems = $scope.fundRaisingToSave.todoItems.filter(function(item){
    		if (item.done == false)
    			return item ;
    	});
    }
    
    /***	add Other Company	***/
    $scope.addOtherCompany = function () {
    	var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addOtherCompanyController',
	      });
    	modalInstance.result.then(function(result){
			if(result){
				$scope.otherCompany={
						name : result.name,
						id : result.id,
						type : 'OTHER_COMPANY'

				};
				$scope.fundRaisingToSave.source.push($scope.otherCompany);
				$scope.fundRaisingParameters.sources.push($scope.otherCompany);
			}
		})
		
    }
    /***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.contact={
						name : result.firstName+' '+result.lastName,
						id : result.id,
						type : 'CONTACT'

				};
				if(field == "source"){
					$scope.fundRaisingToSave.source.push($scope.contact);
				}else if(field == "leadContacts"){
					$scope.fundRaisingToSave.leadContacts.push(result);
				}
			}
		})
	}
	$scope.fnControl = [$scope.addSummarizedContact,$scope.addOtherCompany] ;
	
	 //***	refresh investor ****
	$scope.refreshInvestorParameters = function(word){
		$scope.investors =[];
		if(word){
			$scope.showInvestorSpinner = true ;
			africinvestFactory.getInvestors(word).then(function(data){
				$scope.investors = data;
				$timeout(function(){
					$scope.showInvestorSpinner = false ;
				},1500);
			})
		}
	} 
	
	 //***	refresh source ****
	$scope.refreshSourceParameters = function(word){
		$scope.sources =[];
		if(word){
			console.log("word==>",word);
			$scope.showSourceSpinner = true ;
			africinvestFactory.getUsers(word).then(function(data){
				$scope.sources = data;
				$timeout(function(){
					$scope.showSourceSpinner = false ;
				},1500);
			})
		}
	} 
	
	 //***	refresh Lead Contact ****
	$scope.refreshContactLeadParameters = function(word){
		$scope.contacts =[];
		if(word){
			$scope.showContactSpinner = true ;
			africinvestFactory.getContacts(word).then(function(data){
				$scope.contacts = data;
				$timeout(function(){
					$scope.showContactSpinner = false ;
				},1500);
			})
		}
	} 
	$scope.refreshOtherCompaniesContactsParameters = function(word,idx){
		if(word){
			$scope.showPlacementAgentLoader = true ;
			africinvestFactory.getFoundOtherCompaniesContacts(word).then(function(data){
				$scope.placementAgent =[];
				$scope.placementAgent = data;
				$timeout(function(){
					$scope.showPlacementAgentLoader = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showSpinner = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showSpinner = false ;
				},1500);
			})
		}
	} 
})