
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin Dashboard | FoodRadar</title>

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

        <span class="eyebrow">
            <i class="bi bi-shield-lock me-1"></i>
            ADMINISTRATION
        </span>

        <h1 class="fw-bold mt-2">Platform overview</h1>

        <p class="text-secondary">
            A simple view of account and discovery activity.
        </p>

        <!-- Statistics -->
        <div class="row g-3 mt-2">

            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <small>
                        <i class="bi bi-people me-1"></i>
                        Total accounts
                    </small>
                    <strong><c:out value="${totalUsers}"/></strong>
                    <span>All roles</span>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <small>
                        <i class="bi bi-person-check me-1"></i>
                        Active users
                    </small>
                    <strong><c:out value="${activeUsers}"/></strong>
                    <span>USER accounts</span>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <small>
                        <i class="bi bi-person-x me-1"></i>
                        Inactive accounts
                    </small>
                    <strong><c:out value="${inactiveUsers}"/></strong>
                    <span>Access disabled</span>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <small>
                        <i class="bi bi-search me-1"></i>
                        Searches recorded
                    </small>
                    <strong><c:out value="${searchCount}"/></strong>
                    <span>Stored search events</span>
                </div>
            </div>

        </div>

        <!-- Admin Actions -->
        <div class="admin-action mt-4">

            <div>
                <h5 class="fw-bold">
                    <i class="bi bi-people me-2"></i>
                    Manage user accounts
                </h5>

                <p class="text-secondary mb-0">
                    Search accounts and enable or disable access.
                </p>
            </div>

            <a href="${pageContext.request.contextPath}/admin/users"
               class="btn btn-success">
                Manage users
                <i class="bi bi-arrow-right ms-1"></i>
            </a>

        </div>

        <div class="admin-action mt-3">

            <div>
                <h5 class="fw-bold">
                    <i class="bi bi-journal-text me-2"></i>
                    Manage food guides
                </h5>

                <p class="text-secondary mb-0">
                    Create and maintain food discovery guides.
                </p>
            </div>

            <a href="${pageContext.request.contextPath}/admin/guides"
               class="btn btn-outline-success">
                Manage guides
                <i class="bi bi-arrow-right ms-1"></i>
            </a>

        </div>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
