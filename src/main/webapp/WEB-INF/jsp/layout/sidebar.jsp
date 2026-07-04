<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Reusable Sidebar — included in every authenticated page via jsp:include --%>

<aside class="sidebar" id="sidebar">

    <!-- Brand -->
    <div class="sidebar-brand">
        <div class="sidebar-brand-icon">
            <i class="bi bi-search-heart"></i>
        </div>
        <span class="sidebar-brand-name">UDAY SearchX</span>
    </div>

    <!-- Navigation -->
    <nav class="sidebar-nav">

        <div class="sidebar-nav-label">MAIN</div>

        <a href="${pageContext.request.contextPath}/dashboard"
           class="sidebar-link ${activePage eq 'dashboard' ? 'active' : ''}">
            <i class="bi bi-grid-1x2"></i>
            <span>Dashboard</span>
        </a>

        <a href="${pageContext.request.contextPath}/search"
           class="sidebar-link ${activePage eq 'search' ? 'active' : ''}">
            <i class="bi bi-search"></i>
            <span>Search</span>
        </a>

        <a href="${pageContext.request.contextPath}/documents/upload"
           class="sidebar-link ${activePage eq 'upload' ? 'active' : ''}">
            <i class="bi bi-cloud-upload"></i>
            <span>Upload</span>
        </a>

        <a href="${pageContext.request.contextPath}/documents"
           class="sidebar-link ${activePage eq 'documents' ? 'active' : ''}">
            <i class="bi bi-folder2-open"></i>
            <span>My Documents</span>
        </a>

        <div class="sidebar-nav-label" style="margin-top:1.5rem;">LIBRARY</div>

        <a href="${pageContext.request.contextPath}/bookmarks"
           class="sidebar-link ${activePage eq 'bookmarks' ? 'active' : ''}">
            <i class="bi bi-bookmark-star"></i>
            <span>Bookmarks</span>
        </a>

        <a href="${pageContext.request.contextPath}/history"
           class="sidebar-link ${activePage eq 'history' ? 'active' : ''}">
            <i class="bi bi-clock-history"></i>
            <span>Search History</span>
        </a>

        <!-- Admin-only -->
        <c:if test="${sessionScope.role eq 'ADMIN'}">
            <div class="sidebar-nav-label" style="margin-top:1.5rem;">ADMIN</div>
            <a href="${pageContext.request.contextPath}/dashboard/admin"
               class="sidebar-link ${activePage eq 'admin' ? 'active' : ''}">
                <i class="bi bi-shield-lock"></i>
                <span>Admin Panel</span>
            </a>
        </c:if>

    </nav>

    <!-- User Info Footer -->
    <div class="sidebar-footer">
        <div class="sidebar-user">
            <div class="sidebar-avatar">${sessionScope.username.substring(0,1).toUpperCase()}</div>
            <div class="sidebar-user-info">
                <span class="sidebar-username">${sessionScope.username}</span>
                <span class="sidebar-role">${sessionScope.role}</span>
            </div>
        </div>
        <a href="${pageContext.request.contextPath}/logout"
           class="sidebar-logout" title="Sign out">
            <i class="bi bi-box-arrow-right"></i>
        </a>
    </div>

</aside>
