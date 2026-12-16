
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Favourites | FoodRadar</title>

    <link href="${pageContext.request.contextPath}/vendor/bootstrap/bootstrap.min.css"
          rel="stylesheet">

    <link href="${pageContext.request.contextPath}/vendor/bootstrap/bootstrap-icons.min.css"
          rel="stylesheet">

    <link href="${pageContext.request.contextPath}/css/app.css"
          rel="stylesheet">
</head>

<body>

    <%@ include file="../fragments/header.jsp"%>

    <main class="container py-5">

        <div class="mb-4">
            <span class="eyebrow">
                <i class="bi bi-heart me-1"></i>
                YOUR SHORTLIST
            </span>

            <h1 class="fw-bold mt-2">Saved places</h1>

            <p class="text-secondary mb-0">
                Keep the places you want to come back to.
            </p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-warning"><c:out value="${error}"/></div>
        </c:if>

        <c:if test="${not empty success}">
            <div class="alert alert-success">
                <i class="bi bi-check-circle-fill me-2"></i>
                <c:out value="${success}"/>
            </div>
        </c:if>

        <c:choose>

            <c:when test="${empty favourites}">

                <div class="empty-state">

                    <div class="empty-icon">
                        <i class="bi bi-heart"></i>
                    </div>

                    <h4>No favourites yet</h4>

                    <p class="text-secondary">
                        Save a place from your search results to see it here.
                    </p>

                    <a href="${pageContext.request.contextPath}/user/search"
                       class="btn btn-success">
                        <i class="bi bi-search me-1"></i>
                        Discover places
                    </a>

                </div>

            </c:when>

            <c:otherwise>

                <div class="row g-4">

                    <c:forEach items="${favourites}" var="f">

                        <div class="col-md-6 col-lg-4">

                            <article class="place-card h-100 d-flex flex-column">

                                <div class="d-flex align-items-center justify-content-between">

                                    <div class="place-symbol">
                                        <i class="bi bi-heart-fill"></i>
                                    </div>

                                    <span class="badge text-bg-success-subtle">
                                        Saved place
                                    </span>

                                </div>

                                <h5 class="fw-bold mt-3">
                                    <c:out value="${f.placeName}"/>
                                </h5>

                                <p class="small text-secondary mb-4">
                                    <i class="bi bi-bookmark-check me-1"></i>
                                    Saved to your favourites
                                </p>

                                <div class="d-flex flex-wrap gap-2 mt-auto">

                                    <a class="btn btn-success btn-sm flex-grow-1"
                                       href="${pageContext.request.contextPath}/user/places/${fn:escapeXml(f.googlePlaceId)}">
                                        <i class="bi bi-eye me-1"></i>
                                        View details
                                    </a>

                                    <form method="post"
                                          action="${pageContext.request.contextPath}/user/favourites/${f.id}/delete">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}"/>

                                        <button type="submit"
                                                class="btn btn-outline-danger btn-sm">
                                            <i class="bi bi-trash me-1"></i>
                                            Remove
                                        </button>

                                    </form>

                                </div>

                            </article>

                        </div>

                    </c:forEach>

                </div>

            </c:otherwise>

        </c:choose>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
