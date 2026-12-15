
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Results | FoodRadar</title>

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

        <!-- Results Header -->
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">

            <div>
                <span class="eyebrow">
                    <i class="bi bi-geo-alt me-1"></i>
                    YOUR MATCHES
                </span>

                <h1 class="fw-bold mt-2">Places to explore</h1>

                <p class="text-secondary mb-0">
                    <c:out value="${resultCount}"/>
                    matching places.
                </p>
            </div>

            <a href="${pageContext.request.contextPath}/user/search"
               class="btn btn-outline-success">
                <i class="bi bi-arrow-left me-1"></i>
                Change search
            </a>

        </div>

        <div class="mb-4"><%@ include file="../fragments/location.jsp"%></div>

        <!-- Empty Results -->
        <c:if test="${empty places}">

            <div class="empty-state">

                <div class="empty-icon">
                    <i class="bi bi-search"></i>
                </div>

                <h4>No matching places</h4>

                <p class="text-secondary">
                    No restaurants found in this area. Please try another location or change your filters.
                </p>

                <a href="${pageContext.request.contextPath}/user/search"
                   class="btn btn-success">
                    <i class="bi bi-arrow-repeat me-1"></i>
                    Try another search
                </a>

            </div>

        </c:if>

        <!-- Result Cards -->
        <div class="row g-4">

            <c:forEach items="${places}" var="place">

                <div class="col-md-6 col-xl-4">

                    <article class="place-card h-100 d-flex flex-column">

                        <!-- Card Header -->
                        <div class="place-card-top">

                            <span class="place-symbol">
                                <i class="bi bi-shop"></i>
                            </span>

                            <span class="badge-soft">

                                <c:choose>

                                    <c:when test="${place.openNow == 'OPEN'}">
                                        <i class="bi bi-clock-fill text-success me-1"></i>
                                        Open now
                                    </c:when>

                                    <c:when test="${place.openNow == 'CLOSED'}">
                                        <i class="bi bi-clock me-1"></i>
                                        Closed
                                    </c:when>

                                    <c:otherwise>
                                        <i class="bi bi-clock-history me-1"></i>
                                        Hours unknown
                                    </c:otherwise>

                                </c:choose>

                            </span>

                        </div>

                        <h5 class="fw-bold mt-3">
                            <c:out value="${place.name}"/>
                        </h5>

                        <p class="small text-secondary mb-3">
                            <i class="bi bi-geo-alt me-1"></i>
                            <c:out value="${place.address}"/>
                        </p>

                        <!-- Ratings and Distance -->
                        <div class="d-flex flex-wrap gap-3 small mb-3">

                            <span>
                                <i class="bi bi-star-fill text-warning me-1"></i>

                                <b>
                                    <c:out value="${place.rating != null ? place.rating : 'N/A'}"/>
                                </b>

                                <span class="text-secondary">
                                    (
                                    <c:out value="${place.userRatingCount != null ? place.userRatingCount : 'no reviews'}"/>
                                    )
                                </span>
                            </span>

                            <c:if test="${place.distanceKm != null}">
                                <span>
                                    <i class="bi bi-signpost-2 text-secondary me-1"></i>
                                    <c:out value="${place.distanceKm}"/> km approx.
                                </span>
                            </c:if>

                        </div>

                        <!-- Tags -->
                        <div class="d-flex flex-wrap gap-2 mb-3">

                            <span class="tag">
                                <i class="bi bi-currency-rupee me-1"></i>

                                <c:choose>

                                    <c:when test="${not empty place.priceLevel}">
                                        <c:out value="${fn:replace(place.priceLevel,'PRICE_LEVEL_','')}"/>
                                    </c:when>

                                    <c:otherwise>
                                        Price unavailable
                                    </c:otherwise>

                                </c:choose>

                            </span>

                            <span class="tag">

                                <c:choose>

                                    <c:when test="${place.servesVegetarianFood == true}">
                                        <i class="bi bi-check-circle me-1"></i>
                                        Vegetarian serving signal
                                    </c:when>

                                    <c:when test="${place.servesVegetarianFood == false}">
                                        <i class="bi bi-info-circle me-1"></i>
                                        No veg signal returned
                                    </c:when>

                                    <c:otherwise>
                                        <i class="bi bi-question-circle me-1"></i>
                                        Dietary info unknown
                                    </c:otherwise>

                                </c:choose>

                            </span>

                        </div>

                        <!-- Actions -->
                        <div class="d-flex flex-wrap gap-2 mt-auto">

                            <a class="btn btn-success btn-sm flex-grow-1"
                               href="${pageContext.request.contextPath}/user/places/${fn:escapeXml(place.id)}">

                                <i class="bi bi-eye me-1"></i>
                                View details

                            </a>

                            <c:if test="${not empty place.googleMapsUri}">

                                <a class="btn btn-outline-secondary btn-sm"
                                   target="_blank"
                                   rel="noopener noreferrer"
                                   href="${fn:escapeXml(place.googleMapsUri)}">

                                    <i class="bi bi-sign-turn-right me-1"></i>
                                    Directions

                                </a>

                            </c:if>

                        </div>

                        <!-- Favourite Form -->
                        <form method="post"
                              action="${pageContext.request.contextPath}/user/favourites"
                              class="mt-3">

                            <input type="hidden"
                                   name="${_csrf.parameterName}"
                                   value="${_csrf.token}"/>

                            <input type="hidden"
                                   name="placeId"
                                   value="${fn:escapeXml(place.id)}"/>

                            <input type="hidden"
                                   name="placeName"
                                   value="${fn:escapeXml(place.name)}"/>

                            <button type="submit"
                                    class="btn btn-outline-danger btn-sm w-100">

                                <i class="bi bi-heart me-1"></i>
                                Save to favourites

                            </button>

                        </form>

                    </article>

                </div>

            </c:forEach>

        </div>

        <p class="small text-secondary mt-4">
            Results are provider-supplied and may be limited or ranked.
            Approximate distance is straight-line distance, not travel distance.
            Price level is not an exact meal price.
        </p>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
