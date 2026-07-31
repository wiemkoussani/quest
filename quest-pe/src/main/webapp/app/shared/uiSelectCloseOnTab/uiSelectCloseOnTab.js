app.directive('uiSelectCloseOnTab',function(){
	return {
        require: 'uiSelect',
        link: function(scope, element, attrs, $select) {
            var searchInput = element.querySelectorAll('input.ui-select-search');
            searchInput.focus(function() {
            	$select.activate(); 	
            });
            
            searchInput.on('keydown', {select: $select}, function(event) {
                if(event.keyCode == 9) {
                	if($select.selected > 0){		
                		var length = $select.selected.length;
                		if($select.selected[length-1].id === undefined && $select.ngModel.$$rawModelValue[length-1].id === undefined){
                    		$select.ngModel.$$rawModelValue.pop();
                    		$select.selected.pop();
                    	}
                    	$select.close();	
                	}else{
                		$select.close();
                	}
                	
                }
            });
        }
    };
});
