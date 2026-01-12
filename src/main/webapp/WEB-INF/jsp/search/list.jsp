<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp" />
<div class="container mt-4">
    <h2>Recherche de voyages</h2>
    <form id="searchForm" class="row g-3 mb-3" onsubmit="return false;">
        <div class="col-md-3">
            <input type="text" class="form-control" name="city" placeholder="Ville (ex: Paris)" />
        </div>
        <div class="col-md-2">
            <input type="date" class="form-control" name="from" />
        </div>
        <div class="col-md-2">
            <input type="date" class="form-control" name="to" />
        </div>
        <div class="col-md-2">
            <input type="number" step="0.01" class="form-control" name="maxPrice" placeholder="Prix max" />
        </div>
        <div class="col-md-2">
            <button id="searchBtn" class="btn btn-primary">Rechercher</button>
        </div>
    </form>

    <div id="searchResults" class="row">
        <c:if test="${not empty results}">
            <c:forEach var="v" items="${results}">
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
        </c:if>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp" />