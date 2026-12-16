
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Manage Users | FoodRadar</title>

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
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-3">

            <div>
                <span class="eyebrow">
                    <i class="bi bi-shield-lock me-1"></i>
                    ADMINISTRATION
                </span>

                <h1 class="fw-bold mt-2">User accounts</h1>

                <p class="text-secondary mb-0">
                    View, search and manage platform users.
                </p>
            </div>

            <div class="d-flex flex-wrap gap-2">

                <!-- Search Form -->
                <form class="d-flex gap-2" method="get">

                    <input class="form-control"
                           name="q"
                           value="<c:out value='${q}'/>"
                           placeholder="Search name or email">

                    <button type="submit"
                            class="btn btn-outline-success">
                        <i class="bi bi-search me-1"></i>
                        Search
                    </button>

                </form>

                <a class="btn btn-success"
                   href="${pageContext.request.contextPath}/admin/users/new">
                    <i class="bi bi-person-plus me-1"></i>
                    Add user
                </a>

            </div>

        </div>

        <!-- Success Message -->
        <c:if test="${not empty success}">
            <div class="alert alert-success mt-3">
                <i class="bi bi-check-circle-fill me-2"></i>
                <c:out value="${success}"/>
            </div>
        </c:if>

        <!-- Error Message -->
        <c:if test="${not empty error}">
            <div class="alert alert-warning mt-3">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <c:out value="${error}"/>
            </div>
        </c:if>

        <!-- Users Table -->
        <div class="table-responsive bg-white rounded-4 border mt-4">

            <table class="table align-middle mb-0">

                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>

                    <c:forEach items="${users}" var="u">
                        <tr>

                            <td class="fw-semibold">
                                <i class="bi bi-person-circle text-secondary me-1"></i>
                                <c:out value="${u.name}"/>
                            </td>

                            <td>
                                <i class="bi bi-envelope text-secondary me-1"></i>
                                <c:out value="${u.email}"/>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${u.role == 'ADMIN'}">
                                        <span class="badge text-bg-dark">
                                            <i class="bi bi-shield-lock me-1"></i>
                                            ADMIN
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="badge text-bg-light border text-dark">
                                            <i class="bi bi-person me-1"></i>
                                            USER
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${u.active}">
                                        <span class="badge text-bg-success">
                                            <i class="bi bi-check-circle me-1"></i>
                                            Active
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="badge text-bg-secondary">
                                            <i class="bi bi-x-circle me-1"></i>
                                            Inactive
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <div class="d-flex gap-2">

                                    <a class="btn btn-sm btn-outline-success"
                                       href="${pageContext.request.contextPath}/admin/users/${u.id}/edit">
                                        <i class="bi bi-pencil-square me-1"></i>
                                        Edit
                                    </a>

                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/users/${u.id}/delete">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}"/>

                                        <button type="submit"
                                                class="btn btn-sm btn-outline-danger"
                                                onclick="return confirm('Delete this user?')">
                                            <i class="bi bi-trash me-1"></i>
                                            Delete
                                        </button>

                                    </form>

                                </div>
                            </td>

                        </tr>
                    </c:forEach>

                    <c:if test="${empty users}">
                        <tr>
                            <td colspan="5" class="text-center p-5">

                                <i class="bi bi-people fs-2 text-secondary"></i>

                                <p class="text-secondary mt-2 mb-0">
                                    No users found.
                                </p>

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
