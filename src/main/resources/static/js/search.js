document.addEventListener('DOMContentLoaded', function(){
    const form = document.getElementById('searchForm');
    if(!form) return;
    form.addEventListener('submit', function(e){
        e.preventDefault();
        const params = new URLSearchParams();
        const city = form.querySelector('[name=city]').value;
        const from = form.querySelector('[name=from]').value;
        const to = form.querySelector('[name=to]').value;
        const maxPrice = form.querySelector('[name=maxPrice]').value;
        if(city) params.append('dest', city);
        if(from) params.append('from', from);
        if(to) params.append('to', to);
        if(maxPrice) params.append('maxPrice', maxPrice);
        window.csrfFetch('/api/voyages?' + params.toString())
            .then(r => r.json())
            .then(data => {
                const container = document.getElementById('searchResults');
                container.innerHTML = '';
                if(!data || data.length === 0){
                    container.innerHTML = '<p>Aucun résultat.</p>';
                    return;
                }
                data.forEach(v => {
                    const col = document.createElement('div');
                    col.className = 'col-md-4';
                    col.innerHTML = `<div class="card mb-3"><div class="card-body"><h5 class="card-title">${v.title}</h5><p class="card-text">${v.destination?v.destination.city:''} — ${v.type}</p><p class="card-text"><strong>${v.price}</strong> €</p><a href="/details/${v.id}" class="btn btn-primary">Détails</a> <button class="btn btn-sm btn-success ms-2" onclick="addToCart(${v.id})">Ajouter</button></div></div>`;
                    container.appendChild(col);
                });
            }).catch(err => { console.error(err); alert('Erreur lors de la recherche'); });
    });
});
