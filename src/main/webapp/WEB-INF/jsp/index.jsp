<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="fragments/header.jsp" />
<div class="container mt-4">
    <h1>VoyageConnect</h1>
    <p>Bienvenue sur VoyageConnect — trouvez votre prochain voyage.</p>

    <h2>Offres récentes</h2>
    <c:if test="${not empty voyages}">
        <div class="row">
            <c:forEach var="v" items="${voyages}">
                <div class="col-md-4">
                    <div class="card mb-3">
                        <div class="card-body">
                            <h5 class="card-title">${v.title}</h5>
                            <p class="card-text">${v.destination.city} — ${v.type}</p>
                            <p class="card-text"><strong>${v.price}</strong> €</p>
                            <a href="/details/${v.id}" class="btn btn-primary">Détails</a>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>
<jsp:include page="fragments/footer.jsp" />
