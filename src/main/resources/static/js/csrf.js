(function(){
    function getMeta(name){
        var el = document.querySelector('meta[name="'+name+'"]');
        return el ? el.getAttribute('content') : null;
    }
    window.csrfHeaderName = getMeta('_csrf_header') || 'X-CSRF-TOKEN';
    window.csrfToken = getMeta('_csrf') || '';

    window.csrfFetch = function(url, options){
        options = options || {};
        options.headers = options.headers || {};
        if(window.csrfToken){
            options.headers[window.csrfHeaderName] = window.csrfToken;
        }
        // default content-type for JSON
        if(!options.headers['Content-Type'] && options.body){
            options.headers['Content-Type'] = 'application/json';
        }
        return fetch(url, options);
    };
})();
