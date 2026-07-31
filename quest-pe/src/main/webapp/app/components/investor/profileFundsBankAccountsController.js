app.controller("profileFundsBankAccountsController",function($scope,$uibModal,Investor,NotificationMsg){
	
	var investorFactory = new Investor();
	$scope.itemsPerPage = 20;
	$scope.banksColumnDefs=[
		{
			field : 'fundRaising.fundName.name',
			displayName:'Fund name',
		    headerCellLabel :'Fund name',
		    minWidth:'120'
		},
		{
			field : 'fundRaising.vehicle.name',
			displayName:'Vehicle',
		    headerCellLabel :'Vehicle',
		    minWidth:'120'
		},	
		{
			field : 'beneficiaryName',
		    headerCellLabel :'Beneficiary name',
		    minWidth:'150'
		},
		{
			field : 'beneficiaryBank',
		    headerCellLabel :'Benificiary bank',
		    minWidth:'145'
		},
		{
			field : 'accountNumber',
		    headerCellLabel :'Account number',
		    type : 'number',
		    minWidth:'145'
		},
		{
			field : 'adress',
		    headerCellLabel :'Bank\'s adress',
		    type : "string",
		    minWidth:'140',
	        cellFilter: 'htmlToPlaintext',
		},
		{
			field : 'codeSWIFT',
		    headerCellLabel :'Code SWIFT',
		    minWidth:'140'
		},
		];

		$scope.showGrid=false ;
		$scope.refreshGrid = function(page,itemsPerPage){
			$scope.loaderPage = true;
			investorFactory.getBankAccountByInvestorId($scope.investorId,page,itemsPerPage).then(function(data){
				$scope.data = data.results;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage){
							$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
						},
						itemsPerPage : itemsPerPage
				}
				$scope.loaderPage = false;
				$scope.showGrid=true ;
			})
		}
		
		$scope.refreshGrid(1,$scope.itemsPerPage) ;

	
		$scope.banksOptions= {
				edit : function(entity){
					$scope.addBank(entity);
				},
				add : function () {
					$scope.addBank();
				},
				scrollable:true,
				title : "accounts",
				content : "account"
		}
		
		
		$scope.addBank = function(bank){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addBank.html',
		        backdrop : false,
		        resolve : {
		        	bankToEdit : function(){
		        		return angular.copy(bank);
		        	},
			        investorId : function(){
			        	return $scope.investorId;
			        }
		        },
		        windowClass: 'modal-1',
		        controller : 'addBankController',
		      });
			
			modalInstance.result.then(function(resultBank){
				$scope.refreshGrid(1,$scope.itemsPerPage);
				NotificationMsg.successMsg('Success','Bank account saved successfully');
			})	
		}
});