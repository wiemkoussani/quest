app.controller('coInvestorsController',function($scope,$uibModal,$location,Company,NotificationMsg){
	
	/***	Initialization 	***/
	var companyFactory = new Company() ;
	
	$scope.refresh = function(){
		if($scope.dealId){
			$scope.loaderPage = true ;
			$scope.showGrid = false ;
			companyFactory.getCoInvestorList($scope.dealId).then(function(data){
				$scope.DataInvestors = data ;
				$scope.showGrid = true; 
				$scope.loaderPage = false ;
			})
		}
	}
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	$scope.dealId = getDealId();
		
	$scope.refresh() ;

	
	/**** Co-investors ****/
	$scope.columnDefsInvestors = [
         {
        	 field: 'name.name',
        	 displayName: 'Name',
        	 headerCellLabel : 'Name',
        	 type : 'string',
        	 minWidth:'110'
         },
         {
        	 field: 'currency.name',
        	 displayName: 'Currency',
        	 headerCellLabel : 'Currency',
        	 type : 'string',
        	 minWidth:'120'
         },
         {
        	 field: 'amount',
        	 headerCellLabel : 'Amount',
        	 type: 'number',
        	 cellTemplate : '<span class="cell-height center-item">'+
	  	    			   	'{{row.entity[col.field] | number}}'+
	  	    			   '</span>',
	  	     minWidth:'100',
         },
         {
        	 field: 'instrument',
        	 displayName: 'Instrument',
        	 headerCellLabel : 'Instrument',
        	 type : 'string',
        	 minWidth:'100'
         },
         {
        	 field: 'sourcedBy',
        	 displayName: 'Sourced by',
        	 headerCellLabel : 'Sourced by',
        	 type : 'string',
        	 minWidth:'100'
         }
//         {
//        	 field: 'reasonOfRejection',
//        	 displayName: 'Reason Of Rejection',
//        	 headerCellLabel : 'Reason Of Rejection',
//        	 type : 'string',
//        	 minWidth:'100'
//         }
	];
	
	$scope.options = { 
     		edit : function(entity){
     			$scope.addCoInvestor(entity) ;
     		},
     		add : function () {
     			$scope.addCoInvestor();
     		},
     		remove : function(row){
				var message="Do you really want to delete this Co-Investor ?";
				var modalInstance = $uibModal.open({
		    		templateUrl: 'alertDeleteDeal.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertDeleteDealController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    			}
		    		}
		    	});
				modalInstance.result.then(function(){
					companyFactory.removeCoInvestor(row.id).then(function(){
						$scope.refresh();
					});
				});
    		},
     		scrollable:true,
     		title: "co-investors" ,
     		content: "co-investor"
     };
	
	$scope.addCoInvestor = function(coInvestorToEdit){
		if($scope.dealId){
			var modalInstance = $uibModal.open({
				templateUrl: 'addCoInvestor.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addCoInvestorController',
	        resolve : {
		        dealId : function(){
		        	return $scope.dealId ;
		        },
		        coInvestorToEdit : function(){
		        	return angular.copy(coInvestorToEdit) ;
		        }
	        },
			});
			
		modalInstance.result.then(function(result){
			if(result){
				$scope.refresh() ;
				NotificationMsg.successMsg('Success','The co-investor was successfully saved');
			}
		})
		}
	}
});