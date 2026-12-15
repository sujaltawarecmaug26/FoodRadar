
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Log in | FoodRadar</title>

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

            <!-- Login Header -->
            <div class="text-center mb-4">

                <div class="auth-icon">
                    <i class="bi bi-geo-alt"></i>
                </div>

                <h2 class="fw-bold">Welcome back</h2>

                <p class="text-secondary">
                    Sign in to discover places around you.
                </p>

            </div>

            <c:if test="${param.expired != null}">
                <div class="alert alert-warning">Sign in to continue. Open pages may expire after inactivity.</div>
            </c:if>
            <c:if test="${param.changed != null}">
                <div class="alert alert-warning">Your account has changed. Sign in again if your account is active.</div>
            </c:if>

            <c:if test="${param.error != null}">
                <div class="alert alert-danger">
                    Invalid email or password, or your account is inactive.
                </div>
            </c:if>

            <c:if test="${param.disabled != null}">
                <div class="alert alert-warning">
                    Your account is inactive.
                    Please contact the administrator.
                </div>
            </c:if>

            <c:if test="${param.logout != null}">
                <div class="alert alert-success">
                    You have signed out.
                </div>
            </c:if>

            <c:if test="${param.registered != null}">
                <div class="alert alert-success">
                    Account created. You can sign in now.
                </div>
            </c:if>

            <!-- Login Form -->
            <form id="loginForm" method="post"
                  action="${pageContext.request.contextPath}/login">

                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}" />

                <div class="mb-3">

                    <label class="form-label" for="loginEmail">Email address</label>
                    <input class="form-control form-control-lg ${param.invalidEmail != null ? 'is-invalid' : ''}"
                           type="text" inputmode="email" autocapitalize="none" spellcheck="false"
                           name="username" id="loginEmail" required maxlength="190" autocomplete="username"
                           aria-describedby="loginEmailFeedback" placeholder="you@example.com">
                    <div class="field-error" id="loginEmailFeedback" aria-live="polite"><c:if test="${param.invalidEmail != null}">Invalid email address. Please enter a valid email address such as suraj@gmail.com.</c:if></div>
                </div>

                <div class="mb-4">

                    <label class="form-label" for="loginPassword">
                        Password
                    </label>

                    <input class="form-control form-control-lg"
                           type="password"
                           name="password" id="loginPassword" aria-describedby="loginPasswordFeedback"
                           required
                           autocomplete="current-password"
                           placeholder="Your password">
                    <div class="field-error" id="loginPasswordFeedback" aria-live="polite"></div>

                </div>


                <button type="submit"
                        class="btn btn-success btn-lg w-100">
                    <i class="bi bi-box-arrow-in-right me-2"></i>
                    Sign in
                </button>

            </form>

            <!-- Registration Link -->
            <p class="text-center small mt-4 mb-0">

                New to FoodRadar?

                <a href="${pageContext.request.contextPath}/register">
                    Create an account
                </a>

            </p>

        </div>

    </div>

    <%@ include file="../fragments/footer.jsp"%>
    <script src="${pageContext.request.contextPath}/js/login-validation.js" defer></script>

</body>
</html>
