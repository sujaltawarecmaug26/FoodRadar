<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
         
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-light bg-white border-bottom sticky-top">
 <div class="container"><a class="navbar-brand fw-bold text-success" href="${pageContext.request.contextPath}/"><span class="brand-mark">F</span> FoodRadar</a>
 <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMain"><span class="navbar-toggler-icon"></span></button>
 <div class="collapse navbar-collapse" id="navMain">
  <ul class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
   <c:choose><c:when test="${currentRole == 'ADMIN'}">
    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/users">Users</a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/guides">Food guides</a></li>
   </c:when><c:when test="${currentRole == 'USER'}">
    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/search">Discover</a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/favourites">Favourites</a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/user/history">My searches</a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/guides">Food guides</a></li>
   </c:when><c:otherwise><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/#how">How it works</a></li></c:otherwise></c:choose>
   <c:choose><c:when test="${currentUserName != null}">
    <li class="nav-item"><span class="small text-secondary px-2">Hi, <c:out value="${currentUserName}"/></span></li>
    <li class="nav-item"><form method="post" action="${pageContext.request.contextPath}/logout" class="m-0"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/><button class="btn btn-outline-secondary btn-sm">Sign out</button></form></li>
   </c:when><c:otherwise><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login">Log in</a></li><li class="nav-item"><a class="btn btn-success btn-sm px-3" href="${pageContext.request.contextPath}/register">Create account</a></li></c:otherwise></c:choose>
  </ul>
 </div></div>
</nav>
<c:if test="${demoMode}">
    <div class="bg-warning-subtle border-bottom py-2 text-center small">
        Demo mode · Sample places and temporary data
    </div>
</c:if>
