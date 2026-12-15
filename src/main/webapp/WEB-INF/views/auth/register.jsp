
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="form"
    uri="http://www.springframework.org/tags/form"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Create account | FoodRadar</title>

    <!-- Bootstrap CSS -->
    <link href="${pageContext.request.contextPath}/vendor/bootstrap/bootstrap.min.css"
          rel="stylesheet">

    <!-- Bootstrap Icons -->
    <link href="${pageContext.request.contextPath}/vendor/bootstrap/bootstrap-icons.min.css"
          rel="stylesheet">

    <!-- FoodRadar Custom CSS -->
    <link href="${pageContext.request.contextPath}/css/app.css"
          rel="stylesheet">
</head>

<body class="auth-bg">

    <%@ include file="../fragments/header.jsp"%>

    <div class="container auth-wrap">

        <div class="auth-card">

            <!-- Registration Header -->
            <div class="text-center mb-4">

                <div class="auth-icon">
                    <i class="bi bi-person-plus"></i>
                </div>

                <h2 class="fw-bold">Create your account</h2>

                <p class="text-secondary">
                    A few details, then you're ready to explore.
                </p>

            </div>

            <!-- Registration Error -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger">
                    <c:out value="${error}" />
                </div>
            </c:if>

            <!-- Registration Form -->
            <form:form method="post"
                       id="registerForm" modelAttribute="registerRequest">

                <div class="mb-3">
                    <label class="form-label" for="name">Full name</label>
                    <form:input path="name" required="required" maxlength="100" autocomplete="name"
                        cssClass="form-control form-control-lg" cssErrorClass="form-control form-control-lg is-invalid"
                        aria-describedby="nameFeedback" placeholder="Your name" />
                    <div id="nameFeedback" class="field-error" aria-live="polite"><form:errors path="name"/></div>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="email">Email address</label>
                    <form:input path="email" required="required" maxlength="190" inputmode="email" autocapitalize="none" spellcheck="false" autocomplete="email"
                        cssClass="form-control form-control-lg" cssErrorClass="form-control form-control-lg is-invalid"
                        aria-describedby="emailFeedback" placeholder="you@example.com" />
                    <div id="emailFeedback" class="field-error" aria-live="polite"><form:errors path="email"/></div>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="password">Password</label>
                    <form:password path="password" required="required" minlength="8" maxlength="72" autocomplete="new-password"
                        cssClass="form-control form-control-lg" cssErrorClass="form-control form-control-lg is-invalid"
                        aria-describedby="passwordFeedback" placeholder="At least 8 characters" />
                    <div id="passwordFeedback" class="field-error" aria-live="polite"><form:errors path="password"/></div>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="confirmPassword">Confirm password</label>
                    <form:password path="confirmPassword" required="required" maxlength="72" autocomplete="new-password"
                        cssClass="form-control form-control-lg" cssErrorClass="form-control form-control-lg is-invalid"
                        aria-describedby="confirmPasswordFeedback" placeholder="Re-enter password" />
                    <div id="confirmPasswordFeedback" class="field-error" aria-live="polite"><form:errors path="confirmPassword"/></div>
                </div>

                <button type="submit"
                        class="btn btn-success btn-lg w-100">

                    <i class="bi bi-person-check me-2"></i>
                    Create account

                </button>

            </form:form>

            <!-- Login Link -->
            <p class="text-center small mt-4 mb-0">

                Already registered?

                <a href="${pageContext.request.contextPath}/login">
                    Sign in
                </a>

            </p>

        </div>

    </div>

    <%@ include file="../fragments/footer.jsp"%>

    <script src="${pageContext.request.contextPath}/js/login-validation.js" defer></script>
</body>
</html>
