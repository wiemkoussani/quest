app.controller('alertsAndReceivablesReceivablesController',function($scope,$uibModal,$timeout, $location, Deal,Company,NotificationMsg){
	
	/***	Initialization 	***/
	var companyFactory = new Company() ;
	var dealFactory = new Deal();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.showFilterButton=false;
	$scope.displayReceivablesParam="all";
	$scope.allReceivablesSelected=true;
	$scope.previousReceivablesSelected=false;
	$scope.upcomingReceivablesSelected=false;
	$scope.dealId = getDealId();
	$scope.itemsPerPage = 20;
	
	$scope.showGrid = false ;
	$scope.refresh = function(page){
		$scope.showGrid = false ;
		$scope.loaderPage = true ;
		if($scope.dealId ){
			companyFactory.getReceivableList($scope.dealId,page,$scope.itemsPerPage,$scope.displayReceivablesParam).then(function(data){
				$scope.data = data.results ; 
				if($scope.data.length>0)
					$scope.showFilterButton=true;
				else
					$scope.showFilterButton=false;
				/***	define pagination option 	***/
	    		$scope.paginationOptions = {
	    				totalItems: data.count,
	    				getPage:function(newPage,pageSize){
	    					$scope.currentPage = newPage;
	    					$scope.refresh(newPage);
	    				},
	    				itemsPerPage : $scope.itemsPerPage
	    		};
				$scope.showGrid = true ;
				$scope.loaderPage = false ;
			}) 
		}
	}
	$scope.refresh(1) ;
	
	/***	initialize grid	Contacts   ***/
	$scope.columnDefs = [
	                     {
	                    	 field: 'fund.name',
	                    	 displayName: 'Fund',
	                    	 headerCellLabel : 'Fund',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
	                     {
	                 		field: 'company.shortName',
	                 	    headerCellLabel : 'Company',
	                 	    type : 'string',
	                 	    width:'10%',
	                 	 },
	                 	 {
	                    	 field: 'type.value',
	                    	 displayName: 'Type',
	                    	 headerCellLabel : 'Type',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
//	                     {
//	                    	 field: 'company.name',
//	                    	 displayName: 'Company',
//	                    	 headerCellLabel : 'Company',
//	                    	 type : 'string',
//	                    	 minWidth:'110'
//	                     },
	                     {
	                    	 field: 'currency.name',
	                    	 displayName: 'Currency',
	                    	 headerCellLabel : 'Currency',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
	                     {
	                    	 field: 'amount',
	                    	 headerCellLabel : 'Amount',
	                    	 type: 'string',
	                    	 cellTemplate : '<span class="cell-height center-item">'+
		  	    			   	'{{row.entity[col.field] | number}}'+
			  	    			   '</span>',
			  	    		minWidth:'100'
	                     },
	                     {
	                    	 field: 'validated',
	                    	 headerCellLabel : 'Validated',
	                    	 type : 'string',
	                    	 minWidth:'110'
	                     },
	                     {
	                    	 field: 'paid',
	                    	 headerCellLabel : 'Paid',
	                    	 type : 'string',
	                    	 minWidth:'100'
	                     },
	                     {
	                    	 field: 'invoiceDate',
	                    	 headerCellLabel : 'Date invoice',
	                    	 type: 'date',
	                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
	                    	 minWidth:'130'
	                     },
	                     {
	                    	 field: 'paymentDate',
	                    	 headerCellLabel : 'Date payment',
	                    	 type: 'date',
	                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
	                    	 minWidth:'140'
	                     },
	                     {
	                    	 field: 'description', 
	                    	 headerCellLabel : 'Description',
	                    	 type : 'string',
	                    	 minWidth:'130',
	         		         cellFilter: 'htmlToPlaintext',
	                     },
	                     ];
	
	$scope.options = { 
			edit : function(entity){
				$scope.addReceive(entity) ;
     		},
     		add : function () {
				$scope.addReceive()
			},
			remove : function(row){
				var message="Do you really want to delete this Receivable ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
    				resolve :{
    					message:function(){
    						return message;
    					},
    					popupType: function(){
    						return popupType;
    					},
    				}
    			});
    			modalInstance.result.then(function(){
    				dealFactory.removeReceivable(row.id).then(function(data){
    				$scope.showGrid = false ;
    				$scope.refresh($scope.currentPage) ;
    				})
    			})
				
			},
			scrollable:true,
			title : "receivables",
			content: "receivable",
			withFixedHeader: true,
     };
	
	/** Add Alerts Modal **/
	$scope.addReceive  = function(receivableToEdit){
		if($scope.dealId ){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addReceivable.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        resolve : {
			        dealId : function(){
			        	return $scope.dealId ;
			        },
			        receivableToEdit : function(){
			        	return angular.copy(receivableToEdit) ;
			        }
		        },
		        controller : 'addReceivableController'
			});
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.refresh(1) ;
					NotificationMsg.successMsg('Success','The receivable was successfully saved');
				}
			})
		}

    }
	
	$scope.getAllReceivables=function(){
		$scope.displayReceivablesParam="all";
		$scope.refresh(1,$scope.itemsPerPage,"all") ;
		$scope.allReceivablesSelected=true;
		$scope.previousReceivablesSelected=false;
		$scope.upcomingReceivablesSelected=false;
	}
	$scope.getPreviousReceivables=function(){
		$scope.displayReceivablesParam="previous";
		$scope.refresh(1,$scope.itemsPerPage,"previous") ;
		$scope.allReceivablesSelected=false;
		$scope.previousReceivablesSelected=true;
		$scope.upcomingReceivablesSelected=false;
	}
	$scope.getUpComingReceivables=function(){
		$scope.displayReceivablesParam="upComing";
		$scope.refresh(1,$scope.itemsPerPage,"upComing") ;
		$scope.allReceivablesSelected=false;
		$scope.previousReceivablesSelected=false;
		$scope.upcomingReceivablesSelected=true;
	}
});