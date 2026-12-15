
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Discover | FoodRadar</title>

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

        <!-- Page Header -->
        <div class="mb-4">

            <span class="eyebrow">
                <i class="bi bi-compass me-1"></i>
                YOUR NEXT STOP
            </span>

            <h1 class="fw-bold mt-2">Discover places</h1>

            <p class="text-secondary mb-0">
                Start with your location, then tune the results to your taste.
            </p>

        </div>

        <!-- Error Message -->
        <c:if test="${not empty error}">
            <div class="alert alert-warning">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <c:out value="${error}"/>
            </div>
        </c:if>

        <!-- Search Form -->
        <form method="post"
              action="${pageContext.request.contextPath}/user/places/search"
              id="searchForm"
              class="search-panel" data-base="${pageContext.request.contextPath}/user/location/"
              data-demo="${demoMode}">

            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>

            <input type="hidden" name="latitude" id="latitude">
            <input type="hidden" name="longitude" id="longitude">
            <input type="hidden" name="selection" id="selection" disabled>

            <label class="form-label fw-semibold" for="locationText">Where are you looking?</label>
            <div class="row g-2">
                <div class="col-lg-9">
                    <div class="input-group input-group-lg">
                        <span class="input-group-text bg-white"><i class="bi bi-geo-alt text-success"></i></span>
                        <input class="form-control ${not empty locationError ? 'is-invalid' : ''}"
                               name="locationText" maxlength="180" autocomplete="off"
                               value="${fn:escapeXml(request.locationText)}" id="locationText"
                               aria-describedby="locationError locationStatus" aria-controls="suggestions"
                               placeholder="Area, city or address">
                    </div>
                    <div class="field-error" id="locationError" role="alert"><c:out value="${locationError}"/></div>
                    <div id="suggestions" class="location-options" aria-label="Address suggestions"></div>
                    <div id="choices" class="location-options">
                        <c:forEach items="${choices}" var="option">
                            <button type="submit" name="selection" value="${fn:escapeXml(option.selection)}"><c:out value="${option.address}"/></button>
                        </c:forEach>
                        <c:if test="${not empty choices and not demoMode}"><div class="maps-credit">Google Maps</div></c:if>
                    </div>
                </div>
                <div class="col-lg-3">
                    <button type="button" class="btn btn-outline-success btn-lg w-100" id="locateBtn" hidden>
                        <i class="bi bi-crosshair me-1"></i> Use My Location
                    </button>
                </div>
            </div>
            <div class="d-flex flex-wrap align-items-center gap-2 mt-2">
                <span id="locationSpinner" class="spinner-border spinner-border-sm text-success" hidden></span>
                <span class="small" id="locationStatus" role="status">
                    <c:choose>
                        <c:when test="${demoMode}">Try Kharghar, Wakad or CBD Belapur.</c:when>
                        <c:otherwise>Try Sector 17, Vashi or Wakad, Pune.</c:otherwise>
                    </c:choose>
                </span>
                <button id="verifyLocation" type="button" class="btn btn-link btn-sm" hidden>Check address</button>
            </div>
            <noscript>Enter an area and select Find places. GPS and suggestions require JavaScript.</noscript>
            <%@ include file="../fragments/location.jsp"%>

            <div class="row g-4 mt-1">
                <!-- Keyword -->
                <div class="col-md-6 col-lg-4">

                    <label class="form-label fw-semibold" for="keyword">
                        <i class="bi bi-search me-1"></i>
                        Search keyword
                    </label>

                    <input class="form-control"
                           id="keyword" name="keyword" maxlength="100"
                           value="${fn:escapeXml(request.keyword)}"
                           placeholder="e.g. South Indian, cafe">

                </div>

                <!-- Radius -->
                <div class="col-md-6 col-lg-4">

                    <label class="form-label fw-semibold" for="radiusMeters">
                        <i class="bi bi-broadcast me-1"></i>
                        GPS search radius
                    </label>

                    <select class="form-select"
                            id="radiusMeters" name="radiusMeters">

                        <option value="1000" ${request.radiusMeters == 1000 ? 'selected' : ''}>1 km</option>
                        <option value="3000" ${request.radiusMeters == 3000 ? 'selected' : ''}>3 km</option>
                        <option value="5000" ${request.radiusMeters == 5000 ? 'selected' : ''}>5 km</option>
                        <option value="10000" ${request.radiusMeters == 10000 ? 'selected' : ''}>10 km</option>
                        <option value="20000" ${request.radiusMeters == 20000 ? 'selected' : ''}>20 km</option>

                    </select>

                </div>

                <!-- Price -->
                <div class="col-md-6 col-lg-4">

                    <label class="form-label fw-semibold" for="priceLevel">
                        <i class="bi bi-currency-rupee me-1"></i>
                        Price level
                    </label>

                    <select class="form-select" id="priceLevel" name="priceLevel">

                        <option value="ANY" ${request.priceLevel == 'ANY' ? 'selected' : ''}>Any price level</option>
                        <option value="PRICE_LEVEL_INEXPENSIVE" ${request.priceLevel == 'PRICE_LEVEL_INEXPENSIVE' ? 'selected' : ''}>Inexpensive</option>
                        <option value="PRICE_LEVEL_MODERATE" ${request.priceLevel == 'PRICE_LEVEL_MODERATE' ? 'selected' : ''}>Moderate</option>
                        <option value="PRICE_LEVEL_EXPENSIVE" ${request.priceLevel == 'PRICE_LEVEL_EXPENSIVE' ? 'selected' : ''}>Expensive</option>
                        <option value="PRICE_LEVEL_VERY_EXPENSIVE" ${request.priceLevel == 'PRICE_LEVEL_VERY_EXPENSIVE' ? 'selected' : ''}>Very expensive</option>

                    </select>

                </div>

                <!-- Rating -->
                <div class="col-md-6 col-lg-4">

                    <label class="form-label fw-semibold" for="minRating">
                        <i class="bi bi-star me-1"></i>
                        Minimum rating
                    </label>

                    <select class="form-select" id="minRating" name="minRating">

                        <option value="">Any rating</option>
                        <option value="3" ${request.minRating == 3 ? 'selected' : ''}>3.0+</option>
                        <option value="3.5" ${request.minRating == 3.5 ? 'selected' : ''}>3.5+</option>
                        <option value="4" ${request.minRating == 4 ? 'selected' : ''}>4.0+</option>
                        <option value="4.5" ${request.minRating == 4.5 ? 'selected' : ''}>4.5+</option>

                    </select>

                </div>

                <!-- Search Mode -->
                <div class="col-md-6 col-lg-4">

                    <label class="form-label fw-semibold" for="modeSelect">
                        <i class="bi bi-sliders me-1"></i>
                        Search mode
                    </label>

                    <select class="form-select"
                            name="mode"
                            id="modeSelect">

                        <option value="nearby">Nearby (GPS)</option>
                        <option value="text" ${request.mode == 'text' ? 'selected' : ''}>Manual area / keyword</option>

                    </select>

                </div>

                <!-- Vegetarian Filter -->
                <div class="col-md-12 col-lg-4 d-flex align-items-end">

                    <div class="form-check form-switch pb-2">

                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               name="vegetarianOnly"
                               value="true"
                               id="vegOnly" ${request.vegetarianOnly ? 'checked' : ''}>

                        <label class="form-check-label"
                               for="vegOnly">

                            <i class="bi bi-leaf me-1"></i>
                            Only places marked as serving vegetarian food

                        </label>

                    </div>

                </div>

            </div>

            <!-- Search Footer -->
            <div class="d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3 mt-4 pt-4 border-top">

                <span class="small text-secondary">
                    <i class="bi bi-info-circle me-1"></i>
                    Price and dietary fields depend on provider availability.
                </span>

                <button class="btn btn-success btn-lg px-5"
                        type="submit">

                    <i class="bi bi-search me-2"></i>
                    Find places
                    <i class="bi bi-arrow-right ms-1"></i>

                </button>

            </div>

        </form>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
