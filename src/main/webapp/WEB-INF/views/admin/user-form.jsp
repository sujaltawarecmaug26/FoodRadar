
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>User Account | FoodRadar</title>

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

        <div class="row justify-content-center">
            <div class="col-lg-7">

                <div class="mb-4">

                    <span class="eyebrow">
                        <i class="bi bi-person-gear me-1"></i>
                        USER MANAGEMENT
                    </span>

                    <h1 class="fw-bold mt-2">User account</h1>

                    <p class="text-secondary mb-0">
                        Create or update a platform user account.
                    </p>

                </div>

                <div class="bg-white border rounded-4 p-4">

                    <c:choose>
                        <c:when test="${not empty userId}">
                            <c:set var="formAction"
                                   value="${pageContext.request.contextPath}/admin/users/${userId}"/>
                        </c:when>

                        <c:otherwise>
                            <c:set var="formAction"
                                   value="${pageContext.request.contextPath}/admin/users"/>
                        </c:otherwise>
                    </c:choose>

                    <form:form method="post"
                               action="${formAction}"
                               modelAttribute="userForm">

                        <div class="mb-3">

                            <label class="form-label">
                                <i class="bi bi-person me-1"></i>
                                Name
                            </label>

                            <form:input path="name"
                                        cssClass="form-control"
                                        placeholder="Enter full name"/>

                            <form:errors path="name"
                                         cssClass="text-danger small"/>

                        </div>

                        <div class="mb-3">

                            <label class="form-label">
                                <i class="bi bi-envelope me-1"></i>
                                Email
                            </label>

                            <form:input path="email"
                                        type="email"
                                        cssClass="form-control"
                                        placeholder="Enter email address"/>

                            <form:errors path="email"
                                         cssClass="text-danger small"/>

                        </div>

                        <div class="mb-3">

                            <label class="form-label">
                                <i class="bi bi-lock me-1"></i>
                                Password

                                <c:if test="${not empty userId}">
                                    <small class="text-secondary">
                                        (leave blank to keep current)
                                    </small>
                                </c:if>
                            </label>

                            <form:password path="password"
                                           cssClass="form-control"
                                           placeholder="Enter password"/>

                            <form:errors path="password"
                                         cssClass="text-danger small"/>

                        </div>

                        <div class="mb-3">

                            <label class="form-label">
                                <i class="bi bi-shield-check me-1"></i>
                                Role
                            </label>

                            <form:select path="role"
                                         cssClass="form-select">

                                <form:option value="USER">USER</form:option>
                                <form:option value="ADMIN">ADMIN</form:option>

                            </form:select>
                            <form:errors path="role" cssClass="text-danger small"/>

                        </div>

                        <div class="form-check mb-4">

                            <form:errors path="active" cssClass="text-danger small"/>
                            <form:checkbox path="active"
                                           cssClass="form-check-input"/>

                            <label class="form-check-label">
                                <i class="bi bi-person-check me-1"></i>
                                Active account
                            </label>

                        </div>

                        <button type="submit" class="btn btn-success">
                            <i class="bi bi-check-circle me-1"></i>
                            Save account
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/users"
                           class="btn btn-light">
                            <i class="bi bi-x-circle me-1"></i>
                            Cancel
                        </a>

                    </form:form>

                </div>

            </div>
        </div>

    </main>

    <%@ include file="../fragments/footer.jsp"%>

</body>
</html>
