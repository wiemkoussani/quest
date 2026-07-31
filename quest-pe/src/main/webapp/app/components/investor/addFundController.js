app.controller('addFundController',function($scope,$uibModalInstance,$timeout,fundToEdit,Investor,$stateParams,AfricinvestEntity){
	
	
	/**	Stop key propagation **/
	document.onkeypress = stopRKey;
	
	function stopRKey(evt) { 
		var evt = (evt) ? evt : ((event) ? event : null); 
		var node = (evt.target) ? evt.target : ((evt.srcElement) ? evt.srcElement : null); 
		if ((evt.keyCode == 13) && (node.nodeName=="INPUT")) 
			return false; 
	}; 
	
	
	/** Initialization **/
	var africinvestEntityFactory = new AfricinvestEntity() ; 
	var investorFactory = new Investor() ; 
	investorFactory.getFundRaisingParameters($stateParams.profileId).then(function(data){
		$scope.fundRaisingParameters = data ;
		if($stateParams.profileId){
			var investor = $scope.fundRaisingParameters.investors.filter(function(entity){
				if(entity.id == $stateParams.profileId)
					return entity ; 
			}) 
			$scope.fund.investor = investor[0] ;
		}
	})
	
	if (fundToEdit){
		$scope.title = "Edit fund";
		$scope.fund = fundToEdit;
	}
	else{
		$scope.title = "Add fund";
		$scope.fund = {};
		$scope.fund.todoItems=[];
	}
	
	/***	refresh Source***/
	$scope.sourceList = []
	$scope.refreshSourceList = function(word){
		$scope.sourceList = [];
		if(word){
			$scope.showSourceLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds(word).then(function(data){
				$scope.sourceList = data ;
				$timeout(function(){					
					$scope.showSourceLoader = false ;
				},1700);
			})
		}
	}
	
	
	/***	Cancel 	***/
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	/***	to be draggable		***/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	/***	Save 	***/
	$scope.save = function(){
		$uibModalInstance.close($scope.fund);
	}

	/** Add Item To Do list **/
    $scope.addItem = function(event) {
    	if(event == 13 && $scope.nextAction) {
    		if($scope.editItemList){
    			$scope.makeEdition();
    		}
    		else {    			
    			$scope.fund.todoItems.push({action:$scope.nextAction,done:false});
    			$scope.nextAction  = '';
    		}
    	}
    }
  
    /** Check All todoItems **/
    $scope.selectAllItem = function(){
    	 $scope.markAll =  !$scope.markAll ;
    	$scope.fund.todoItems = $scope.fund.todoItems.filter(function(item){
    		item.done = $scope.markAll ;
    		return item ;
    	});
    }
    
    /** Count selected todoItems **/
    $scope.remains = function() {
    	var checkedtodoItems = $scope.fund.todoItems.reduce(function(count,item){
    		if(item.done)    		
    			count += 1;
    		return count ;
    	},0);
    	
    	if(checkedtodoItems == $scope.fund.todoItems.length)
    		$scope.markAll = true ;
    	else 
    		$scope.markAll = false ;
    	
    	return checkedtodoItems ;
    }
    
    /** Edit item in todoItems **/
    $scope.editItem = function(idx) {
    	$scope.indexItem = idx ;
    	$scope.nextAction = $scope.fund.todoItems[$scope.indexItem].action;
    	$scope.editItemList = true ;
    }
    
    /** Make Edition of Item **/
    $scope.makeEdition = function() {
    	$scope.fund.todoItems[$scope.indexItem].action = $scope.nextAction ;
    	$scope.nextAction = "";
    	$scope.editItemList = false ;
    	$scope.indexItem = 0 ;
    }
    
    /** Clear Selected todoItems **/
    $scope.clearItems = function () {
    	$scope.fund.todoItems = $scope.fund.todoItems.filter(function(item){
    		if (item.done == false)
    			return item ;
    	});
    }

})