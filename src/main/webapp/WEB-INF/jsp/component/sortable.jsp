<%@ taglib prefix="core" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="sort-filter d-flex mt-4">
    ${label}
    <div class="ms-1 me-2 px-3 py-1 row">
        <c:set var="sortAsc" scope="request" value="sort=${sortable},asc"/>
        <a href="${fn:escapeXml(jspUtils.generateUrlFrom(currentUrl, currentQuery, sortAsc))}" data-my-sortable="${sortAsc}" aria-label="Trier par ${fn:escapeXml(label)} croissant">
            <i class="fa-solid fa-sort-up"></i>
        </a>
        <c:set var="sortDesc" scope="request" value="sort=${sortable},desc"/>
        <a href="${fn:escapeXml(jspUtils.generateUrlFrom(currentUrl, currentQuery, sortDesc))}" data-my-sortable="${sortDesc}" aria-label="Trier par ${fn:escapeXml(label)} décroissant">
            <i class="fa-solid fa-sort-down"></i>
        </a>
    </div>
</div>
