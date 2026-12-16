
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Place Details | FoodRadar</title>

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

        <a href="${pageContext.request.contextPath}/user/search"
           class="text-decoration-none">
            <i class="bi bi-arrow-left me-1"></i>
            Back to search
        </a>

        <c:set var="p" value="${details.place}"/>

        <div class="details-panel mt-3">

            <!-- Place Header -->
            <div class="d-flex flex-wrap justify-content-between align-items-start gap-3">

                <div>
                    <span class="eyebrow">
                        <i class="bi bi-geo-alt me-1"></i>
                        PLACE DETAILS
                    </span>

                    <h1 class="fw-bold mt-2">
                        <c:out value="${p.name}"/>
                    </h1>

                    <p class="text-secondary mb-0">
                        <i class="bi bi-geo-alt me-1"></i>
                        <c:out value="${p.address}"/>
                    </p>
                </div>

                <span class="rating-large">
                    <i class="bi bi-star-fill text-warning"></i>

                    <c:out value="${p.rating != null ? p.rating : 'Not rated'}"/>
                </span>

            </div>

            <!-- Details Grid -->
            <div class="row g-3 mt-3">

                <div class="col-md-6">
                    <div class="detail-item">
                        <small>
                            <i class="bi bi-currency-rupee me-1"></i>
                            Price level
                        </small>

                        <b>
                            <c:out value="${not empty p.priceLevel ? fn:replace(p.priceLevel,'PRICE_LEVEL_','') : 'Not available'}"/>
                        </b>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="detail-item">
                        <small>
                            <i class="bi bi-clock me-1"></i>
                            Opening status
                        </small>

                        <b>
                            <c:out value="${p.openNow != 'UNKNOWN' ? p.openNow : 'Not available'}"/>
                        </b>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="detail-item">
                        <small>
                            <i class="bi bi-telephone me-1"></i>
                            Phone
                        </small>

                        <b>
                            <c:out value="${not empty details.phone ? details.phone : 'Not available'}"/>
                        </b>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="detail-item">
                        <small>
                            <i class="bi bi-globe me-1"></i>
                            Website
                        </small>

                        <b>
                            <c:choose>
                                <c:when test="${not empty details.website}">
                                    <a href="${fn:escapeXml(details.website)}"
                                       target="_blank"
                                       rel="noopener noreferrer">
                                        Visit website
                                        <i class="bi bi-box-arrow-up-right ms-1"></i>
                                    </a>
                                </c:when>

                                <c:otherwise>
                                    Not available
                                </c:otherwise>
                            </c:choose>
                        </b>
                    </div>
                </div>

            </div>

            <!-- Opening Hours -->
            <h5 class="fw-bold mt-4">
                <i class="bi bi-calendar-week me-2"></i>
                Opening hours
            </h5>

            <c:choose>

                <c:when test="${not empty details.weekdayDescriptions}">

                    <ul class="hours-list">

                        <c:forEach items="${details.weekdayDescriptions}" var="line">

                            <li>
                                <i class="bi bi-clock text-secondary me-2"></i>
                                <c:out value="${line}"/>
                            </li>

                        </c:forEach>

                    </ul>

                </c:when>

                <c:otherwise>

                    <p class="text-secondary">
                        Opening hours were not returned by the provider.
                    </p>

                </c:otherwise>

            </c:choose>

            <!-- Actions -->
            <div class="d-flex flex-wrap gap-2 mt-4">

                <c:if test="${not empty p.googleMapsUri}">

                    <a class="btn btn-success"
                       target="_blank"
                       rel="noopener noreferrer"
                       href="${fn:escapeXml(p.googleMapsUri)}">

                        <i class="bi bi-map me-1"></i>
                        Open in Google Maps

                    </a>

                </c:if>

                <form method="post"
                      action="${pageContext.request.contextPath}/user/favourites">

                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}"/>

                    <input type="hidden"
                           name="placeId"
                           value="${fn:escapeXml(p.id)}"/>

                    <input type="hidden"
                           name="placeName"
                           value="${fn:escapeXml(p.name)}"/>

                    <button type="submit" class="btn btn-outline-success">
                        <i class="bi bi-heart me-1"></i>
                        Save favourite
                    </button>

                </form>

            </div>

        </div>

        <p class="small text-secondary mt-3">
            <c:choose>
                <c:when test="${demoMode}">Sample details for the project presentation.</c:when>
                <c:otherwise>Place details and ratings are supplied by Google.</c:otherwise>
            </c:choose>
            Availability of fields varies by place.
        </p>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
