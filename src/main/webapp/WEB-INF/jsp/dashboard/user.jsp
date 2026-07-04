<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — UDAY SearchX</title>
    <meta name="description" content="Your UDAY SearchX dashboard — recent documents, bookmarks, and search history.">

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">

    <!-- Bootstrap 5.3 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

    <style>
        /* ═══════════════════════════════════════════════════
           DESIGN TOKENS
        ═══════════════════════════════════════════════════ */
        :root {
            --bg:          #0d0d1a;
            --sidebar-bg:  #111128;
            --sidebar-w:   260px;
            --nav-h:       64px;
            --card-bg:     rgba(255,255,255,0.04);
            --card-border: rgba(255,255,255,0.07);
            --primary:     #6366f1;
            --primary-d:   #4f46e5;
            --surface:     rgba(255,255,255,0.05);
            --text:        #f1f5f9;
            --text-muted:  rgba(255,255,255,0.45);
            --radius:      14px;
        }

        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
            overflow-x: hidden;
        }

        /* ═══════════════════════════════════════════════════
           SIDEBAR
        ═══════════════════════════════════════════════════ */
        .sidebar {
            position: fixed;
            left: 0; top: 0; bottom: 0;
            width: var(--sidebar-w);
            background: var(--sidebar-bg);
            border-right: 1px solid rgba(255,255,255,0.06);
            display: flex;
            flex-direction: column;
            z-index: 1000;
            transition: transform 0.3s cubic-bezier(.4,0,.2,1);
        }

        .sidebar-brand {
            display: flex;
            align-items: center;
            gap: 0.75rem;
            padding: 1.25rem 1.5rem 1rem;
            border-bottom: 1px solid rgba(255,255,255,0.05);
        }

        .sidebar-brand-icon {
            width: 36px; height: 36px;
            border-radius: 10px;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            display: flex; align-items: center; justify-content: center;
            font-size: 1rem; color: #fff;
            box-shadow: 0 4px 12px rgba(99,102,241,0.35);
            flex-shrink: 0;
        }

        .sidebar-brand-name {
            font-size: 0.95rem;
            font-weight: 700;
            background: linear-gradient(135deg, #a5b4fc, #c4b5fd);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
            letter-spacing: -0.3px;
        }

        .sidebar-nav {
            flex: 1;
            padding: 1rem 0.75rem;
            overflow-y: auto;
        }

        .sidebar-nav-label {
            font-size: 0.65rem;
            font-weight: 600;
            letter-spacing: 0.08em;
            color: var(--text-muted);
            padding: 0.25rem 0.75rem 0.5rem;
            text-transform: uppercase;
        }

        .sidebar-link {
            display: flex;
            align-items: center;
            gap: 0.7rem;
            padding: 0.6rem 0.75rem;
            border-radius: 10px;
            color: rgba(255,255,255,0.55);
            text-decoration: none;
            font-size: 0.875rem;
            font-weight: 500;
            transition: all 0.18s;
            margin-bottom: 2px;
        }

        .sidebar-link i { font-size: 1rem; width: 1.2rem; text-align: center; }

        .sidebar-link:hover {
            color: var(--text);
            background: rgba(255,255,255,0.06);
        }

        .sidebar-link.active {
            color: #a5b4fc;
            background: rgba(99,102,241,0.14);
        }

        .sidebar-link.active i { color: #6366f1; }

        .sidebar-footer {
            padding: 1rem 1rem;
            border-top: 1px solid rgba(255,255,255,0.05);
            display: flex;
            align-items: center;
            gap: 0.75rem;
        }

        .sidebar-user { display: flex; align-items: center; gap: 0.6rem; flex: 1; min-width: 0; }

        .sidebar-avatar {
            width: 32px; height: 32px;
            border-radius: 50%;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            display: flex; align-items: center; justify-content: center;
            font-size: 0.8rem; font-weight: 700; color: #fff;
            flex-shrink: 0;
        }

        .sidebar-user-info { display: flex; flex-direction: column; min-width: 0; }

        .sidebar-username {
            font-size: 0.82rem; font-weight: 600;
            color: var(--text);
            white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
        }

        .sidebar-role {
            font-size: 0.68rem;
            color: var(--text-muted);
            text-transform: uppercase; letter-spacing: 0.04em;
        }

        .sidebar-logout {
            color: var(--text-muted);
            font-size: 1rem;
            transition: color 0.2s;
            text-decoration: none;
            padding: 4px;
            flex-shrink: 0;
        }
        .sidebar-logout:hover { color: #f87171; }

        /* ═══════════════════════════════════════════════════
           TOPNAV
        ═══════════════════════════════════════════════════ */
        .topnav {
            position: fixed;
            top: 0; left: var(--sidebar-w); right: 0;
            height: var(--nav-h);
            background: rgba(13,13,26,0.85);
            backdrop-filter: blur(20px);
            -webkit-backdrop-filter: blur(20px);
            border-bottom: 1px solid rgba(255,255,255,0.06);
            display: flex;
            align-items: center;
            gap: 1rem;
            padding: 0 1.5rem;
            z-index: 900;
        }

        .topnav-toggle {
            background: none; border: none;
            color: var(--text-muted); font-size: 1.4rem;
            cursor: pointer; padding: 0; line-height: 1;
        }

        .topnav-title {
            font-size: 0.95rem;
            font-weight: 600;
            color: var(--text);
            white-space: nowrap;
        }

        .topnav-search {
            flex: 1;
            max-width: 420px;
            position: relative;
        }

        .topnav-search-icon {
            position: absolute;
            left: 12px; top: 50%;
            transform: translateY(-50%);
            color: var(--text-muted);
            font-size: 0.9rem;
            pointer-events: none;
        }

        .topnav-search-input {
            width: 100%;
            padding: 0.5rem 1rem 0.5rem 2.3rem;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.08);
            border-radius: 10px;
            color: var(--text);
            font-size: 0.85rem;
            font-family: inherit;
            outline: none;
            transition: border-color 0.2s, background 0.2s;
        }

        .topnav-search-input::placeholder { color: rgba(255,255,255,0.25); }
        .topnav-search-input:focus {
            border-color: rgba(99,102,241,0.55);
            background: rgba(255,255,255,0.07);
        }

        .topnav-right {
            margin-left: auto;
            display: flex; align-items: center; gap: 0.5rem;
        }

        .topnav-icon-btn {
            width: 36px; height: 36px;
            border-radius: 9px;
            display: flex; align-items: center; justify-content: center;
            color: var(--text-muted);
            font-size: 1rem;
            text-decoration: none;
            transition: background 0.2s, color 0.2s;
        }
        .topnav-icon-btn:hover { background: var(--surface); color: var(--text); }

        .topnav-avatar {
            width: 34px; height: 34px;
            border-radius: 50%;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            border: none; cursor: pointer;
            display: flex; align-items: center; justify-content: center;
            transition: box-shadow 0.2s;
        }
        .topnav-avatar:hover { box-shadow: 0 0 0 3px rgba(99,102,241,0.35); }

        .avatar-initial { font-size: 0.8rem; font-weight: 700; color: #fff; }

        .topnav-dropdown {
            background: #1a1a35;
            border: 1px solid rgba(255,255,255,0.1);
            border-radius: 12px;
            padding: 0.5rem;
            min-width: 200px;
            box-shadow: 0 20px 40px rgba(0,0,0,0.5);
        }

        .dropdown-header {
            padding: 0.5rem 0.75rem 0.25rem;
            display: flex; flex-direction: column;
        }

        .dropdown-username { font-size: 0.85rem; font-weight: 600; color: var(--text); }
        .dropdown-role     { font-size: 0.7rem; color: var(--text-muted); text-transform: uppercase; }

        .dropdown-divider-dark { border-color: rgba(255,255,255,0.08); }

        .dropdown-item-dark {
            color: rgba(255,255,255,0.7) !important;
            border-radius: 8px;
            font-size: 0.84rem;
            padding: 0.5rem 0.75rem;
            transition: background 0.15s;
        }

        .dropdown-item-dark:hover { background: rgba(255,255,255,0.07) !important; color: #fff !important; }
        .text-danger-light { color: #f87171 !important; }
        .text-danger-light:hover { background: rgba(239,68,68,0.1) !important; }

        /* ═══════════════════════════════════════════════════
           MAIN CONTENT AREA
        ═══════════════════════════════════════════════════ */
        .main-wrapper {
            margin-left: var(--sidebar-w);
            min-height: 100vh;
        }

        .main-content {
            padding: calc(var(--nav-h) + 1.75rem) 1.75rem 2rem;
        }

        /* ═══════════════════════════════════════════════════
           PAGE HEADER
        ═══════════════════════════════════════════════════ */
        .page-header { margin-bottom: 1.75rem; }

        .page-title {
            font-size: 1.5rem;
            font-weight: 700;
            color: var(--text);
            margin-bottom: 0.2rem;
        }

        .page-subtitle {
            font-size: 0.85rem;
            color: var(--text-muted);
        }

        /* ═══════════════════════════════════════════════════
           STATS CARDS
        ═══════════════════════════════════════════════════ */
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 1rem;
            margin-bottom: 1.5rem;
        }

        .stat-card {
            border-radius: var(--radius);
            padding: 1.25rem 1.5rem;
            position: relative;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,0.05);
        }

        .stat-card::before {
            content: '';
            position: absolute;
            top: -30px; right: -20px;
            width: 90px; height: 90px;
            border-radius: 50%;
            background: rgba(255,255,255,0.06);
        }

        .stat-card-1 { background: linear-gradient(135deg, #3730a3, #4f46e5); }
        .stat-card-2 { background: linear-gradient(135deg, #065f46, #059669); }
        .stat-card-3 { background: linear-gradient(135deg, #5b21b6, #7c3aed); }
        .stat-card-4 { background: linear-gradient(135deg, #92400e, #d97706); }

        .stat-label {
            font-size: 0.75rem;
            font-weight: 500;
            color: rgba(255,255,255,0.65);
            text-transform: uppercase;
            letter-spacing: 0.05em;
            margin-bottom: 0.5rem;
        }

        .stat-value {
            font-size: 2rem;
            font-weight: 700;
            color: #fff;
            line-height: 1;
            margin-bottom: 0.35rem;
        }

        .stat-sub {
            font-size: 0.75rem;
            color: rgba(255,255,255,0.55);
        }

        .stat-icon {
            position: absolute;
            bottom: 1rem; right: 1.25rem;
            font-size: 2.2rem;
            color: rgba(255,255,255,0.12);
        }

        /* ═══════════════════════════════════════════════════
           CONTENT CARDS
        ═══════════════════════════════════════════════════ */
        .content-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: var(--radius);
            overflow: hidden;
        }

        .card-head {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 1rem 1.25rem;
            border-bottom: 1px solid rgba(255,255,255,0.06);
        }

        .card-title {
            font-size: 0.9rem;
            font-weight: 600;
            color: var(--text);
            display: flex; align-items: center; gap: 0.5rem;
        }

        .card-title i { color: #6366f1; }

        .card-action {
            font-size: 0.78rem;
            color: #a78bfa;
            text-decoration: none;
            font-weight: 500;
            transition: color 0.2s;
        }
        .card-action:hover { color: #c4b5fd; }

        /* ── Table ─────────────────────────────────────────── */
        .dark-table { width: 100%; border-collapse: collapse; }

        .dark-table th {
            font-size: 0.7rem;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.06em;
            color: var(--text-muted);
            padding: 0.65rem 1.25rem;
            text-align: left;
            border-bottom: 1px solid rgba(255,255,255,0.06);
            white-space: nowrap;
        }

        .dark-table td {
            padding: 0.75rem 1.25rem;
            font-size: 0.84rem;
            color: rgba(255,255,255,0.75);
            border-bottom: 1px solid rgba(255,255,255,0.04);
            vertical-align: middle;
        }

        .dark-table tr:last-child td { border-bottom: none; }
        .dark-table tr:hover td { background: rgba(255,255,255,0.025); }

        /* ── Badges ─────────────────────────────────────────── */
        .badge-status {
            display: inline-block;
            padding: 0.2rem 0.6rem;
            border-radius: 20px;
            font-size: 0.7rem;
            font-weight: 600;
            letter-spacing: 0.03em;
        }

        .badge-indexed  { background: rgba(16,185,129,0.15); color: #34d399; }
        .badge-pending  { background: rgba(245,158,11,0.15); color: #fbbf24; }
        .badge-failed   { background: rgba(239,68,68,0.15);  color: #f87171; }

        .badge-filetype {
            display: inline-block;
            padding: 0.15rem 0.5rem;
            border-radius: 5px;
            font-size: 0.65rem;
            font-weight: 700;
            letter-spacing: 0.05em;
            text-transform: uppercase;
        }

        .badge-pdf   { background: rgba(239,68,68,0.18);  color: #f87171; }
        .badge-docx  { background: rgba(59,130,246,0.18); color: #93c5fd; }
        .badge-xlsx  { background: rgba(16,185,129,0.18); color: #6ee7b7; }
        .badge-txt   { background: rgba(148,163,184,0.18); color: #cbd5e1; }
        .badge-file  { background: rgba(99,102,241,0.18); color: #a5b4fc; }

        /* ── Empty state ─────────────────────────────────────── */
        .empty-state {
            text-align: center;
            padding: 2.5rem 1rem;
            color: var(--text-muted);
        }

        .empty-state i { font-size: 2.5rem; margin-bottom: 0.75rem; opacity: 0.4; }
        .empty-state p { font-size: 0.85rem; margin: 0; }

        /* ── Search history pill ────────────────────────────── */
        .history-pill {
            display: inline-flex;
            align-items: center;
            gap: 0.4rem;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.08);
            border-radius: 20px;
            padding: 0.3rem 0.8rem;
            font-size: 0.8rem;
            color: rgba(255,255,255,0.65);
            text-decoration: none;
            transition: background 0.18s, border-color 0.18s;
            margin: 0 0.25rem 0.4rem 0;
        }
        .history-pill:hover { background: rgba(99,102,241,0.12); border-color: rgba(99,102,241,0.35); color: #a5b4fc; }
        .history-pill i     { font-size: 0.75rem; color: #6366f1; }

        /* ── Content grid ────────────────────────────────────── */
        .content-row { display: grid; grid-template-columns: 1fr 420px; gap: 1rem; margin-bottom: 1rem; }

        /* ── Error alert ─────────────────────────────────────── */
        .dashboard-error {
            background: rgba(239,68,68,0.1);
            border: 1px solid rgba(239,68,68,0.2);
            border-radius: 12px;
            padding: 1rem 1.25rem;
            color: #fca5a5;
            font-size: 0.85rem;
            margin-bottom: 1.5rem;
            display: flex; align-items: center; gap: 0.5rem;
        }

        /* ═══════════════════════════════════════════════════
           RESPONSIVE
        ═══════════════════════════════════════════════════ */
        @media (max-width: 1200px) {
            .stats-grid { grid-template-columns: repeat(2, 1fr); }
            .content-row { grid-template-columns: 1fr; }
        }

        @media (max-width: 992px) {
            .sidebar { transform: translateX(-100%); }
            .sidebar.open { transform: translateX(0); }
            .main-wrapper { margin-left: 0; }
            .topnav { left: 0; }
        }

        @media (max-width: 576px) {
            .stats-grid { grid-template-columns: 1fr 1fr; }
            .main-content { padding: calc(var(--nav-h) + 1rem) 1rem 1.5rem; }
        }
    </style>
</head>
<body>

<!-- ══ Sidebar ══════════════════════════════════════════ -->
<jsp:include page="/WEB-INF/jsp/layout/sidebar.jsp"/>

<!-- ══ Main Wrapper ═════════════════════════════════════ -->
<div class="main-wrapper">

    <!-- ══ Topnav ══════════════════════════════════════════ -->
    <jsp:include page="/WEB-INF/jsp/layout/navbar.jsp"/>

    <!-- ══ Main Content ════════════════════════════════════ -->
    <main class="main-content">

        <!-- Page Header -->
        <div class="page-header">
            <h1 class="page-title">
                Good to see you, <span style="color:#a5b4fc;">${sessionScope.username}</span> 👋
            </h1>
            <p class="page-subtitle">Here's what's happening with your documents today.</p>
        </div>

        <!-- Error Banner -->
        <c:if test="${not empty dashboardError}">
            <div class="dashboard-error">
                <i class="bi bi-exclamation-triangle-fill"></i>
                ${dashboardError}
            </div>
        </c:if>

        <!-- ══ Stats Cards ════════════════════════════════ -->
        <div class="stats-grid">

            <!-- Total Documents -->
            <div class="stat-card stat-card-1">
                <div class="stat-label">Total Documents</div>
                <div class="stat-value">${not empty stats ? stats.totalDocuments : 0}</div>
                <div class="stat-sub">${not empty stats ? stats.indexedDocuments : 0} indexed</div>
                <i class="bi bi-file-earmark-text stat-icon"></i>
            </div>

            <!-- Indexed -->
            <div class="stat-card stat-card-2">
                <div class="stat-label">Indexed & Searchable</div>
                <div class="stat-value">${not empty stats ? stats.indexedDocuments : 0}</div>
                <div class="stat-sub">Ready to search</div>
                <i class="bi bi-check-circle stat-icon"></i>
            </div>

            <!-- Total Searches -->
            <div class="stat-card stat-card-3">
                <div class="stat-label">Searches Made</div>
                <div class="stat-value">${not empty stats ? stats.totalSearches : 0}</div>
                <div class="stat-sub">Total queries</div>
                <i class="bi bi-search stat-icon"></i>
            </div>

            <!-- Bookmarks -->
            <div class="stat-card stat-card-4">
                <div class="stat-label">Bookmarks</div>
                <div class="stat-value">${not empty stats ? stats.totalBookmarks : 0}</div>
                <div class="stat-sub">${not empty stats ? stats.storageMb : '0.00'} MB used</div>
                <i class="bi bi-bookmark-star stat-icon"></i>
            </div>

        </div>

        <!-- ══ Middle Row: Recent Docs + Bookmarks ════════ -->
        <div class="content-row">

            <!-- Recent Documents -->
            <div class="content-card">
                <div class="card-head">
                    <span class="card-title">
                        <i class="bi bi-clock"></i> Recent Documents
                    </span>
                    <a href="${pageContext.request.contextPath}/documents" class="card-action">
                        View all <i class="bi bi-arrow-right"></i>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${empty recentDocs}">
                        <div class="empty-state">
                            <i class="bi bi-folder2-open d-block"></i>
                            <p>No documents uploaded yet.</p>
                            <a href="${pageContext.request.contextPath}/documents/upload"
                               style="color:#a78bfa; font-size:0.82rem; text-decoration:none;">
                                Upload your first document →
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table class="dark-table">
                            <thead>
                                <tr>
                                    <th>Document</th>
                                    <th>Type</th>
                                    <th>Size</th>
                                    <th>Status</th>
                                    <th>Uploaded</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="doc" items="${recentDocs}">
                                    <tr>
                                        <td style="max-width:220px;">
                                            <div style="display:flex;align-items:center;gap:0.5rem;">
                                                <i class="bi bi-file-earmark" style="color:#6366f1; flex-shrink:0;"></i>
                                                <span style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis;color:#e2e8f0;">
                                                    ${doc.originalName}
                                                </span>
                                            </div>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${doc.fileType eq 'application/pdf'}">
                                                    <span class="badge-filetype badge-pdf">PDF</span>
                                                </c:when>
                                                <c:when test="${fn:contains(doc.fileType, 'wordprocessingml')}">
                                                    <span class="badge-filetype badge-docx">DOCX</span>
                                                </c:when>
                                                <c:when test="${fn:contains(doc.fileType, 'spreadsheetml')}">
                                                    <span class="badge-filetype badge-xlsx">XLSX</span>
                                                </c:when>
                                                <c:when test="${doc.fileType eq 'text/plain'}">
                                                    <span class="badge-filetype badge-txt">TXT</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge-filetype badge-file">FILE</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="white-space:nowrap;">
                                            <fmt:formatNumber value="${doc.fileSizeKb}" maxFractionDigits="0"/> KB
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${doc.status eq 'INDEXED'}">
                                                    <span class="badge-status badge-indexed">Indexed</span>
                                                </c:when>
                                                <c:when test="${doc.status eq 'PENDING'}">
                                                    <span class="badge-status badge-pending">Pending</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge-status badge-failed">Failed</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="white-space:nowrap; color:var(--text-muted);">
                                            <fmt:formatDate value="${doc.uploadDate}" pattern="dd MMM yyyy" type="date"/>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Bookmarks -->
            <div class="content-card">
                <div class="card-head">
                    <span class="card-title">
                        <i class="bi bi-bookmark-star"></i> Bookmarks
                    </span>
                    <a href="${pageContext.request.contextPath}/bookmarks" class="card-action">
                        View all <i class="bi bi-arrow-right"></i>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${empty bookmarks}">
                        <div class="empty-state">
                            <i class="bi bi-bookmark d-block"></i>
                            <p>No bookmarks yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="bm" items="${bookmarks}">
                            <div style="padding:0.75rem 1.25rem; border-bottom:1px solid rgba(255,255,255,0.04); display:flex; align-items:center; gap:0.75rem;">
                                <div style="flex:1; min-width:0;">
                                    <div style="font-size:0.84rem; color:#e2e8f0; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
                                        ${bm.documentTitle}
                                    </div>
                                    <div style="font-size:0.72rem; color:var(--text-muted); margin-top:2px;">
                                        <span class="badge-filetype badge-${fn:toLowerCase(bm.fileExtension)}">${bm.fileExtension}</span>
                                        &nbsp;·&nbsp;
                                        <fmt:formatDate value="${bm.createdAt}" pattern="dd MMM" type="date"/>
                                    </div>
                                </div>
                                <a href="${pageContext.request.contextPath}/documents/view?id=${bm.documentId}"
                                   style="color:var(--text-muted); font-size:0.9rem; text-decoration:none;"
                                   title="Open document">
                                    <i class="bi bi-arrow-up-right-square"></i>
                                </a>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

        </div>

        <!-- ══ Search History ══════════════════════════════ -->
        <div class="content-card">
            <div class="card-head">
                <span class="card-title">
                    <i class="bi bi-clock-history"></i> Recent Searches
                </span>
                <a href="${pageContext.request.contextPath}/history" class="card-action">
                    View all <i class="bi bi-arrow-right"></i>
                </a>
            </div>

            <div style="padding:1rem 1.25rem;">
                <c:choose>
                    <c:when test="${empty history}">
                        <div class="empty-state" style="padding:1.5rem 0;">
                            <i class="bi bi-search d-block"></i>
                            <p>Your search history will appear here.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div style="display:flex; flex-wrap:wrap; align-items:flex-start; gap:0.2rem;">
                            <c:forEach var="h" items="${history}">
                                <a href="${pageContext.request.contextPath}/search?q=${h.queryText}"
                                   class="history-pill">
                                    <i class="bi bi-search"></i>
                                    ${h.queryText}
                                    <span style="font-size:0.68rem; color:rgba(255,255,255,0.3);">(${h.resultCount})</span>
                                </a>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

    </main>
</div>

<!-- Bootstrap 5 JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    // Mobile sidebar toggle
    const toggle  = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');

    if (toggle) {
        toggle.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
    }

    // Close sidebar on outside click (mobile)
    document.addEventListener('click', (e) => {
        if (window.innerWidth < 992 &&
            sidebar.classList.contains('open') &&
            !sidebar.contains(e.target) &&
            !toggle.contains(e.target)) {
            sidebar.classList.remove('open');
        }
    });
</script>

</body>
</html>
