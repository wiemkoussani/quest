'use strict';
var app=angular.module('africinvestParametersApp',
[
	'ui.bootstrap',
	'ngAnimate',
	'ui.select',
	'ngResource',
	'ui.router',
	'ngSanitize',
	'ui.mask',
	'ui.tree',
	'angularNotify'
])
.value('ROOT', '/africinvest-erp/')
.service('authInterceptor', function($q,ROOT) {
    var service = this;

    service.responseError = function(response) {
        if (response.status == 401){
            window.location = ROOT + "login.html";
        }
        return $q.reject(response);
    };
})
.config(['$httpProvider', function($httpProvider) {
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appParamatersController',function($scope,$timeout,$uibModal,$window,ConfigurationTree,Tree,User,NotificationMsg,$location){
	
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
//		 	$window.sessionStorage.clear();
		    $window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	 
	$scope.state  = false ;	
	$scope.items = [true,true,true,true,true,true,true,true,false,true];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	$scope.showContacts = false;
	 $scope.showPipeline = false;
	 $scope.showPortfolio = false;
	 $scope.showFund = false;
	 $scope.showFundRaising = false;
	 $scope.showInvestor = false;
	 $scope.showUserManagement = false;
	 $scope.showParameters = false;
	 $scope.showOutlook= false;
	 $scope.showCalendar=false;
		$scope.roles=[];
		$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
		if($scope.roles==null){
			$scope.roles=JSON.parse(localStorage.getItem('roles'));
		}
		for(var i = 0; i<$scope.roles.length;i++){
			if($scope.roles[i]=="showContactModule"){
				$scope.showContacts=true;
			}
			if($scope.roles[i]=="showPipelineModule"){
				$scope.showPipeline=true;
			}
			if($scope.roles[i]=="showPortfolioModule"){
				$scope.showPortfolio=true;
			}
			if($scope.roles[i]=="showFundModule"){
				$scope.showFund=true;
			}
			if($scope.roles[i]=="showFundRaisingModule"){
				$scope.showFundRaising=true;
			}
			if($scope.roles[i]=="showInvestorModule"){
				$scope.showInvestor=true;
			}
			if($scope.roles[i]=="showUserManagementModule"){
				$scope.showUserManagement=true;
			}
			if($scope.roles[i]=="showParametersModule"){
				$scope.showParameters=true;
			}
			if($scope.roles[i]=="showOutlookModule"){
				$scope.showOutlook=true;
			}
			if($scope.roles[i]=="showCalendarModule"){
				$scope.showCalendar=true;
			}
		}
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
		$timeout(function(){
			$scope.$broadcast('refreshGrid', $scope.state);
		},200)
	}
	/** user Name **/
	$scope.user={};
	var userFactory = new User();
	userFactory.getUser().then(function(data){
		$scope.user=data;
		if($scope.user.imageDto != null){
			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName;
		}
		else {
			$scope.user.imageDto={};
			$scope.user.imageDto.path="../files/matureman1.png";
		}
	})
	
	/***	Nodes structure 	***/
	var t=0;//defines the index of ngmodel Array in the multilevel nodes
	
	/*** Nodes will be sent to the dataBase ***/
	var nodeStructure = Tree.getNodesStructure();
	$scope.nodeDataBase = nodeStructure.nodeDataBase ;
	$scope.nodeDataBaseSector = nodeStructure.nodeDataBaseSector;
	$scope.nodeDataBaseGroup = nodeStructure.nodeDataBaseGroup;
	$scope.nodeDataBaseIndustry = nodeStructure.nodeDataBaseIndustry;
	$scope.nodeDataBaseSubIndustry = nodeStructure.nodeDataBaseSubIndustry;
	$scope.nodeDataBaseCurrency = nodeStructure.nodeDataBaseCurrency;
	$scope.nodeDataBaseOffice = nodeStructure.nodeDataBaseOffice;
	$scope.nodeDataBaseForex = nodeStructure.nodeDataBaseForex;
	$scope.nodeDataBaseRate = nodeStructure.nodeDataBaseRate;
	$scope.nodeDataBaseRegion = nodeStructure.nodeDataBaseRegion;
	$scope.nodeDataBaseCountry = nodeStructure.nodeDataBaseCountry;
	$scope.nodeDataBaseSubRegion = nodeStructure.nodeDataBaseSubRegion;
	$scope.nodeDataBaseInvestementType = nodeStructure.nodeDataBaseInvestementType;
	$scope.nodeDataBaseFinancialType = nodeStructure.nodeDataBaseFinancialType;
	$scope.nodeDataBaseOrderedParameter = nodeStructure.nodeDataBaseOrderedParameter ;
	
	/*** Nodes will be pushed to the local data model==> $scope.data ***/
	$scope.n = nodeStructure.n;
	$scope.checkNode = nodeStructure.checkNode;
	$scope.date = nodeStructure.date;
	$scope.rateForex = nodeStructure.rateForex;
	$scope.nodeReferenceCurrency = nodeStructure.nodeReferenceCurrency;
	$scope.parentNode = nodeStructure.parentNode;
	$scope.region = nodeStructure.region;
	$scope.subRegion = nodeStructure.subRegion;
	$scope.sector = nodeStructure.sector;
	$scope.group = nodeStructure.group;
	$scope.industry = nodeStructure.industry;
	$scope.financialType = nodeStructure.financialType;
	//$scope.hotDeal = nodeStructure.hotDeal;
	/**	Initialistion	**/
	var configurationTreeFactory = new ConfigurationTree();
	var forexIndex;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	/***	refresh  ***/
	$scope.refresh = function(){
		$scope.data = Tree.getTreeStructure();
		$scope.tree = [];
		configurationTreeFactory.getConfigurationTree().then(function(data){
			$scope.tree = data ;
			var j = 0;
			forexIndex = $scope.data.length-1;
			while(j<$scope.data.length){
				for(var k = 0;k < $scope.data[j].nodes.length;k ++){
					var node = $scope.data[j].nodes[k];
					if(node.code == 'referenceCurrency'){
						for(var i = 0;i < $scope.tree['currencies'].length; i++) {
							nodeStructure = Tree.getNodesStructure();
								if($scope.tree['currencies'][i].reference == true){
									$scope.nodeReferenceCurrency.id = $scope.tree['currencies'][i].id;
									$scope.nodeReferenceCurrency.name = $scope.tree['currencies'][i].name;
									$scope.nodeReferenceCurrency.index = i;
									$scope.checkNode.etat = true;
								}
							$scope.checkNode.index = i;
							$scope.checkNode.title = $scope.tree['currencies'][i].name;
							$scope.checkNode.id = $scope.tree['currencies'][i].id;
							node.nodes.push($scope.checkNode);
							$scope.checkNode = nodeStructure.checkNode;
						}	
					}
					var dataNode = $scope.tree[node.code];
					if(dataNode != null){
						if(node.code == 'currencies'){
							for (var i = 0;i < dataNode.length;i ++) {
								nodeStructure = Tree.getNodesStructure();
								$scope.n.title = dataNode[i].name;
								$scope.n.id = dataNode[i].id;
								$scope.n.index = i;
								$scope.n.codeParent = node.code;
								node.nodes.push($scope.n);
								$scope.n = nodeStructure.n;
							}
						}else if(node.code == 'offices'){
							for (var i = 0;i < dataNode.length;i ++) {
								nodeStructure = Tree.getNodesStructure();
								$scope.n.title = dataNode[i].officeName;
								$scope.n.id = dataNode[i].id;
								$scope.n.index = i;
								$scope.n.codeParent = node.code;
								node.nodes.push($scope.n);
								$scope.n = nodeStructure.n;
							}
						}else if(node.code == 'financialType'){
							for (var i = 0;i < dataNode.length;i ++) {
								nodeStructure = Tree.getNodesStructure();
								$scope.financialType.title = dataNode[i].value;
								$scope.financialType.id = dataNode[i].id;
								$scope.financialType.index = i;
								$scope.financialType.codeParent = node.code;
								$scope.financialType.isFinancial = true;
								$scope.financialType.Status = true;
								$scope.financialType.reduced = dataNode[i].reduced;
								node.nodes.push($scope.financialType);
								$scope.financialType = nodeStructure.financialType;
							}
						}
						else if(node.code == 'hotDeal' || node.code== 'temperature'){
								for (var i = 0;i < dataNode.length;i ++) {
								nodeStructure = Tree.getNodesStructure();
								$scope.nodeDataBaseOrderedParameter.title = dataNode[i].value;
								$scope.nodeDataBaseOrderedParameter.value = dataNode[i].value;
								$scope.nodeDataBaseOrderedParameter.rank = dataNode[i].rank;
								$scope.nodeDataBaseOrderedParameter.id = dataNode[i].id;
								$scope.nodeDataBaseOrderedParameter.index = i;
								if(node.code == 'hotDeal')
									$scope.nodeDataBaseOrderedParameter.isHotDeal = true;
								if(node.code == 'temperature')
									$scope.nodeDataBaseOrderedParameter.isTemperature = true;									
								$scope.nodeDataBaseOrderedParameter.Status = true;
								node.nodes.push($scope.nodeDataBaseOrderedParameter);
								$scope.nodeDataBaseOrderedParameter = nodeStructure.nodeDataBaseOrderedParameter;
							}
						}
						else if(node.code == 'investementCashflowType'){
							for (var i = 0;i < dataNode.length;i ++) {
								nodeStructure = Tree.getNodesStructure();
								$scope.n.title = dataNode[i].code;
								$scope.n.description = dataNode[i].description;
								$scope.n.sign = dataNode[i].sign;
								$scope.n.type = dataNode[i].type;
								$scope.n.instrument = dataNode[i].instrument;
								$scope.n.id = dataNode[i].id;
								$scope.n.index = i;
								$scope.n.isCashflow = true;
								$scope.n.Status = true;
								$scope.n.codeParent = node.code;
								node.nodes.push($scope.n);
								$scope.n = nodeStructure.n;
							}
						}
						else if(node.code == 'forex'){
							for (var i = 0;i < dataNode.length;i ++) {							
									nodeStructure = Tree.getNodesStructure();
									var date = new Date(dataNode[i].date);
									$scope.date.title = ('0' + date.getDate()).slice(-2)
									+ '-' + ('0' + (date.getMonth() + 1)).slice(-2)
									+ '-' + date.getFullYear();
									$scope.date.currency = dataNode[i].currency;
									$scope.date.index = i;
									$scope.date.id = dataNode[i].id;
									for (var a = 0;a < dataNode[i].rates.length;a ++) {
										nodeStructure = Tree.getNodesStructure();
										if(dataNode[i].rates[a].currency.active){
											$scope.rateForex.title = dataNode[i].rates[a].currency.name+'   '+dataNode[i].rates[a].rate;
											$scope.rateForex.index = a;
											$scope.rateForex.indexL1 = i;
											$scope.rateForex.codeParent = node.code;
											$scope.rateForex.id = dataNode[i].rates[a].id;
											$scope.date.nodes.push($scope.rateForex);
											$scope.date.index = i;
											$scope.rateForex = nodeStructure.rateForex;
										}
									}
								node.nodes.push($scope.date);
								$scope.date = nodeStructure.date;
								}
						}else if(node.code == 'regions'){
							for (var i = 0;i < dataNode.length;i ++) {
									nodeStructure = Tree.getNodesStructure();
									$scope.region.title = dataNode[i].name;
									$scope.region.index = i;
									$scope.region.id = dataNode[i].id;
									$scope.region.codeParent = node.code;
									$scope.region.model=$scope.tab[t] = [];
									$scope.region.level = 'LR';
									var subRegions = dataNode[i].subRegions;
									t++;
									if(subRegions != null){
										for(var a = 0;a<subRegions.length;a++){
											nodeStructure = Tree.getNodesStructure();
											if(subRegions[a].active){
												$scope.subRegion.title = subRegions[a].name;
												$scope.subRegion.model = $scope.tab[t] = [];t++;
												$scope.subRegion.level = 'LSR';
												$scope.subRegion.indexL1 = i;
												$scope.subRegion.index = a;
												$scope.subRegion.id = subRegions[a].id;
												$scope.subRegion.codeParent = node.code;
												var countries = dataNode[i].subRegions[a].countries;
												t++;
												if(countries != null){
													for (var b = 0;b < countries.length;b ++) {
														nodeStructure = Tree.getNodesStructure();
														if(countries[b].active){
															$scope.n.title = countries[b].name;
															$scope.n.indexL1 = i;
															$scope.n.indexL2 = a;
															$scope.n.index = b;
															$scope.n.id = countries[b].id;
															$scope.n.codeParent = node.code;
															$scope.subRegion.nodes.push($scope.n);
															$scope.n = nodeStructure.n;
														}
													}
												}
												$scope.region.nodes.push($scope.subRegion);
												$scope.subRegion=nodeStructure.subRegion;
											}
										}
									}
								node.nodes.push($scope.region);
								$scope.region = nodeStructure.region;
						}
					}else if(node.code != 'sectors'){
							for (var i = 0;i < dataNode.length;i ++) {
									nodeStructure = Tree.getNodesStructure();
									$scope.n.title = dataNode[i].value;
									$scope.n.index = i;
									$scope.n.id = dataNode[i].id;
									$scope.n.codeParent = node.code;
									node.nodes.push($scope.n);
									$scope.n = nodeStructure.n;
						}
					}else if(node.code == 'sectors'){
							for (var i = 0;i < dataNode.length;i ++) {
									nodeStructure = Tree.getNodesStructure();
									$scope.sector.title =dataNode[i].name;
									$scope.sector.model=$scope.tab[t] = [];
									$scope.sector.level='L1';
									$scope.sector.index=i;
									$scope.sector.id=dataNode[i].id;
									$scope.sector.codeParent=node.code;
									var groupIndust=dataNode[i].groupIdustries;
									t++;
									if(groupIndust != null){
										for (var b=0;b<groupIndust.length;b++){
											nodeStructure = Tree.getNodesStructure();
											if(groupIndust[b].active){
												$scope.group.title=groupIndust[b].name;
												$scope.group.model=$scope.tab[t] = [];t++;
												$scope.group.level='L2';
												$scope.group.indexL1=i;
												$scope.group.index=b;
												$scope.group.id=groupIndust[b].id;
												$scope.group.codeParent=node.code;
												var indust=dataNode[i].groupIdustries[b].industries;
												if(indust != null){
													for (var c=0;c<indust.length;c++){
														nodeStructure = Tree.getNodesStructure();
														if(indust[c].active){
															$scope.industry.title=indust[c].name;
															$scope.industry.model=$scope.tab[t] = [];t++;
															$scope.industry.level='L3';
															$scope.industry.indexL1=i;
															$scope.industry.indexL2=b;
															$scope.industry.index=c;
															$scope.industry.id=indust[c].id;
															$scope.industry.codeParent=node.code;
															var subIndust=dataNode[i].groupIdustries[b].industries[c].subIdustries;
															if(subIndust != null){
																for (var d=0;d<subIndust.length;d++){
																	nodeStructure = Tree.getNodesStructure();
																	if(subIndust[d].active){
																		$scope.n.title=subIndust[d].name;
																		$scope.n.indexL1=i;
																		$scope.n.indexL2=b;
																		$scope.n.indexL3=c;
																		$scope.n.index=d;
																		$scope.n.id=subIndust[d].id;
																		$scope.n.codeParent=node.code;
																		$scope.industry.nodes.push($scope.n);
																		$scope.n = nodeStructure.n;
																	}
																	}
															}
														$scope.group.nodes.push($scope.industry);
														$scope.industry=nodeStructure.industry;
														}
													}
												}
											$scope.sector.nodes.push($scope.group);
											$scope.group=nodeStructure.group;
										}
									}
								}
							node.nodes.push($scope.sector);
							$scope.sector=nodeStructure.sector;
							}
						}
					}
				}
			j++;
			}
		});
	}
	
	$scope.refresh();
	
	$scope.userAlert = function(){
		$scope.refresh();
	}
	/***	Collapse an expand functions	***/
	$scope.collapseAll = function() {
		$scope.$broadcast('angular-ui-tree:collapse-all');
	};
	/***	Cancel Edition	***/
	$scope.cancel = function (node) {
		node.Status = !node.Status;
	}
	/***	Edit Rate	***/
	$scope.editRate = function(node) {
		var modalInstance;
			modalInstance = $uibModal.open({
				controller : 'editRateController',
				templateUrl : 'editRate.html',
				windowClass: 'modal-1',
				backdrop : false,
				resolve: {
			         item: function () {
			         return $scope.tree['forex'][node.indexL1].rates[node.index];
			         	}}
				});
			
			modalInstance.result.then(function(val) {
				$scope.tree['forex'][node.indexL1].rates[node.index].rate = val.rate;
				node.title = $scope.tree['forex'][node.indexL1].rates[node.index].currency.name+' '+val.rate;
			}, function() {});
				
		};
	
	$scope.changeReferenceCurrency = function(node){
		if($scope.tree['currencies'][$scope.nodeReferenceCurrency.index] != null)
		$scope.tree['currencies'][$scope.nodeReferenceCurrency.index].reference = false;
		$scope.nodeReferenceCurrency.id = node.id;
		$scope.nodeReferenceCurrency.name = node.title;
		$scope.nodeReferenceCurrency.index = node.index;
		$scope.tree['currencies'][node.index].reference = true;
	};

	$scope.expandAll = function() {
		$scope.$broadcast('angular-ui-tree:expand-all');
	};
	
	/*** remove node	***/
	$scope.dataBaseDeleting = function(scope,node) {
		var messageToShow;
		var popupType;
		var modalInstance;
		messageToShow = "This value might be used in another Module ! Are you sure you want to delete it?";
		popupType = popupTypesEnum.CONFIRMATION;
		modalInstance = $uibModal.open({
			controller : 'deleteParameterController',
			templateUrl: 'deleteParameter.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	messageToShow: function(){
		        	return messageToShow;
		        },
				popupType: function(){
					return popupType;
				}
	        },
	        
	      });
		modalInstance.result.then(function(value){
			if(value == true){
				if(node.codeParent == 'regions'){
					if(node.level == 'LR'){
						if(node.id != null){
							$scope.tree['deletedRegions'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.index].isDeleted = true;
						}
					}else if(node.level == 'LSR'){
						if(node.id != null){
							$scope.tree['deletedSubRegions'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.indexL1].subRegions[node.index].isDeleted = true;
						}
					}else{
						if(node.id != null){
							$scope.tree['deletedCountries'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.indexL1].subRegions[node.indexL2].countries[node.index].isDeleted = true;
						}
					}
				}else if(node.codeParent == 'sectors'){
					if(node.level == 'L1'){
						if(node.id != null){
							$scope.tree['deletedSectors'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.index].isDeleted= true;
						}
					}else if(node.level == 'L2'){
						if(node.id != null){
							$scope.tree['deletedGroupIndustries'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.indexL1].groupIdustries[node.index].isDeleted= true;
						}
					}else if(node.level == 'L3'){
						if(node.id != null){
							$scope.tree['deletedIndustries'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.indexL1].groupIdustries[node.indexL2].industries[node.index].isDeleted= true;
						}
					}else{
						if(node.id != null){
							$scope.tree['deletedSubIndustries'].push(node.id);
						}else{
							$scope.tree[node.codeParent][node.indexL1].groupIdustries[node.indexL2].industries[node.indexL3].subIdustries[node.index].isDeleted= true;
						}
					}
				}else if(node.codeParent == 'currencies'){
					if(node.id != null){
						$scope.tree['deletedCurrencies'].push(node.id);
					}else{
						$scope.tree['currencies'][node.index].isDeleted = true;
					}
					for(var k=0;k<$scope.data[forexIndex].nodes[1].nodes.length;k++){
						if($scope.data[forexIndex].nodes[1].nodes[k].title == node.title){
							$scope.data[forexIndex].nodes[1].nodes[k].isDeleted = true;
						}
					}
					for(var k=0;k<$scope.tree['forex'].length;k++){
						for(var j=0;j<$scope.tree['forex'][k].rates.length;j++){
							if($scope.tree['forex'][k].rates[j].currency.name == node.title){
								$scope.tree['forex'][k].rates[j].isDeleted = true;
								
							}
						}
					}
					for(var k=0;k<$scope.data[forexIndex].nodes[2].nodes.length;k++){
						for(var j=0;j<$scope.data[forexIndex].nodes[2].nodes[k].nodes.length;j++){
							if($scope.data[forexIndex].nodes[2].nodes[k].nodes[j].title.includes(node.title)){
								$scope.data[forexIndex].nodes[2].nodes[k].nodes[j].isDeleted = true;
							}
						}
					}
				}else if(node.codeParent == 'forex'){
					if(node.id != null){
						$scope.tree['deletedForex'].push(node.id);
					}else{
						$scope.tree['forex'][node.index].isDeleted= true;
					}
				}else if(node.codeParent == 'offices'){
					if(node.id != null){
						$scope.tree['deletedOffices'].push(node.id);
					}else{
						$scope.tree['offices'][node.index].isDeleted = true;
					}
				}else if(node.codeParent == 'financialType'){
					if(node.id != null){
						$scope.tree['deletedFinancialTypes'].push(node.id);
					}else{
						$scope.tree['financialType'][node.index].isDeleted = true;
					}
				}else if(node.codeParent == 'investementCashflowType'){
					if(node.id != null){
						$scope.tree['deletedInvestementCashflowType'].push(node.id);
					}else{
						$scope.tree['investementCashflowType'][node.index].isDeleted = true;
					}
				}else if(node.codeParent == 'accidentIndicator'){
					if(node.id != null){
						$scope.tree['deletedAccidentIndicator'].push(node.id);
					}else{
						$scope.tree['accidentIndicator'][node.index].isDeleted = true;
					}
				}else{
					if(node.id != null){
						$scope.tree['deletedParameters'].push(node.id);
					}else{
						$scope.tree[node.codeParent][node.index].isDeleted= true;
					}
				}
				scope.remove();
				
			}
			
		})
		
		
	};
	/***	save tree configuration	***/
	$scope.saveConfigurationTree = function() {
		$scope.loaderPage = true;
		for(var i=0;i<$scope.data.length;i++){
			for(var k = 0;k < $scope.data[i].nodes.length;k ++){
				var node = $scope.data[i].nodes[k];
				if(node.code == 'currencies'){
					for(var j=0;j<$scope.tree['currencies'].length;j++){
						if($scope.tree['currencies'][j].isDeleted){
							$scope.tree['currencies'].splice(j,1);
							j--;
						} 
					}
				}else if(node.code == 'offices'){
					for(var j=0;j<$scope.tree['offices'].length;j++){
						if($scope.tree['offices'][j].isDeleted){
							$scope.tree['offices'].splice(j,1);
							j--;
						} 
					}
				}else if(node.code == 'financialType'){
					for(var j=0;j<$scope.tree['financialType'].length;j++){
						if($scope.tree['financialType'][j].isDeleted){
							$scope.tree['financialType'].splice(j,1);
							j--;
						} 
					}
				}else if(node.code == 'investementCashflowType'){
					for(var j=0;j<$scope.tree['investementCashflowType'].length;j++){
						if($scope.tree['investementCashflowType'][j].isDeleted){
							$scope.tree['investementCashflowType'].splice(j,1);
							j--;
						} 
					}
				}else if(node.code == 'forex'){
					for(var j=0;j<$scope.tree['forex'].length;j++){
						if($scope.tree['forex'][j].isDeleted) {
							$scope.tree['forex'].splice(j,1);
							j--;
						}else{
							for(var a=0;a<$scope.tree['forex'][j].rates.length;a++){
								if($scope.tree['forex'][j].rates[a].isDeleted) {
									$scope.tree['forex'][j].rates.splice(a,1);
									a--;
								}}}
					}
				}else if(node.code == 'regions'){
					for(var j=0;j<$scope.tree['regions'].length;j++){
						if($scope.tree['regions'][j].isDeleted){
							$scope.tree['regions'].splice(j,1);
							j--;
						}else{
							for(var a=0;a<$scope.tree['regions'][j].subRegions.length;a++){
								if($scope.tree['regions'][j].subRegions[a].isDeleted) {
									$scope.tree['regions'][j].subRegions.splice(a,1);
									a--;
								}else{
									for(var b=0;b<$scope.tree['regions'][j].subRegions[a].countries.length;b++){
										if($scope.tree['regions'][j].subRegions[a].countries[b].isDeleted){
												$scope.tree['regions'][j].subRegions[a].countries.splice(b,1);
												b--;
										}
									}
								}
							}
						}
					}
				}else if(node.code == 'sectors'){
					for(var j=0;j<$scope.tree['sectors'].length;j++){
						if($scope.tree['sectors'][j].isDeleted) {
							$scope.tree['sectors'].splice(j,1);
							j--;
						}else{
							for(var a=0;a<$scope.tree['sectors'][j].groupIdustries.length;a++){
								if($scope.tree['sectors'][j].groupIdustries[a].isDeleted){
									$scope.tree['sectors'][j].groupIdustries.splice(a,1);
									a--;
								}else{
									for(var b=0;b<$scope.tree['sectors'][j].groupIdustries[a].industries.length;b++){
										if($scope.tree['sectors'][j].groupIdustries[a].industries[b].isDeleted) {
											$scope.tree['sectors'][j].groupIdustries[a].industries.splice(b,1);
											b--;
										}else{
											for(var c=0;c<$scope.tree['sectors'][j].groupIdustries[a].industries[b].subIdustries.length;c++){
												if($scope.tree['sectors'][j].groupIdustries[a].industries[b].subIdustries[c].isDeleted) {
													$scope.tree['sectors'][j].groupIdustries[a].industries[b].subIdustries.splice(c,1);
													c--;
												}
											}
										}
									}
								}
							}
						}
						
					}
				}else if(node.code != 'referenceCurrency'){
					for(var j=0;j<$scope.tree[node.code].length;j++){
						if($scope.tree[node.code][j].isDeleted == true){
							$scope.tree[node.code].splice(j,1);
							j--;
						} 
					}
				}
			}
		}
		
		configurationTreeFactory.save($scope.tree).then(function(data){
			$scope.loaderPage = false;
			NotificationMsg.successMsg('Success','Your changes are saved with success');
			$scope.refresh();
		}, function (error) {
			console.log(error);
		});
	};
	
	/***	to open the edit modal	***/
	$scope.changeStatus = function(node) {
		node.Status = !node.Status;
	};	
	/** edit investement cashflow type **/	
	$scope.editCashflow = function(node) {
		var modalInstance;
		modalInstance = $uibModal.open({
			controller : 'addInvestementCashflowTypeController',
			backdrop : false,
			templateUrl : 'addInvestementCashflowType.html',
			windowClass: 'modal-1',
			resolve: {
				 item: function () {
				 return $scope.tree['investementCashflowType'][node.index];
				 }}
			})
		modalInstance.result.then(function(values){
			$scope.tree['investementCashflowType'][node.index].code =  values.code;
			$scope.tree['investementCashflowType'][node.index].description =  values.description;
			$scope.tree['investementCashflowType'][node.index].sign = values.sign;
			$scope.tree['investementCashflowType'][node.index].type = values.type;
			$scope.tree['investementCashflowType'][node.index].instrument = values.instrument;
			node.title = values.code;
			})
	}
	/** edit hot deal **/	
	$scope.editHotDeal = function(node) {
		var modalInstance;
		modalInstance = $uibModal.open({
			controller : 'addOrderedParameterController',
			backdrop : false,
			templateUrl : 'addOrderedParameter.html',
			windowClass: 'modal-1',
			resolve: {
				 item: function () {
				 return $scope.tree['hotDeal'][node.index];
				 }}
			})
		modalInstance.result.then(function(values){
			$scope.tree['hotDeal'][node.index].value =  values.value;
			$scope.tree['hotDeal'][node.index].rank =  values.rank;
			node.title = values.value;
			})
	}
	/** edit temperature **/	
	$scope.editTemperature = function(node) {
		var modalInstance;
		modalInstance = $uibModal.open({
			controller : 'addOrderedParameterController',
			backdrop : false,
			templateUrl : 'addOrderedParameter.html',
			windowClass: 'modal-1',
			resolve: {
				 item: function () {
				 return $scope.tree['temperature'][node.index];
				 }}
			})
		modalInstance.result.then(function(values){
			$scope.tree['temperature'][node.index].value =  values.value;
			$scope.tree['temperature'][node.index].rank =  values.rank;
			node.title = values.value;
			})
	}
	
	/** edit financial type **/	
	$scope.editFinancialType = function(node) {
		var modalInstance;
		modalInstance = $uibModal.open({
			controller : 'addFinancialTypeController',
			backdrop : false,
			templateUrl : 'addFinancialType.html',
			windowClass: 'modal-1',
			resolve: {
				 item: function () {
				 return $scope.tree['financialType'][node.index];
				 }}
			})
		modalInstance.result.then(function(values){
			$scope.tree['financialType'][node.index].value =  values.value;
			$scope.tree['financialType'][node.index].reduced =  values.reduced;
			node.title = values.value;
			})
	}
	
	/***	edit	***/
	$scope.edit = function(node,val) {
		
		if (val != null) {
			if (node.codeParent == 'currencies'){
				$scope.tree['currencies'][node.index].name = val;
				$scope.data[forexIndex].nodes[1].nodes[node.index].title = val;
			}else if (node.codeParent == 'offices'){
				$scope.tree['offices'][node.index].officeName = val;
			}else if (node.codeParent == 'regions'){
				if(node.level == "LR"){
					$scope.tree['regions'][node.index].name = val;
				}else if(node.level == "LSR"){
					$scope.tree['regions'][node.indexL1].subRegions[node.index].name = val;
				}else{
					$scope.tree['regions'][node.indexL1].subRegions[node.indexL2].countries[node.index].name = val;
				}
			}else if (node.codeParent == 'sectors'){
				if(node.level == "L1"){
					$scope.tree['sectors'][node.index].name = val;
				}else if(node.level == "L2"){
					$scope.tree['sectors'][node.indexL1].groupIdustries[node.index].name = val;
				}else if(node.level == "L3"){
					$scope.tree['sectors'][node.indexL1].groupIdustries[node.indexL2].industries[node.index].name = val;
				}else{
					$scope.tree['sectors'][node.indexL1].groupIdustries[node.indexL2].industries[node.indexL3].subIdustries[node.index].name = val;
				}
			}else{
				$scope.tree[node.codeParent][node.index].value = val;
			}
			node.title = val;
			node.Status = !node.Status;
		} else {
			node.Status = !node.Status;
		}

	};
	
	/***	***/
	$scope.toggle = function(scope) {
		scope.toggle();
	};
	/***	verify if exist param	****/
	$scope.verifiyExistingParameter = function(tab,item){
		for(var i = 0 ; i < tab.length ; i++){
			if(tab[i].value.toLowerCase() == item.toLowerCase())
				return true;
		}
		return false;
	}
	
	/***	verify if exist element	****/
	$scope.verifiyExisting = function(tab,item){
		for(var i = 0 ; i < tab.length ; i++){
			if(tab[i].name.toLowerCase() == item.toLowerCase())
				return true;
		}
		return false;
	}
	
	/***	verify if exist office	****/
	$scope.verifiyExistingOffice = function(tab,item){
		for(var i = 0 ; i < tab.length ; i++){
			if(tab[i].officeName.toLowerCase() == item.toLowerCase())
				return true;
		}
		return false;
	}
	
	/***	verify if exist cashflow	****/
	$scope.verifiyExistingCashflow = function(tab,item){
		for(var i = 0 ; i < tab.length ; i++){
			if(tab[i].code.toLowerCase() == item.toLowerCase())
				return true;
		}
		return false;
	}
	
	/***	add node	****/
	$scope.newSubItem = function(scope, node) {
		var messageToShow;
		var popupType;
		var modalInstance;
		if (node.level == "L0") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['sectors'], values)){
					t++;
					$scope.nodeDataBaseSector.name=values;
					$scope.nodeDataBaseSector.isDeleted = false;
					$scope.tree['sectors'].push($scope.nodeDataBaseSector);
					$scope.parentNode.codeParent='sectors';
					$scope.parentNode.title = values;
					$scope.parentNode.level = 'L1';
					$scope.parentNode.index = $scope.tree['sectors'].length-1;
					$scope.parentNode.model = $scope.tab[t] = [];
					nodeData.nodes.push($scope.parentNode);
					nodeStructure = Tree.getNodesStructure();
					$scope.parentNode = nodeStructure.parentNode;
					$scope.nodeDataBaseSector = nodeStructure.nodeDataBaseSector;
					
				}else{
					messageToShow = "Sector already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
				
		}else if (node.level == "L1") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['sectors'][nodeData.index].groupIdustries, values)){
					t++;
					$scope.nodeDataBaseGroup.name = values;
					$scope.nodeDataBaseGroup.isDeleted = false;
					var parent = $scope.tree['sectors'][nodeData.index];
					parent.groupIdustries.push($scope.nodeDataBaseGroup);
					$scope.parentNode.title = values;
					$scope.parentNode.codeParent = 'sectors';
					$scope.parentNode.level = 'L2';
					$scope.parentNode.indexL1 = nodeData.index;
					$scope.parentNode.index = parent.groupIdustries.length-1;
					$scope.parentNode.model = $scope.tab[t] = [];
					nodeData.nodes.push($scope.parentNode);
					nodeStructure = Tree.getNodesStructure();
					$scope.parentNode = nodeStructure.parentNode;
					$scope.nodeDataBaseGroup = nodeStructure.nodeDataBaseGroup;
					
				}else{
					messageToShow = "Group industry already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.level == "L2") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['sectors'][nodeData.indexL1].groupIdustries[nodeData.index].industries, values)){
					t++;
					$scope.nodeDataBaseIndustry.name = values;
					var parent = $scope.tree['sectors'][nodeData.indexL1].groupIdustries[nodeData.index];
					$scope.nodeDataBaseIndustry.isDeleted = false;
					parent.industries.push($scope.nodeDataBaseIndustry);
					$scope.parentNode.title = values;
					$scope.parentNode.level = 'L3';
					$scope.parentNode.codeParent = 'sectors';
					$scope.parentNode.indexL1 = nodeData.indexL1;
					$scope.parentNode.indexL2 = nodeData.index;
					$scope.parentNode.index = parent.industries.length-1;
					$scope.parentNode.model = $scope.tab[t] = [];
					nodeData.nodes.push($scope.parentNode);
					nodeStructure = Tree.getNodesStructure();
					$scope.parentNode = nodeStructure.parentNode;
					$scope.nodeDataBaseIndustry = nodeStructure.nodeDataBaseIndustry;
					
				}else{
					messageToShow = "Industry already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
				
			}, function() {});
				
		}else if (node.level == "L3") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false

			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['sectors'][nodeData.indexL1].groupIdustries[nodeData.indexL2].industries[nodeData.index].subIdustries, values)){
					$scope.nodeDataBaseSubIndustry.name=values;
					$scope.nodeDataBaseSubIndustry.isDeleted = false;
					var parent = $scope.tree['sectors'][nodeData.indexL1].groupIdustries[nodeData.indexL2].industries[nodeData.index];
					parent.subIdustries.push($scope.nodeDataBaseSubIndustry);
					$scope.n.title = values;
					$scope.n.indexL1 = nodeData.indexL1;
					$scope.n.indexL2 = nodeData.indexL2;
					$scope.n.indexL3 = nodeData.index;
					$scope.n.index = parent.subIdustries.length-1;
					$scope.n.codeParent = 'sectors';
					nodeData.nodes.push($scope.n);
					nodeStructure = Tree.getNodesStructure();
					$scope.n = nodeStructure.n;
					$scope.nodeDataBaseSubIndustry = nodeStructure.nodeDataBaseSubIndustry;
					
				}else{
					messageToShow = "Sub-industry already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
				
		}else if (node.title == "Currency List") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				backdrop : false,
				templateUrl : 'addValue.html',
				windowClass: 'modal-1'
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree[node.code], values)){
					$scope.nodeDataBaseCurrency.name = values;
					$scope.nodeDataBaseCurrency.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBaseCurrency);
					$scope.n.index = $scope.tree[node.code].length-1;
					$scope.n.title = values;
					$scope.n.codeParent = 'currencies';
					nodeData.nodes.push($scope.n);
					$scope.checkNode.index = $scope.tree[node.code].length-1;
					$scope.checkNode.title = values;
					$scope.data[forexIndex].nodes[1].nodes.push($scope.checkNode);
					for(var i=0;i<$scope.data[$scope.data.length-1].nodes[2].nodes.length;i++){
						nodeStructure = Tree.getNodesStructure();
						$scope.nodeDataBaseRate = nodeStructure.nodeDataBaseRate;
						var forexRate = {
								'title' :'',
								'popup':true,
								'indexL1':'',
								'index':'',
								'editable':false,
								'nodes' : []
						}
						$scope.nodeDataBaseRate.currency = $scope.nodeDataBaseCurrency;
						$scope.nodeDataBaseRate.rate = 1;
						forexRate.title = values + '  '+'1';
						forexRate.indexL1 = i,
						forexRate.index = $scope.tree['forex'][i].rates.length,
						$scope.data[$scope.data.length-1].nodes[2].nodes[i].nodes.push(forexRate);
						$scope.tree['forex'][i].rates.push($scope.nodeDataBaseRate);
					}
					nodeStructure = Tree.getNodesStructure();
					$scope.checkNode = nodeStructure.checkNode;
					$scope.n = nodeStructure.n;
					$scope.nodeDataBaseCurrency = nodeStructure.nodeDataBaseCurrency;
					$scope.nodeDataBaseRate = nodeStructure.nodeDataBaseRate;
					
				}else{
					messageToShow = "Currency already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.title == "Offices") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				backdrop : false,
				templateUrl : 'addValue.html',
				windowClass: 'modal-1'
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExistingOffice($scope.tree[node.code], values)){
					$scope.nodeDataBaseOffice.officeName = values;
					$scope.nodeDataBaseOffice.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBaseOffice);
					$scope.n.index = $scope.tree[node.code].length-1;
					$scope.n.title = values;
					$scope.n.codeParent = 'offices';
					nodeData.nodes.push($scope.n);
					nodeStructure = Tree.getNodesStructure();
					$scope.n = nodeStructure.n;
					$scope.nodeDataBaseOffice = nodeStructure.nodeDataBaseOffice;
					
				}else{
					messageToShow = "Office already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.title == "Financial Type") {
			$scope.element = {};
			$scope.element.reduced = false;
			modalInstance = $uibModal.open({
				controller : 'addFinancialTypeController',
				backdrop : false,
				templateUrl : 'addFinancialType.html',
				windowClass: 'modal-1',
				resolve: {
			         item: function () {
			         return $scope.element;
			         	}}
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExistingParameter($scope.tree[node.code], values.value)){
					$scope.nodeDataBaseFinancialType.value = values.value;
					$scope.nodeDataBaseFinancialType.reduced = values.reduced;
					$scope.nodeDataBaseFinancialType.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBaseFinancialType);
					$scope.financialType.index = $scope.tree[node.code].length-1;
					$scope.financialType.title = values.value;
					$scope.financialType.codeParent = 'financialType';
					$scope.financialType.reduced = values.reduced;
					$scope.financialType.isFinancial = true;
					$scope.financialType.Status = true;
					nodeData.nodes.push($scope.financialType);
					nodeStructure = Tree.getNodesStructure();
					$scope.financialType = nodeStructure.financialType;
					$scope.nodeDataBaseFinancialType = nodeStructure.nodeDataBaseFinancialType;
					
				}else{
					messageToShow = "Financial type already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.title == "Investement Cashflow Type") {
			$scope.element = '';
			modalInstance = $uibModal.open({
				controller : 'addInvestementCashflowTypeController',
				backdrop : false,
				templateUrl : 'addInvestementCashflowType.html',
				windowClass: 'modal-1',
				resolve: {
				         item: function () {
				         return $scope.element;
				         	}}
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExistingCashflow($scope.tree[node.code], values.code)){
					$scope.nodeDataBaseInvestementType.code = values.code;
					$scope.nodeDataBaseInvestementType.description = values.description;
					$scope.nodeDataBaseInvestementType.sign = values.sign;
					$scope.nodeDataBaseInvestementType.type = values.type;
					$scope.nodeDataBaseInvestementType.instrument = values.instrument;
					$scope.nodeDataBaseInvestementType.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBaseInvestementType);
					$scope.n.index = $scope.tree[node.code].length-1;
					$scope.n.title = values.code;
					$scope.n.description =  values.description;
					$scope.n.sign = values.sign;
					$scope.n.isCashflow = true;
					$scope.n.Status = true;
					$scope.n.instrument = values.instrument;
					$scope.n.codeParent = 'investorCashflowType';
					nodeData.nodes.push($scope.n);
					nodeStructure = Tree.getNodesStructure();
					$scope.n = nodeStructure.n;
					$scope.nodeDataBaseInvestementType = nodeStructure.nodeDataBaseInvestementType;
				}else{
					messageToShow = "Investement cashflow already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.level == "LR1") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false
			});
			modalInstance.result.then(function(value) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['regions'], value)){
					t++;
					$scope.nodeDataBaseRegion.name=value;
					$scope.nodeDataBaseRegion.isDeleted = false;
					$scope.tree['regions'].push($scope.nodeDataBaseRegion);
					$scope.parentNode.title = value;
					$scope.parentNode.level = 'LR';
					$scope.parentNode.codeParent = 'regions';
					$scope.parentNode.index = $scope.tree['regions'].length-1;
					$scope.parentNode.model = $scope.regions[t] = [];
					nodeData.nodes.push($scope.parentNode);
					nodeStructure = Tree.getNodesStructure();
					$scope.parentNode = nodeStructure.parentNode;
					$scope.nodeDataBaseRegion = nodeStructure.nodeDataBaseRegion;
					
				}else{
					messageToShow = "Region already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
				}, function() {});
					
		}else if (node.level == "LR") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				templateUrl : 'addValue.html',
				windowClass: 'modal-1',
				backdrop:false
			});
			modalInstance.result.then(function(value) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['regions'][node.index].subRegions, value)){
					t++;
					$scope.nodeDataBaseSubRegion.name=value;
					$scope.nodeDataBaseSubRegion.isDeleted = false;
					var parent = $scope.tree['regions'][node.index];
					parent.subRegions.push($scope.nodeDataBaseSubRegion);
					$scope.parentNode.title = value;
					$scope.parentNode.level = 'LSR';
					$scope.parentNode.codeParent = 'regions';
					$scope.parentNode.indexL1 = nodeData.index;
					$scope.parentNode.index = parent.subRegions.length-1;
					$scope.parentNode.model = $scope.regions[t] = [];
					nodeData.nodes.push($scope.parentNode);
					nodeStructure = Tree.getNodesStructure();
					$scope.parentNode = nodeStructure.parentNode;
					$scope.nodeDataBaseSubRegion = nodeStructure.nodeDataBaseSubRegion;
					
				}else{
					messageToShow = "Sub-Region already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
				}, function() {});
				
		}else if(node.level == "LSR"){
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				backdrop : false,
				templateUrl : 'addValue.html',
				windowClass: 'modal-1'
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExisting($scope.tree['regions'][nodeData.indexL1].subRegions[nodeData.index].countries, values)){
					$scope.nodeDataBaseCountry.name = values;
					$scope.nodeDataBaseCountry.isDeleted = false;
					var parent = $scope.tree['regions'][nodeData.indexL1].subRegions[nodeData.index];
					parent.countries.push($scope.nodeDataBaseCountry);
					$scope.n.title = values;
					$scope.n.indexL1 = nodeData.indexL1;
					$scope.n.indexL2 = nodeData.index;
					$scope.n.index = parent.countries.length-1;
					$scope.n.codeParent = 'regions';
					nodeData.nodes.push($scope.n);
					nodeStructure = Tree.getNodesStructure();
					$scope.n = nodeStructure.n;
					$scope.nodeDataBaseCountry = nodeStructure.nodeDataBaseCountry;
					
				}else{
					messageToShow = "Country already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
					
			}, function() {});
			
		}else if (node.title == "Deal Temperature" || node.title == "Fund Raising Temperature") {
			modalInstance = $uibModal.open({
				controller : 'addOrderedParameterController',
				backdrop : false,
				templateUrl : 'addOrderedParameter.html',
				windowClass: 'modal-1',
				resolve: {
					 item: function () {
					 return $scope.element;
					 }}
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExistingParameter($scope.tree[node.code], values["value"])){
					$scope.nodeDataBaseOrderedParameter.value = values["value"];
					$scope.nodeDataBaseOrderedParameter.rank = values["rank"];
					$scope.nodeDataBaseOrderedParameter.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBaseOrderedParameter);
					$scope.nodeDataBaseOrderedParameter.title = values["value"];
					if(node.title == "Deal Temperature")
						$scope.nodeDataBaseOrderedParameter.isHotDeal = true;
					if(node.title == "Fund Raising Temperature")
						$scope.nodeDataBaseOrderedParameter.isTemperature = true;
					$scope.nodeDataBaseOrderedParameter.Status = true;
					$scope.nodeDataBaseOrderedParameter.codeParent = node.code;
					$scope.nodeDataBaseOrderedParameter.index = $scope.tree[node.code].length-1;
					nodeData.nodes.push($scope.nodeDataBaseOrderedParameter);
					nodeStructure = Tree.getNodesStructure();
					//$scope.n = nodeStructure.n;
					$scope.nodeDataBaseOrderedParameter = nodeStructure.nodeDataBaseOrderedParameter;
					
				}else{
					messageToShow = "Value already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else if (node.title != "Date") {
			modalInstance = $uibModal.open({
				controller : 'addValueController',
				backdrop : false,
				templateUrl : 'addValue.html',
				windowClass: 'modal-1'
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				if(!$scope.verifiyExistingParameter($scope.tree[node.code], values)){
					$scope.nodeDataBase.value = values;
					$scope.nodeDataBase.isDeleted = false;
					$scope.tree[node.code].push($scope.nodeDataBase);
					$scope.n.title = values;
					$scope.n.codeParent = node.code;
					$scope.n.index = $scope.tree[node.code].length-1;
					nodeData.nodes.push($scope.n);
					nodeStructure = Tree.getNodesStructure();
					$scope.n = nodeStructure.n;
					$scope.nodeDataBase = nodeStructure.nodeDataBase;
					
				}else{
					messageToShow = "Value already exists";
					popupType = popupTypesEnum.WARNING;
					modalInstance = $uibModal.open({
				        templateUrl: 'deleteParameter.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        resolve : {
				        	messageToShow: function(){
					        	return messageToShow;
					        },
							popupType: function(){
								return popupType;
							}
				        },
				        controller : 'deleteParameterController',
				      });
				}
			}, function() {});
		}else {
			modalInstance = $uibModal.open({
			controller : 'addCurrencyRateController',
			templateUrl : 'addCurrencyRate.html',
			windowClass: 'modal-1',
			backdrop : false,
			resolve: {
		         item: function () {
		         return $scope.tree['currencies'];
		         	}}
			});
			modalInstance.result.then(function(values) {
				var nodeData = scope.$modelValue;
				var date = new Date(values.data);
				$scope.nodeDataBaseForex.date = date;
				$scope.nodeDataBaseForex.isDeleted = false;
				$scope.nodeDataBaseForex.currency.id = $scope.nodeReferenceCurrency.id;
				$scope.nodeDataBaseForex.currency.name = $scope.nodeReferenceCurrency.name;
				for(var i=0;i<values.length;i++){
						if(!values[i].isDeleted){
							$scope.nodeDataBaseRate.currency.id = values[i].id;
							$scope.nodeDataBaseRate.currency.name = values[i].name;
							$scope.nodeDataBaseRate.rate = values[i].value;
							$scope.nodeDataBaseForex.rates.push($scope.nodeDataBaseRate);
							$scope.date.nodes.push({
								'title' : values[i].name + '  '+values[i].value,
								'popup':true,
								'indexL1':nodeData.nodes.length,
								'index':i,
								'editable':false,
								'nodes' : []
							});
							nodeStructure = Tree.getNodesStructure();
							$scope.nodeDataBaseRate = nodeStructure.nodeDataBaseRate;
							$scope.nodeDataBaseCurrency = nodeStructure.nodeDataBaseCurrency;
						}
					}
				$scope.tree[nodeData.code].push($scope.nodeDataBaseForex);
				$scope.date.title = ('0' + date.getDate()).slice(-2)
							+ '-' + ('0' + (date.getMonth() + 1)).slice(-2)
							+ '-' + date.getFullYear();
				$scope.date.currency = $scope.nodeReferenceCurrency;
				$scope.date.index = nodeData.nodes.length;
				nodeData.nodes.push($scope.date);
				nodeStructure = Tree.getNodesStructure();
				$scope.date = nodeStructure.date;
				$scope.nodeDataBaseForex=nodeStructure.nodeDataBaseForex;
			}, function() {});
		}
	}
})
		
