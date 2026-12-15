
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>My Searches | FoodRadar</title>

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
                <i class="bi bi-clock-history me-1"></i>
                YOUR ACTIVITY
            </span>

            <h1 class="fw-bold mt-2">My recent searches</h1>

            <p class="text-secondary mb-0">
                Your latest search filters, saved privately to your account.
            </p>

        </div>

        <div class="table-responsive bg-white border rounded-4 mt-4">

            <table class="table table-hover align-middle mb-0">

                <thead class="table-light">
                    <tr>
                        <th>
                            <i class="bi bi-search me-1"></i>
                            Keyword
                        </th>

                        <th>
                            <i class="bi bi-geo-alt me-1"></i>
                            Location
                        </th>

                        <th>
                            <i class="bi bi-broadcast me-1"></i>
                            Radius
                        </th>

                        <th>
                            <i class="bi bi-currency-rupee me-1"></i>
                            Price filter
                        </th>

                        <th>
                            <i class="bi bi-star me-1"></i>
                            Minimum rating
                        </th>

                        <th>
                            <i class="bi bi-calendar3 me-1"></i>
                            When
                        </th>
                    </tr>
                </thead>

                <tbody>

                    <c:forEach items="${history}" var="h">

                        <tr>

                            <td class="fw-semibold">
                                <c:out value="${empty h.searchKeyword ? 'Restaurants' : h.searchKeyword}"/>
                            </td>

                            <td>
                                <c:out value="${empty h.locationLabel ? 'Current location' : h.locationLabel}"/>
                            </td>

                            <td>
                                <c:choose><c:when test="${empty h.radiusMeters}">Area search</c:when><c:otherwise><c:out value="${h.radiusMeters}"/> m</c:otherwise></c:choose>
                            </td>

                            <td>
                                <c:out value="${empty h.priceFilter ? 'Any' : h.priceFilter}"/>
                            </td>

                            <td>
                                <c:out value="${empty h.ratingFilter ? 'Any' : h.ratingFilter}"/>
                            </td>

                            <td class="text-secondary small">
                                <c:out value="${h.createdAt}"/>
                            </td>

                        </tr>

                    </c:forEach>

                    <c:if test="${empty history}">

                        <tr>
                            <td colspan="6" class="text-center p-5">

                                <div class="empty-icon mx-auto mb-3">
                                    <i class="bi bi-clock-history"></i>
                                </div>

                                <h5 class="fw-semibold">
                                    No searches recorded yet
                                </h5>

                                <p class="text-secondary">
                                    Your recent searches will appear here.
                                </p>

                                <a href="${pageContext.request.contextPath}/user/search"
                                   class="btn btn-success btn-sm">
                                    <i class="bi bi-search me-1"></i>
                                    Start discovering
                                </a>

                            </td>
                        </tr>

                    </c:if>

                </tbody>

            </table>

        </div>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
