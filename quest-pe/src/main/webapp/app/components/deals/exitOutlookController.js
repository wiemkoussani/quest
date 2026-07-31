app.controller('exitOutlookController',function($scope,$uibModal,NotificationMsg,Deal){
	
	/** Tmp Static Quarter **/
	
	var dealFactory = new Deal();
	$scope.dealId = $scope.getId();
	$scope.exit = {};
	$scope.exit.nextStep = [];
	$scope.expectedExit = ['Q1','Q2','Q3','Q4'];
	$scope.exit.active = false ;
	$scope.setData = function(){
		if($scope.exit.active == false){
			$scope.exit = {};
			$scope.exit.active = false ;
			$scope.exit.nextStep = [];
		}
	}
	
	$scope.reputationFroalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
		    placeholderText: '',
		    events : {
		        'froalaEditor.initialized' : function(e, editor) {
		        	 $scope.$watch("exit.active",function(){
		        		 if(!$scope.exit.active){
		        			 editor.edit.off();
		        		 }else{
		        			 editor.edit.on()
		        		 }
		        	    },true);
		        }
		      }
	}
		
	/**	Stop key propagation **/
	function stopRKey(evt) { 
		var evt = (evt) ? evt : ((event) ? event : null); 
		var node = (evt.target) ? evt.target : ((evt.srcElement) ? evt.srcElement : null); 
		if ((evt.keyCode == 13) && (node.nodeName=="INPUT")) 
			return false; 
	}; 
	document.onkeypress = stopRKey;
	
	$scope.exit.dateStartProcess = (new Date()).setHours(0,0,0,0);
	$scope.years  = [];
	$scope.getYears = function(){
		var year = 2027;
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears();
	$scope.save = function(){
		dealFactory.saveExitOutlook($scope.dealId,$scope.exit).then(function(data){
			NotificationMsg.successMsg('Success','Exit Outlook was successfully saved');
		})
	}
	
	dealFactory.getExitTypes().then(function(data){
		$scope.expectedExitType = data;
	})
	
	dealFactory.getExitOutlook($scope.dealId).then(function(data){
		if(data.id != undefined)
			$scope.exit = data;
	})
	
	/** Add Item To Do list **/
    $scope.items = [] ;
    $scope.addItem = function(event) {
    	if(event == 13 && $scope.nextStep) {
    		if($scope.editItemList){
    			$scope.makeEdition();
    		}
    		else {   
    			$scope.exit.nextStep.push({action:$scope.nextStep,done:false});
    			$scope.nextStep  = '';
    		}
    	}
    }
  
    /** Check All items **/
    $scope.selectAllItem = function(){
    	$scope.markAll =  !$scope.markAll ;
    	$scope.exit.nextStep = $scope.exit.nextStep.filter(function(item){
    		item.done = $scope.markAll ;
    		return item ;
    	});
    }
    
    /** Count selected items **/
    $scope.remains = function() {
    	var checkedItems = $scope.exit.nextStep.reduce(function(count,item){
    		if(item.done)    		
    			count += 1;
    		return count ;
    	},0);
    	
    	if(checkedItems == $scope.exit.nextStep.length)
    		$scope.markAll = true ;
    	else 
    		$scope.markAll = false ;
    	
    	return checkedItems ;
    }
    
    /** Edit item in items **/
    $scope.editItem = function(idx) {
    	$scope.indexItem = idx ;
    	$scope.nextStep = $scope.exit.nextStep[$scope.indexItem].action;
    	$scope.editItemList = true ;
    }
    
    /** Make Edition of Item **/
    $scope.makeEdition = function() {
    	$scope.exit.nextStep[$scope.indexItem].action = $scope.nextStep ;
    	$scope.nextStep = "";
    	$scope.editItemList = false ;
    	$scope.indexItem = 0 ;
    }
    
    /** Clear Selected Items **/
    $scope.clearItems = function () {
    	$scope.exit.nextStep = $scope.exit.nextStep.filter(function(item){
    		if (item.done == false)
    			return item ;
    	});
    }
    
    $scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.exit[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.exit[field] = result;
		})
	}
});