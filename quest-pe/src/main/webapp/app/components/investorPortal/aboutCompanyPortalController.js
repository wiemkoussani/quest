app.controller("aboutCompanyPortalController",function ($scope,$uibModal,$window,$document,$timeout,InvestorPortal,$location,NotificationMsg){	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	/** initialization **/
	$scope.company = { statusCompany : undefined , parentGroup : undefined};
	$scope.countries = [];
	$scope.data = [];
	$scope.companyStatus = {
			PIPELINE : "Pipeline Company",
			IN_PORTFOLIO : "In Portfolio Company",
			EXITED : "Exited Company",
			DEAD : "Dead Company"
	};	       
	
	/** Tmp Static Data UI-select **/
	var companyFactory = new InvestorPortal() ;
	
	$scope.loaderPage= true ; 
	
		if($scope.dealId){
			companyFactory.getCompanyDetails($scope.dealId).then(function(data){
				$scope.company = data ;
	    		angular.forEach(data.deals, function(item){
	    			var modifiedDeal = item;
	    			modifiedDeal.totalDealSize = 0;
	    			if(item.investmentEntities){
	    			if(item.investmentEntities.firstInvestment)
	    				modifiedDeal.totalDealSize += item.investmentEntities.firstInvestment.investmentSize;
	    			if(item.investmentEntities.secondInvestment)
	    				modifiedDeal.totalDealSize += item.investmentEntities.secondInvestment.investmentSize;
	    			}
	    			$scope.data.push(modifiedDeal);
	    		});
	    		$scope.loaderPage= false ; 
			});
		}
		
		/***	initialize grid		***/
		$scope.options = { 
				add: function() {
					$scope.addDeal();
				},
				title:"deals",
				scrollable:true
		};
		/***	grid initialization 	***/
		$scope.columnDefs = [
		                     {
		                    	 field: 'companyName',
		                    	 headerCellLabel : 'Company',
		                    	 type : 'string',
		                    	 minWidth:'130'
		                     },
		                     {
		                    	 field: 'status',
		                    	 headerCellLabel : 'Status',
		                    	 type: 'string',
		                    	 minWidth:'130'
		                     },
		                     {
		                    	 field: 'subStatus',
		                    	 headerCellLabel : 'Sub status',
		                    	 type : 'string',
		                    	 minWidth:'140'
		                     },
		                     {
		                    	 field: 'investmentEntities',
		                    	 headerCellLabel : 'Funds(s)',
		                    	 type : 'string',
		                    	 cellClass:'multiple-col',
		                    	 minWidth:'130',
		                       	 cellTemplate : '<div class="content-participant">'+
				   								'	<span class="{{col.field}} row-col">'+
				                       		 	'		<span class="cell-height">'+
				         	 					'			{{row.entity[col.field].firstInvestment.investmentEntity.name}}{{row.entity[col.field].secondInvestment?", ":"" }}'+
				         	 					'		</span>'+
				         	 					'		<span ng-if="row.entity[col.field].secondInvestment" class="cell-height">'+
				         	 					'			{{row.entity[col.field].secondInvestment.investmentEntity.name}}'+
				         	 					'		</span>' +
				         	 					'   </span>'+
			         	 						'</div>' +
			         	 						'<div class="content-popover">'+
		                    	 				'	<i ng-show="grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			                    	 			'	<script type="text/ng-template" id="fundsTpl.html">'+
			                    	 			'		<span class="item-popover" >{{row.entity[col.field].firstInvestment.investmentEntity.name +"."}}</span>' +
			                    	 			'		<span class="item-popover" ng-if="row.entity[col.field].secondInvestment" >{{row.entity[col.field].secondInvestment.investmentEntity.name +"."}}</span>' +
			                    	 			'	</script>'+
			                    	 			'</div>'
		                     },
		                     {
		                    	 field: 'totalDealSize',
		                    	 headerCellLabel : 'Deal Size(Total)',
		                    	 type : 'string',
		                       	 cellTemplate : '<span class="cell-height center-item">'+
		         	 							'{{row.entity[col.field] | number}}'+
		         	 							'</span>',
		         	 			 minWidth:'160'
		                     },
		                     {
		                    	 field: 'currency.name',
		                    	 headerCellLabel : 'Currency',
		                    	 type : 'string',
		                    	 minWidth:'130'
		                     },
		                     {
		                    	 field: 'closingProbability.value', 
		                    	 headerCellLabel : 'Probability',
		                    	 type : 'string',
		                    	 minWidth:'130'
		                     },
		                     {
		                    	 field: 'office.officeName', 
		                    	 headerCellLabel : 'Office',
		                    	 type : 'string',
		                    	 minWidth:'130'
		                     },
		                   
		                     {
		                    	 field: 'countries', 
		                    	 headerCellLabel : 'Country',
		                    	 type : 'string',
		                    	 minWidth:'140',
		                    	 cellClass:'multiple-col',
		                       	 cellTemplate :	'<div class="content-participant">'+
												'	<span class="{{col.field}} row-col">'+
		                       		 			'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
		                       	 				'			{{grid.appScope.countries(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
		                       	 				'		</span>'+
		                       	 				'	</span>'+
		                       	 				'</div>'+
		                       	 				'<div class="content-popover">'+
		                       	 				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'countriesTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
		                    	 				'	<script type="text/ng-template" id="countriesTpl.html">'+
		                    	 			    '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
		                    	 			    '	</script>'+
		                    	 			    '</div>',
					         	 columnFunctions :	{
					      			countries : function(country){
					      					return country.name;
					      			}
					         	 }
		                     },
		                     {
		                    	 field: 'sourceName', 
		                    	 headerCellLabel : 'Deal source',
		                    	 type : 'string',
		                    	 minWidth:'140'
		                     },
		                     {
		                    	 field: 'identifiedDate', 
		                    	 headerCellLabel : 'Start date',
		                    	 type : 'date',
		                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
		                    	 minWidth:'140'
		                     },
		                     ];
		
		/***	Scroll between accordions ***/
		var container = angular.element($window) ;
		$scope.scrollToOffset = 78 ;
		container.bind("scroll",function(){
			if (this.pageYOffset >100)			
				angular.element(".header-navigation").addClass("fixed-header-nav");
			else {			
				angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
				$scope.scrollToOffset = 78 ;
			}
		});
		
		$scope.scrollToContainer =  function(){
			if($document.scrollTop() > 100)
				$scope.scrollToOffset = 35 ;
		};
			
	
	
});