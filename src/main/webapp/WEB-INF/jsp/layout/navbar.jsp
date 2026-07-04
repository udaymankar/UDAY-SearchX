<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Reusable Navbar — included in every authenticated page via jsp:include --%>

<header class="topnav" id="topnav">

    <!-- Mobile sidebar toggle -->
    <button class="topnav-toggle d-lg-none" id="sidebarToggle" aria-label="Toggle sidebar">
        <i class="bi bi-list"></i>
    </button>

    <!-- Page Title (set by controller via request attribute) -->
    <div class="topnav-title d-none d-lg-block">
        <c:choose>
            <c:when test="${activePage eq 'dashboard'}">Dashboard</c:when>
            <c:when test="${activePage eq 'search'}">Search Documents</c:when>
            <c:when test="${activePage eq 'documents'}">My Documents</c:when>
            <c:when test="${activePage eq 'bookmarks'}">Bookmarks</c:when>
            <c:when test="${activePage eq 'history'}">Search History</c:when>
            <c:when test="${activePage eq 'upload'}">Upload Document</c:when>
            <c:otherwise>UDAY SearchX</c:otherwise>
        </c:choose>
    </div>

    <!-- Quick Search -->
    <form class="topnav-search"
          action="${pageContext.request.contextPath}/search" method="get">
        <i class="bi bi-search topnav-search-icon"></i>
        <input type="text"
               name="q"
               id="quickSearch"
               class="topnav-search-input"
               placeholder="Quick search…"
               autocomplete="off">
    </form>

    <!-- Right Controls -->
    <div class="topnav-right">

        <!-- Upload shortcut -->
        <a href="${pageContext.request.contextPath}/documents/upload"
           class="topnav-icon-btn" title="Upload Document">
            <i class="bi bi-cloud-upload"></i>
        </a>

        <!-- User Dropdown -->
        <div class="dropdown">
            <button class="topnav-avatar" id="userDropdown"
                    data-bs-toggle="dropdown" aria-expanded="false">
                <span class="avatar-initial">${sessionScope.username.substring(0,1).toUpperCase()}</span>
            </button>
            <ul class="dropdown-menu dropdown-menu-end topnav-dropdown"
                aria-labelledby="userDropdown">
                <li class="dropdown-header">
                    <span class="dropdown-username">${sessionScope.username}</span>
                    <span class="dropdown-role">${sessionScope.role}</span>
                </li>
                <li><hr class="dropdown-divider dropdown-divider-dark"></li>
                <li>
                    <a class="dropdown-item dropdown-item-dark" href="${pageContext.request.contextPath}/dashboard">
                        <i class="bi bi-grid-1x2 me-2"></i>Dashboard
                    </a>
                </li>
                <c:if test="${sessionScope.role eq 'ADMIN'}">
                    <li>
                        <a class="dropdown-item dropdown-item-dark" href="${pageContext.request.contextPath}/dashboard/admin">
                            <i class="bi bi-shield-lock me-2"></i>Admin Panel
                        </a>
                    </li>
                </c:if>
                <li><hr class="dropdown-divider dropdown-divider-dark"></li>
                <li>
                    <a class="dropdown-item dropdown-item-dark text-danger-light"
                       href="${pageContext.request.contextPath}/logout">
                        <i class="bi bi-box-arrow-right me-2"></i>Sign Out
                    </a>
                </li>
            </ul>
        </div>

    </div>
</header>
