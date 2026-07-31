app.controller("fundContactController",function($scope,$uibModal,Fund,$timeout,NotificationMsg){
	
	var fundContactFactory = new Fund();
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	var currentPage =1 ;
	
	$timeout(function(){
		
		fundContactFactory.getFundContactByFundId($scope.id).then(function(data){
			$scope.data = data;		
			$scope.columnDefs = [
			                     {
			                    	 field: 'investor.institutionName',
			                    	 headerCellLabel : 'Investor Name',
			                    	 type : 'string',
			                    	 minWidth:'140',
			                     },
			                     {
			                    	 field: 'fundRaising',
			                    	 headerCellLabel : 'Fund Raising',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
						      	    			   '<span class="{{col.field}} row-col">'+
						      	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						      	    			   '{{grid.appScope.fundRaising(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						      	    			   '</span>'+
						      	                   '</span></div>' +
						      	                   '<div class="content-popover">'+
						      	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'fundRaisingTpl.html\'" popover-placement="bottom-left"></i>'+
						      		               '<script type="text/ng-template" id="fundRaisingTpl.html">'+
						      		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
						      		               '</script>'+
						      		               '</div>',
                 	 				columnFunctions :	{
                 	 					fundRaising : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }		  
			                     },{
			                    	 field: 'acMember',
			                    	 headerCellLabel : 'AC Member',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
						      	    			   '<span class="{{col.field}} row-col">'+
						      	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						      	    			   '{{grid.appScope.acMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						      	    			   '</span>'+
						      	                   '</span></div>' +
						      	                   '<div class="content-popover">'+
						      	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'acMemberTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
						      		               '<script type="text/ng-template" id="acMemberTpl.html">'+
						      		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
						      		               '</script>'+
						      		               '</div>',
                 	 				columnFunctions :	{
                 	 					acMember : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }		  
			                     },
			                     {
			                    	 field: 'proxyAcMember',
			                    	 headerCellLabel : 'Proxy AC Member',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'150',
			                    	 cellTemplate :'<div class="content-participant">'+
				             	    			   '<span class="{{col.field}} row-col">'+
				             	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				             	    			   '{{grid.appScope.proxyAcMember(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				             	    			   '</span>'+
				             	                   '</span></div>' +
				             	                   '<div class="content-popover">'+
				             	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'proxyAcMemberTpl.html\'" popover-placement="bottom-left"></i>'+
				             		               '<script type="text/ng-template" id="proxyAcMemberTpl.html">'+
				             		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
				             		               '</script>'+
				             		               '</div>',
                 	 				columnFunctions :	{
                 	 					proxyAcMember : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     {
			                    	 field: 'signatory',
			                    	 headerCellLabel : 'Signatory',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
				             	    			   '<span class="{{col.field}} row-col">'+
				             	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				             	    			   '{{grid.appScope.signatory(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				             	    			   '</span>'+
				             	                   '</span></div>' +
				             	                   '<div class="content-popover">'+
				             	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true" uib-popover-template="\'signatoryTpl.html\'" popover-placement="bottom-left"></i>'+
				             		               '<script type="text/ng-template" id="signatoryTpl.html">'+
				             		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
				             		               '</script>'+
				             		               '</div>',	 
                 	 				columnFunctions :	{
                 	 					signatory : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     {
			                    	 field: 'monitoring',
			                    	 headerCellLabel : 'Monitoring',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
				             	    			   '<span class="{{col.field}} row-col">'+
				             	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				             	    			   '{{grid.appScope.monitoring(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				             	    			   '</span>'+
				             	                   '</span></div>' +
				             	                   '<div class="content-popover">'+
				             	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'monitoringTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				             		               '<script type="text/ng-template" id="monitoringTpl.html">'+
				             		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
				             		               '</script>'+
				             		               '</div>',
                 	 				columnFunctions :	{
                 	 					monitoring : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     {
			                    	 field: 'administration',
			                    	 headerCellLabel : 'Administration',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
				             	    			   '<span class="{{col.field}} row-col">'+
				             	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				             	    			   '{{grid.appScope.administration(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				             	    			   '</span>'+
				             	                   '</span></div>' +
				             	                   '<div class="content-popover">'+
				             	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'administrationTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				             		               '<script type="text/ng-template" id="administrationTpl.html">'+
				             		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
				             		               '</script>'+
				             		               '</div>',
                 	 				columnFunctions :	{
                 	 					administration : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     {
			                    	 field: 'capitalCalls',
			                    	 headerCellLabel : 'Capital Calls',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
		             	    			   		   '<span class="{{col.field}} row-col">'+
		             	    			   		   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
		             	    			   		   '{{grid.appScope.capitalCalls(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
		             	    			   		   '</span>'+
		             	    			   		   '</span></div>' +
		             	    			   		   '<div class="content-popover">'+
		             	    			   		   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'capitalCallsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
		             	    			   		   '<script type="text/ng-template" id="capitalCallsTpl.html">'+
		             	    			   		   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
		             	    			   		   '</script>'+
		             	    			   		   '</div>' ,
                 	 				columnFunctions :	{
                 	 					capitalCalls : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     {
			                    	 field: 'legal',
			                    	 headerCellLabel : 'Legal',
			                    	 isMultiple: true,
			                    	 type: 'object',
			                    	 cellClass:'multiple-col',
			                    	 minWidth:'140',
			                    	 cellTemplate :'<div class="content-participant">'+
			           	    			   		   '<span class="{{col.field}} row-col">'+
			           	    			   		   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			           	    			   		   '{{grid.appScope.legal(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			           	    			   		   '</span>'+
			           	    			   		   '</span></div>' +
			           	    			   		   '<div class="content-popover">'+
			           	    			   		   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'legalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			           	    			   		   '<script type="text/ng-template" id="legalTpl.html">'+
			           	    			   		   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
			           	    			   		   '</script>'+
			           	    			   		   '</div>',
                 	 				columnFunctions :	{
                 	 					legal : function(member){
			                 				return member.firstName+" "+ member.lastName; 
			                 			}
			                    	 }	
			                     },
			                     ];
			                 	
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
		},function(error){
			console.log(error);
		});
		
		$scope.options = { 
	     		add : function(){
	     		},
	     		scrollable:true,
	     		title:"contacts",
	     };
	})
	
	
})