app.controller('addRoleController',function($scope,$rootScope,Role,NotificationMsg,$uibModal){
	$scope.title="Add Role";
	var newRole={};
	var roleOperations=[];
	var operationsList=new Map();
	var role = new Role();
	var chosenOperations=[];
	var contactOperations=['addCompany','addContact','addRelation','exportContactsToExcel','removeContact','importContactsFromExcel','addActivity','removeActivity'];
	var pipelineOperations=['addDeal','exportDealsToExcel','removeDeal'];
	var portfolioOperations=['addActionPlan','addAlert','addReceivable','exportActionPlansToExcel','importPortfolioCompaniesFromExcel','editPortfolioCompanies'];
	var fundOperations=['addFund','addFundCashflow','exportFundPortfolioToExcel','removeFund','exportFundCashflowToExcel','removeFundCashflow'];
	var fundRaisingOperations=['addFundRaising','addEvent','removeFundRaising','exportFundRaisingToExcel','removeEvent'];
	var investorOperations=['addInvestor','removeInvestor','exportInvestorsToExcel','importInvestorsFromExcel'];
	var userManagementOperations=['addRole','addUser','updateProfile','editRole','addPortalInvestor','removeRole','removeUser','addPortalCompany'];
	var parametersOperations=['editParameters','removeParameters','addParameters'];
	$scope.contactDisabled=true;
	$scope.pipelineDisabled=true;
	$scope.portfolioDisabled=true;
	$scope.fundDisabled=true;
	$scope.fundRaisingDisabled=true;
	$scope.investorDisabled=true;
	$scope.userManagementDisabled=true;
	$scope.parametersDisabled=true;
	
	
	role.getOperations().then(function(data){
		operationsList=angular.fromJson(data);
	})
	
	
	$scope.addOrRemoveOperation = function(operation){
		var isAdded=1;
		for(var i=0; i < chosenOperations.length ; i++){
			if (chosenOperations[i]==operation){
				chosenOperations.splice(i,1);
				isAdded=0;
				break;
			}
		}
			if (isAdded==1){
				chosenOperations.push(operation);
			}
		if(operation=='showContactModule'){
			if(isAdded==1){
				$scope.contactDisabled=false;
			}else{
				$scope.contactDisabled=true;
				for(var i=0; i < contactOperations.length ; i++){
					if(chosenOperations.includes(contactOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(contactOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showPipelineModule'){
			if(isAdded==1){
				$scope.pipelineDisabled=false;
			}else{
				$scope.pipelineDisabled=true;
				for(var i=0; i < pipelineOperations.length ; i++){
					if(chosenOperations.includes(pipelineOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(pipelineOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showPortfolioModule'){
			if(isAdded==1){
				$scope.portfolioDisabled=false;
			}else{
				$scope.portfolioDisabled=true;
				for(var i=0; i < portfolioOperations.length ; i++){
					if(chosenOperations.includes(portfolioOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(portfolioOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showFundModule'){
			if(isAdded==1){
				$scope.fundDisabled=false;
			}else{
				$scope.fundDisabled=true;
				for(var i=0; i < fundOperations.length ; i++){
					if(chosenOperations.includes(fundOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(fundOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showFundRaisingModule'){
			if(isAdded==1){
				$scope.fundRaisingDisabled=false;
			}else{
				$scope.fundRaisingDisabled=true;
				for(var i=0; i < fundRaisingOperations.length ; i++){
					if(chosenOperations.includes(fundRaisingOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(fundRaisingOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showInvestorModule'){
			if(isAdded==1){
				$scope.investorDisabled=false;
			}else{
				$scope.investorDisabled=true;
				for(var i=0; i < investorOperations.length ; i++){
					if(chosenOperations.includes(investorOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(investorOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showUserManagementModule'){
			if(isAdded==1){
				$scope.userManagementDisabled=false;
			}else{
				$scope.userManagementDisabled=true;
				for(var i=0; i < userManagementOperations.length ; i++){
					if(chosenOperations.includes(userManagementOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(userManagementOperations[i]),1)
					}
				}
			}
		}
		if(operation=='showParametersModule'){
			if(isAdded==1){
				$scope.parametersDisabled=false;
			}else{
				$scope.parametersDisabled=true;
				for(var i=0; i < parametersOperations.length ; i++){
					if(chosenOperations.includes(parametersOperations[i])){
						chosenOperations.splice(chosenOperations.indexOf(parametersOperations[i]),1)
					}
				}
			}
		}
	}
	
	 $scope.save = function(){
		 if(chosenOperations.length == 0){
			 var modalInstance = $uibModal.open({ 
				    templateUrl: 'addRoleWarning.html',
					backdrop : false,
					windowClass: 'modal-1',
					controller : 'addRoleWarningController',
			  });
		 }
		if($scope.roleName!="" && chosenOperations.length>0)
		{
			newRole.roleDto=$scope.roleName;
			newRole.operations=[];
			for(var i=0; i < chosenOperations.length ; i++){
				var operation={};
				operation.operation=chosenOperations[i];
				newRole.operations.push(operation);
			}
//			newRole.operations=roleOperations;
			role.saveNewRole(newRole).then(function(data){
				$rootScope.ShowSuccessNotification=true;
				link = "userManagementIndex.html#/updateRole/"+data.id;
			    location.href = link;
			});
		}
	 }
	 
	 $scope.cancel = function(){
		 newRole={};
		 $scope.roleName="";
		 $scope.operationsList={}; // to add in save
	 }
	 
		$scope.validateRoleName = function(){
			if($scope.roleName){
				role.testRoleValidation($scope.roleName).then(function(data){
					if(data['alreadyExists']==true){
						$scope.roleAlreadyExists=true;
					}
					else{
						$scope.roleAlreadyExists=false;
					}
			
				});
			}
		}
		
		$scope.checkMethod = function(operation){
			 return chosenOperations.includes(operation);
		 }
})