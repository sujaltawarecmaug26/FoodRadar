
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

        <!-- Page Header -->
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">

            <div>
                <span class="eyebrow">
                    <i class="bi bi-shield-lock me-1"></i>
                    ADMIN
                </span>

                <h1 class="fw-bold mt-2">Food guides</h1>

                <p class="text-secondary mb-0">
                    Curate helpful area and cuisine discovery guides.
                </p>
            </div>

            <a href="${pageContext.request.contextPath}/admin/guides/new"
               class="btn btn-success">
                <i class="bi bi-plus-lg me-1"></i>
                Add guide
            </a>

        </div>

        <!-- Success Message -->
        <c:if test="${not empty success}">
            <div class="alert alert-success mt-4">
                <i class="bi bi-check-circle-fill me-2"></i>
                <c:out value="${success}"/>
            </div>
        </c:if>

        <!-- Guides Table -->
        <div class="table-responsive bg-white rounded-4 border mt-4">

            <table class="table align-middle mb-0">

                <thead>
                    <tr>
                        <th>Title</th>
                        <th>Area</th>
                        <th>Category</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>

                    <c:forEach items="${guides}" var="g">
                        <tr>

                            <td class="fw-semibold">
                                <c:out value="${g.title}"/>
                            </td>

                            <td>
                                <i class="bi bi-geo-alt text-secondary me-1"></i>
                                <c:out value="${g.area}"/>
                            </td>

                            <td>
                                <c:out value="${g.category}"/>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${g.active}">
                                        <span class="badge text-bg-success">
                                            <i class="bi bi-check-circle me-1"></i>
                                            Active
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="badge text-bg-secondary">
                                            <i class="bi bi-eye-slash me-1"></i>
                                            Hidden
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <div class="d-flex gap-2">

                                    <a class="btn btn-sm btn-outline-success"
                                       href="${pageContext.request.contextPath}/admin/guides/${g.id}/edit">
                                        <i class="bi bi-pencil-square me-1"></i>
                                        Edit
                                    </a>

                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/guides/${g.id}/delete">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}"/>

                                        <button type="submit"
                                                class="btn btn-sm btn-outline-danger"
                                                onclick="return confirm('Delete this guide?')">
                                            <i class="bi bi-trash me-1"></i>
                                            Delete
                                        </button>

                                    </form>

                                </div>
                            </td>

                        </tr>
                    </c:forEach>

                    <c:if test="${empty guides}">
                        <tr>
                            <td colspan="5" class="text-center p-5">

                                <i class="bi bi-journal-x fs-2 text-secondary"></i>

                                <p class="text-secondary mt-2 mb-0">
                                    No guides yet.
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
