
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>FoodRadar | Find your next favourite</title>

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

<body>

    <%@ include file="fragments/header.jsp"%>

    <main class="container">

        <!-- Hero Section -->
        <section class="hero my-4 my-lg-5">
            <div class="row align-items-center g-4">

                <div class="col-lg-7">

                    <span class="eyebrow">
                        <span class="pulse"></span>
                        GOOD FOOD, CLOSER TO YOU
                    </span>

                    <h1 class="display-4 fw-bold mt-3">
                        Find a place that<br>
                        <span class="text-success">fits your day.</span>
                    </h1>

                    <p class="lead text-secondary mt-3">
                        Discover nearby restaurants and cafés.
                        Compare distance, ratings and indicative price levels
                        before you head out.
                    </p>

                    <div class="d-flex gap-2 flex-wrap mt-4">

                        <c:choose>
                            <c:when test="${currentRole == 'ADMIN'}">
                                <a class="btn btn-success btn-lg px-4" href="${pageContext.request.contextPath}/admin/dashboard">Open dashboard</a>
                            </c:when>
                            <c:when test="${currentRole == 'USER'}">
                                <a class="btn btn-success btn-lg px-4" href="${pageContext.request.contextPath}/user/search">Continue exploring</a>
                            </c:when>
                            <c:otherwise>
                        <a href="${pageContext.request.contextPath}/register"
                           class="btn btn-success btn-lg px-4">
                            Start exploring
                            <i class="bi bi-arrow-right ms-1"></i>
                        </a>

                        <a href="${pageContext.request.contextPath}/login"
                           class="btn btn-light btn-lg px-4">
                            I have an account
                        </a>

                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="d-flex gap-4 mt-4 small text-secondary flex-wrap">

                        <span>
                            <i class="bi bi-check-circle-fill text-success me-1"></i>
                            Location-aware
                        </span>

                        <span>
                            <i class="bi bi-check-circle-fill text-success me-1"></i>
                            Simple filters
                        </span>

                        <span>
                            <i class="bi bi-check-circle-fill text-success me-1"></i>
                            No ordering clutter
                        </span>

                    </div>

                </div>

                <!-- Hero Visual -->
                <div class="col-lg-5">

                    <div class="hero-visual">

                        <div class="food-orbit orbit-one"></div>
                        <div class="food-orbit orbit-two"></div>

                        <div class="food-center">
                            <i class="bi bi-egg-fried"></i>
                        </div>

                        <div class="float-card card-a">
                            <i class="bi bi-geo-alt-fill"></i>
                            <b>Near you</b>
                            <small>Places worth a visit</small>
                        </div>

                        <div class="float-card card-b">
                            <i class="bi bi-star-fill"></i>
                            <b>Compare</b>
                            <small>Ratings & price levels</small>
                        </div>

                        <div class="float-card card-c">
                            <i class="bi bi-heart"></i>
                            <b>Save</b>
                            <small>Your go-to spots</small>
                        </div>

                    </div>

                </div>

            </div>
        </section>

        <!-- How It Works -->
        <section id="how" class="py-5">

            <div class="text-center mb-4">

                <span class="eyebrow">HOW IT WORKS</span>

                <h2 class="fw-bold mt-2">
                    A better way to choose
                </h2>

                <p class="text-secondary">
                    Three simple steps from craving to destination.
                </p>

            </div>

            <div class="row g-3">

                <div class="col-md-4">
                    <div class="feature-card">

                        <div class="feature-icon">
                            <i class="bi bi-crosshair"></i>
                        </div>

                        <h5>Choose your area</h5>

                        <p>
                            Use your current location or enter a neighbourhood
                            manually.
                        </p>

                    </div>
                </div>

                <div class="col-md-4">
                    <div class="feature-card">

                        <div class="feature-icon">
                            <i class="bi bi-sliders"></i>
                        </div>

                        <h5>Filter what matters</h5>

                        <p>
                            Explore by radius, rating and available price information.
                        </p>

                    </div>
                </div>

                <div class="col-md-4">
                    <div class="feature-card">

                        <div class="feature-icon">
                            <i class="bi bi-sign-turn-right"></i>
                        </div>

                        <h5>Go your way</h5>

                        <p>
                            Open directions in Google Maps when you find a place
                            you like.
                        </p>

                    </div>
                </div>

            </div>

        </section>

        <!-- Information Notice -->
        <section class="notice-panel mb-5">

            <div>
                <b>One important note</b>

                <p class="mb-0 small text-secondary">
                    Price levels and dietary attributes depend on provider data.
                    They are helpful signals, not a promise of exact menu prices
                    or a complete menu.
                </p>
            </div>

            <span class="notice-icon">
                <i class="bi bi-info-circle"></i>
            </span>

        </section>

    </main>

    <%@ include file="fragments/footer.jsp"%>

</body>
</html>
