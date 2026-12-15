<section class="location-card" id="addressCard" aria-live="polite" ${empty resolved ? 'hidden' : ''}>
    <div class="d-flex align-items-center flex-wrap gap-2 mb-2">
        <i class="bi bi-geo-alt-fill text-success" aria-hidden="true"></i>
        <h2 class="eyebrow mb-0" id="addressTitle">${resolved.gps ? 'Your Current Location' : 'Selected Location'}</h2>
        <c:choose>
            <c:when test="${empty resolved}">
                <button type="button" id="changeLocation" class="btn btn-link btn-sm ms-auto">Change Location</button>
            </c:when>
            <c:otherwise>
                <a class="btn btn-link btn-sm ms-auto" href="${pageContext.request.contextPath}/user/search">Change Location</a>
            </c:otherwise>
        </c:choose>
    </div>
    <p id="fullAddress" class="fs-5 fw-semibold mb-1"><c:out value="${resolved.address}"/></p>
    <dl id="addressFields" class="address-fields">
        <c:forEach items="${resolved.fields}" var="part">
            <div><dt><c:out value="${part.key}"/></dt><dd><c:out value="${part.value}"/></dd></div>
        </c:forEach>
    </dl>
    <c:if test="${not demoMode}"><div class="maps-credit">Google Maps</div></c:if>
</section>
