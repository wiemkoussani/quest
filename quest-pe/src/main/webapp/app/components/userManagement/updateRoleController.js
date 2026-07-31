app.controller('updateRoleController',function($scope,$rootScope,Role,$timeout,$stateParams,NotificationMsg){
	
	if($rootScope.ShowSuccessNotification==true){
        $scope.loaderPage = true;
		$timeout(function(){
            NotificationMsg.successMsg('Success','Role saved');
            $rootScope.ShowSuccessNotification=false;
            $scope.loaderPage = false;
        },1000)
    }
	/*** initialization  	****/
	var roleToUpdate={};
	var roleOperations=[];
	$scope.operationsList=new Map();
	var roleId=$stateParams.roleId;
	var role = new Role();
	var chosenOperations=[];
	$scope.title="Edit Role";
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
	
	
	/***	get role by id 	***/
	var refresh=function(){
		role.getRole(roleId).then(function(data){
			roleToUpdate=data;
			$scope.roleName=roleToUpdate.roleDto;
			role.getOperations().then(function(data){
				$scope.operationsList=angular.fromJson(data);
				if (roleToUpdate.operations!= null){
					for (var i=0;i<roleToUpdate.operations.length;i++){
						chosenOperations.push(roleToUpdate.operations[i].operation);
						roleOperations.push($scope.operationsList[roleToUpdate.operations[i].operation]);
						if(roleToUpdate.operations[i].operation=='showContactModule'){
							$scope.contactDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showPipelineModule'){
							$scope.pipelineDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showPortfolioModule'){
							$scope.portfolioDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showFundModule'){
							$scope.fundDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showFundRaisingModule'){
							$scope.fundRaisingDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showInvestorModule'){
							$scope.investorDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showUserManagementModule'){
							$scope.userManagementDisabled=false;
						}
						if(roleToUpdate.operations[i].operation=='showParametersModule'){
							$scope.parametersDisabled=false;
						}
					}
				}
			})
		})
	}
	refresh();
	
	/***	add or remove operation	***/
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
	
	
	/***	save	***/
	 $scope.save = function(){
		$scope.loaderPage = true;
		roleToUpdate.roleDto=$scope.roleName;
//		roleToUpdate.operations=roleOperations;
		roleToUpdate.operations=[];
		for(var i=0; i < chosenOperations.length ; i++){
			var operation={};
			operation.operation=chosenOperations[i];
			roleToUpdate.operations.push(operation);
		}
		role.updateRole(roleToUpdate).then(function(data){
			$scope.loaderPage = false;
			NotificationMsg.successMsg('Notification','Role updated');
			
		})
	 }
	
	 $scope.cancel = function(){
		 refresh();
	 }
	 
	 $scope.checkMethod = function(operation){
		 return chosenOperations.includes(operation);
	 }
})