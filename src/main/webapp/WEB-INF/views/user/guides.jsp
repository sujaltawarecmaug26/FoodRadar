
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Food Guides | FoodRadar</title>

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
                <i class="bi bi-compass me-1"></i>
                EXPLORE LOCAL FOOD
            </span>

            <h1 class="fw-bold mt-2">Food guides</h1>

            <p class="text-secondary mb-0">
                Short, curated discovery notes from the FoodRadar team.
            </p>

        </div>

        <!-- Search -->
        <form class="row g-2 my-4" method="get">

            <div class="col-md-9">
                <div class="input-group">
                    <span class="input-group-text bg-white">
                        <i class="bi bi-search"></i>
                    </span>

                    <input class="form-control"
                           name="q"
                           value="<c:out value='${q}'/>"
                           placeholder="Search by area or guide title">
                </div>
            </div>

            <div class="col-md-3">
                <button type="submit" class="btn btn-success w-100">
                    <i class="bi bi-search me-1"></i>
                    Search guides
                </button>
            </div>

        </form>

        <!-- Guide Cards -->
        <div class="row g-4">

            <c:forEach items="${guides}" var="g">

                <div class="col-md-6 col-lg-4">

                    <article class="card h-100 border-0 shadow-sm rounded-4">

                        <div class="card-body p-4 d-flex flex-column">

                            <div class="d-flex align-items-center justify-content-between mb-3">

                                <span class="badge text-bg-success-subtle">
                                    <i class="bi bi-tag me-1"></i>
                                    <c:out value="${g.category}"/>
                                </span>

                                <i class="bi bi-journal-richtext text-success fs-4"></i>

                            </div>

                            <h3 class="h5 fw-bold">
                                <c:out value="${g.title}"/>
                            </h3>

                            <p class="text-secondary small mb-3">
                                <i class="bi bi-geo-alt me-1"></i>
                                <c:out value="${g.area}"/>
                            </p>

                            <p class="mb-0">
                                <c:out value="${g.description}"/>
                            </p>

                        </div>

                    </article>

                </div>

            </c:forEach>

        </div>

        <c:if test="${empty guides}">

            <div class="empty-state mt-4">

                <div class="empty-icon">
                    <i class="bi bi-journal-x"></i>
                </div>

                <h4>No guides found</h4>

                <p class="text-secondary">
                    No guides match your search yet.
                </p>

                <a href="${pageContext.request.contextPath}/guides"
                   class="btn btn-outline-success">
                    View all guides
                </a>

            </div>

        </c:if>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
