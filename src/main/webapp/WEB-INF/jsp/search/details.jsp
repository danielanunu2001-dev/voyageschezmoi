<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp" />
<div class="container mt-4">
    <h2>${voyage.title}</h2>
    <p><strong>Destination:</strong> ${voyage.destination.city}, ${voyage.destination.country}</p>
    <p><strong>Dates:</strong> ${voyage.startDate} - ${voyage.endDate}</p>
    <p><strong>Type:</strong> ${voyage.type}</p>
    <p><strong>Prix:</strong> ${voyage.price} €</p>
    <p><strong>Places disponibles:</strong> ${voyage.seatsAvailable}</p>

    <button class="btn btn-success" type="button" onclick="addToCart(${voyage.id})">Ajouter au panier</button>
    <input type="hidden" id="voyage-id" value="${voyage.id}" />
    <div id="addToCartMsg" class="mt-2"></div>
</div>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp" />