
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>${pageTitle} | FoodRadar</title>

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
                        <i class="bi bi-journal-text me-1"></i>
                        FOOD GUIDE MANAGEMENT
                    </span>

                    <h1 class="fw-bold mt-2">
                        <c:out value="${pageTitle}"/>
                    </h1>

                    <p class="text-secondary mb-0">
                        Add or update a food discovery guide.
                    </p>
                </div>

                <div class="bg-white border rounded-4 p-4">

                    <c:choose>
                        <c:when test="${not empty guideId}">
                            <c:set var="formAction"
                                   value="${pageContext.request.contextPath}/admin/guides/${guideId}"/>
                        </c:when>

                        <c:otherwise>
                            <c:set var="formAction"
                                   value="${pageContext.request.contextPath}/admin/guides"/>
                        </c:otherwise>
                    </c:choose>

                    <form:form method="post"
                               action="${formAction}"
                               modelAttribute="guideForm">

                        <div class="mb-3">
                            <label class="form-label">
                                <i class="bi bi-type me-1"></i>
                                Title
                            </label>

                            <form:input path="title"
                                        cssClass="form-control"
                                        placeholder="Enter guide title"/>

                            <form:errors path="title"
                                         cssClass="text-danger small"/>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">
                                <i class="bi bi-geo-alt me-1"></i>
                                Area
                            </label>

                            <form:input path="area"
                                        cssClass="form-control"
                                        placeholder="Enter area or location"/>

                            <form:errors path="area"
                                         cssClass="text-danger small"/>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">
                                <i class="bi bi-tag me-1"></i>
                                Category / Cuisine
                            </label>

                            <form:input path="category"
                                        cssClass="form-control"
                                        placeholder="e.g. Italian, Street Food"/>

                            <form:errors path="category"
                                         cssClass="text-danger small"/>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">
                                <i class="bi bi-card-text me-1"></i>
                                Description
                            </label>

                            <form:textarea path="description"
                                           cssClass="form-control"
                                           rows="4"
                                           placeholder="Write a short guide description"/>

                            <form:errors path="description"
                                         cssClass="text-danger small"/>
                        </div>

                        <div class="form-check mb-4">
                            <form:checkbox path="active"
                                           cssClass="form-check-input"/>

                            <label class="form-check-label">
                                <i class="bi bi-eye me-1"></i>
                                Visible to users
                            </label>
                        </div>

                        <button type="submit" class="btn btn-success">
                            <i class="bi bi-check-circle me-1"></i>
                            Save guide
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/guides"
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
