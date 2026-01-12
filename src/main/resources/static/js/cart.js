function addToCart(voyageId){
    window.csrfFetch('/api/panier/add', {
        method: 'POST',
        body: JSON.stringify({ voyageId: voyageId })
    }).then(r => {
        if(!r.ok) throw new Error('Erreur API');
        return r.json();
    }).then(cart => {
        localStorage.setItem('vc_cart', JSON.stringify(cart));
        const msg = document.getElementById('addToCartMsg');
        if(msg) msg.innerHTML = '<div class="alert alert-success">Ajouté au panier</div>';
        else alert('Ajouté au panier');
    }).catch(err => {
        console.error(err);
        alert('Impossible d\'ajouter au panier');
    });
}

function loadCart(){
    const raw = localStorage.getItem('vc_cart');
    if(!raw) return [];
    try{ return JSON.parse(raw); }catch(e){ return []; }
}
