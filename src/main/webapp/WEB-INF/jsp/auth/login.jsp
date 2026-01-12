<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp" />
<div class="container mt-4">
    <h2>Login</h2>
    <form method="post" action="/login">
        <div class="mb-3">
            <label for="username" class="form-label">Username</label>
            <input type="text" class="form-control" id="username" name="username" />
        </div>
        <div class="mb-3">
            <label for="password" class="form-label">Password</label>
            <input type="password" class="form-control" id="password" name="password" />
        </div>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <c:if test="${param.error != null}">
            <div class="alert alert-danger mt-2">Authentification échouée. Vérifiez vos identifiants.</div>
        </c:if>
        <c:if test="${param.logout != null}">
            <div class="alert alert-success mt-2">Vous êtes déconnecté.</div>
        </c:if>
        <button type="submit" class="btn btn-primary">Login</button>
    </form>
</div>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp" />