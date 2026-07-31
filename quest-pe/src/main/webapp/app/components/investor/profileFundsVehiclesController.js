app.controller("profileFundsVehiclesController",function($scope,$uibModal,Investor,NotificationMsg){
	
	var investorFactory = new Investor();
	var currentPage = 1;
	var itemsPerPage = 20;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.vehiclesColumnDefs=[
		{
			field: 'name',
			headerCellLabel :'Name',
			minWidth:'140'
		},
		{
			field: 'type.value',
			displayName:'Type',
			headerCellLabel: 'Type',
			minWidth:'150'
		}	
		];
		
		$scope.showGrid = false ;
		$scope.refreshGrid = function(page,itemsPerPage){
			$scope.loaderPage = true ;
			investorFactory.getVehiclesByInvestorId ($scope.investorId,page,itemsPerPage).then(function(data){
				$scope.data = data.results;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage);
						},
						itemsPerPage : itemsPerPage
				}
				$scope.showGrid=true ;
				$scope.loaderPage = false;
			});
		}
		
		$scope.refreshGrid(currentPage, itemsPerPage) ;
		
		$scope.vehiclesOptions = {
				edit : function(entity){
					$scope.addVehicle(entity);
				},
				add : function () {
					$scope.addVehicle();
				},
				remove : function(row){
					investorFactory.verifieFundShareholdingAndVehicleExistence(row.id).then(function(data){
					if(!data.exist){
						var message="Do you really want to delete this vehicle ?";
						var popupType = popupTypesEnum.CONFIRMATION;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertInvestorList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertInvestorListController',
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
		    				investorFactory.removeVehicle(row.id).then(function(data){
		    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage,$scope.sortParam) ;
		    				})
		    			})
						}else{
							var message="This vehicle can not be deleted!";
							var popupType = popupTypesEnum.WARNING;
			    			var modalInstance = $uibModal.open({
			    				templateUrl: 'alertInvestorList.html',
			    				backdrop : false,
			    				windowClass: 'modal-1',
			    				controller : 'alertInvestorListController',
			    				resolve :{
			    					message:function(){
			    						return message;
			    					},
			    					popupType: function(){
			    						return popupType;
			    					},
			    				}
			    			});
						}
	    			})
	    		},
				scrollable:true,
				title : "vehicles",
				content : "vehicle"
		}
		
		
		/**		Add Vehicle Modal	 **/
		$scope.addVehicle = function(vehicle){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addVehicle.html',
		        backdrop : false,
		        resolve : {
			        vehicleToEdit : function(){
			        	return angular.copy(vehicle);
			        },
			        investorId : function(){
			        	return $scope.investorId;
			        }
		        },
		        windowClass: 'modal-1',
		        controller : 'addVehicleController',
		      });
			
			modalInstance.result.then(function(resultVehicle){
				$scope.refreshGrid(1,itemsPerPage) ;
				NotificationMsg.successMsg('Success','Vehicle saved successfully');
			})
	    };
});