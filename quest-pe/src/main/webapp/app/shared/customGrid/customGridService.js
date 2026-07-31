app.service('gridHeaderService',function(){

	return {
		getGridHeaderTemplate : function(columnName){
			
			return  '<div class="context-menu">' +
       				'<span class="label-name" ng-click="grid.appScope.sort(col)">'+columnName+
       				'<i ng-show="grid.appScope.showFilterIcone(col)==true"  class="fa fa-filter" aria-hidden="true"></i>'+
       				'<i ng-if = "grid.appScope.showSortIcone(col)==true && (!grid.appScope.getSorter(col) || (grid.appScope.getSorter(col).column != grid.appScope.getCurrentColumn(col)))" class="fa fa-sort" aria-hidden="true"></i>' +
       				'<i ng-if = "grid.appScope.getSorter(col) && grid.appScope.getSorter(col).column == grid.appScope.getCurrentColumn(col) && grid.appScope.getSorter(col).direction == \'DESC\'" class="fa fa-sort-asc" aria-hidden="true"></i>' +
       				'<i ng-if = "grid.appScope.getSorter(col) && grid.appScope.getSorter(col).column == grid.appScope.getCurrentColumn(col) && grid.appScope.getSorter(col).direction == \'ASC\'" class="fa fa-sort-desc" aria-hidden="true"></i>' +
       				'</span>' + 
       				'<span class="context-menu-list"><i ng-click="grid.appScope.showMenu(col)" id="elem1" class="fa fa-angle-down" aria-hidden="true"></i><span>' +
       				'</div>';


		}
	}	
})