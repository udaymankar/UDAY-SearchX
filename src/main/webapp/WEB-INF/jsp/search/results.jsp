<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"  %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>
        <c:choose>
            <c:when test="${not empty query.keyword}">"${query.keyword}" — Search Results</c:when>
            <c:otherwise>Search Results</c:otherwise>
        </c:choose>
        — UDAY SearchX
    </title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

    <style>
        :root {
            --bg: #0d0d1a;
            --sidebar-bg: #111128;
            --sidebar-w: 260px;
            --nav-h: 64px;
            --card-bg: rgba(255,255,255,0.04);
            --card-border: rgba(255,255,255,0.07);
            --primary: #6366f1;
            --text: #f1f5f9;
            --text-muted: rgba(255,255,255,0.45);
            --radius: 14px;
        }

        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

        body { font-family: 'Inter', -apple-system, sans-serif; background: var(--bg); color: var(--text); min-height: 100vh; }

        /* ── Sidebar (same as other pages) ── */
        .sidebar { position: fixed; left: 0; top: 0; bottom: 0; width: var(--sidebar-w); background: var(--sidebar-bg); border-right: 1px solid rgba(255,255,255,0.06); display: flex; flex-direction: column; z-index: 1000; transition: transform 0.3s; }
        .sidebar-brand { display: flex; align-items: center; gap: 0.75rem; padding: 1.25rem 1.5rem 1rem; border-bottom: 1px solid rgba(255,255,255,0.05); }
        .sidebar-brand-icon { width: 36px; height: 36px; border-radius: 10px; background: linear-gradient(135deg,#6366f1,#8b5cf6); display: flex; align-items: center; justify-content: center; font-size: 1rem; color: #fff; box-shadow: 0 4px 12px rgba(99,102,241,0.35); flex-shrink: 0; }
        .sidebar-brand-name { font-size: 0.95rem; font-weight: 700; background: linear-gradient(135deg,#a5b4fc,#c4b5fd); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; }
        .sidebar-nav { flex: 1; padding: 1rem 0.75rem; overflow-y: auto; }
        .sidebar-nav-label { font-size: 0.65rem; font-weight: 600; letter-spacing: 0.08em; color: var(--text-muted); padding: 0.25rem 0.75rem 0.5rem; text-transform: uppercase; }
        .sidebar-link { display: flex; align-items: center; gap: 0.7rem; padding: 0.6rem 0.75rem; border-radius: 10px; color: rgba(255,255,255,0.55); text-decoration: none; font-size: 0.875rem; font-weight: 500; transition: all 0.18s; margin-bottom: 2px; }
        .sidebar-link i { font-size: 1rem; width: 1.2rem; text-align: center; }
        .sidebar-link:hover { color: var(--text); background: rgba(255,255,255,0.06); }
        .sidebar-link.active { color: #a5b4fc; background: rgba(99,102,241,0.14); }
        .sidebar-link.active i { color: #6366f1; }
        .sidebar-footer { padding: 1rem; border-top: 1px solid rgba(255,255,255,0.05); display: flex; align-items: center; gap: 0.75rem; }
        .sidebar-user { display: flex; align-items: center; gap: 0.6rem; flex: 1; min-width: 0; }
        .sidebar-avatar { width: 32px; height: 32px; border-radius: 50%; background: linear-gradient(135deg,#6366f1,#8b5cf6); display: flex; align-items: center; justify-content: center; font-size: 0.8rem; font-weight: 700; color: #fff; flex-shrink: 0; }
        .sidebar-user-info { display: flex; flex-direction: column; min-width: 0; }
        .sidebar-username { font-size: 0.82rem; font-weight: 600; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
        .sidebar-role { font-size: 0.68rem; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.04em; }
        .sidebar-logout { color: var(--text-muted); font-size: 1rem; transition: color 0.2s; text-decoration: none; padding: 4px; }
        .sidebar-logout:hover { color: #f87171; }

        /* ── Topnav ── */
        .topnav { position: fixed; top: 0; left: var(--sidebar-w); right: 0; height: var(--nav-h); background: rgba(13,13,26,0.88); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255,255,255,0.06); display: flex; align-items: center; gap: 1rem; padding: 0 1.5rem; z-index: 900; }
        .topnav-title { font-size: 0.95rem; font-weight: 600; color: var(--text); }
        .topnav-right { margin-left: auto; display: flex; align-items: center; gap: 0.5rem; }
        .topnav-icon-btn { width: 36px; height: 36px; border-radius: 9px; display: flex; align-items: center; justify-content: center; color: var(--text-muted); font-size: 1rem; text-decoration: none; transition: background 0.2s, color 0.2s; }
        .topnav-icon-btn:hover { background: rgba(255,255,255,0.06); color: var(--text); }
        .topnav-avatar { width: 34px; height: 34px; border-radius: 50%; background: linear-gradient(135deg,#6366f1,#8b5cf6); border: none; cursor: pointer; display: flex; align-items: center; justify-content: center; transition: box-shadow 0.2s; }
        .topnav-avatar:hover { box-shadow: 0 0 0 3px rgba(99,102,241,0.35); }
        .avatar-initial { font-size: 0.8rem; font-weight: 700; color: #fff; }
        .topnav-dropdown { background: #1a1a35; border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; padding: 0.5rem; min-width: 200px; box-shadow: 0 20px 40px rgba(0,0,0,0.5); }
        .dropdown-header { padding: 0.5rem 0.75rem 0.25rem; display: flex; flex-direction: column; }
        .dropdown-username { font-size: 0.85rem; font-weight: 600; color: var(--text); }
        .dropdown-role { font-size: 0.7rem; color: var(--text-muted); text-transform: uppercase; }
        .dropdown-divider-dark { border-color: rgba(255,255,255,0.08); }
        .dropdown-item-dark { color: rgba(255,255,255,0.7) !important; border-radius: 8px; font-size: 0.84rem; padding: 0.5rem 0.75rem; transition: background 0.15s; }
        .dropdown-item-dark:hover { background: rgba(255,255,255,0.07) !important; color: #fff !important; }
        .text-danger-light { color: #f87171 !important; }
        .text-danger-light:hover { background: rgba(239,68,68,0.1) !important; }

        /* ── Layout ── */
        .main-wrapper { margin-left: var(--sidebar-w); min-height: 100vh; }
        .main-content { padding: calc(var(--nav-h) + 1.5rem) 1.75rem 2rem; }

        /* ── Sticky Search Bar ── */
        .results-search-bar {
            display: flex;
            align-items: center;
            gap: 0.75rem;
            margin-bottom: 1.5rem;
            flex-wrap: wrap;
        }

        .results-search-wrap { position: relative; flex: 1; max-width: 560px; }

        .results-search-input {
            width: 100%;
            padding: 0.7rem 4.5rem 0.7rem 2.8rem;
            background: rgba(255,255,255,0.06);
            border: 1.5px solid rgba(255,255,255,0.1);
            border-radius: 12px;
            color: var(--text);
            font-size: 0.92rem;
            font-family: inherit;
            outline: none;
            transition: border-color 0.2s, box-shadow 0.2s;
        }

        .results-search-input:focus { border-color: rgba(99,102,241,0.65); box-shadow: 0 0 0 3px rgba(99,102,241,0.12); }
        .results-search-input::placeholder { color: rgba(255,255,255,0.22); }

        .results-search-icon { position: absolute; left: 0.9rem; top: 50%; transform: translateY(-50%); color: rgba(255,255,255,0.3); font-size: 0.95rem; pointer-events: none; }

        .results-search-btn { position: absolute; right: 0.35rem; top: 50%; transform: translateY(-50%); padding: 0.45rem 1rem; background: linear-gradient(135deg,#6366f1,#8b5cf6); border: none; border-radius: 8px; color: #fff; font-size: 0.82rem; font-weight: 600; cursor: pointer; transition: filter 0.18s; font-family: inherit; }
        .results-search-btn:hover { filter: brightness(1.1); }

        /* ── Results meta bar ── */
        .results-meta {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 1.25rem;
            flex-wrap: wrap;
            gap: 0.5rem;
        }

        .results-count {
            font-size: 0.84rem;
            color: var(--text-muted);
        }

        .results-count strong { color: var(--text); }

        .results-timing {
            font-size: 0.75rem;
            color: rgba(255,255,255,0.3);
        }

        /* ── Filter chips ── */
        .active-filters { display: flex; gap: 0.4rem; flex-wrap: wrap; margin-bottom: 1.25rem; }

        .active-chip {
            display: inline-flex;
            align-items: center;
            gap: 0.35rem;
            padding: 0.25rem 0.7rem;
            background: rgba(99,102,241,0.12);
            border: 1px solid rgba(99,102,241,0.3);
            border-radius: 20px;
            font-size: 0.75rem;
            color: #a5b4fc;
        }

        .active-chip a { color: #a5b4fc; text-decoration: none; margin-left: 0.1rem; }
        .active-chip a:hover { color: #f87171; }

        /* ── Result card ── */
        .result-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: var(--radius);
            padding: 1.1rem 1.4rem;
            margin-bottom: 0.75rem;
            transition: border-color 0.2s, background 0.2s, transform 0.18s;
            display: flex;
            gap: 1rem;
            align-items: flex-start;
        }

        .result-card:hover {
            background: rgba(255,255,255,0.06);
            border-color: rgba(99,102,241,0.3);
            transform: translateY(-1px);
        }

        .result-icon {
            width: 42px; height: 42px;
            border-radius: 10px;
            display: flex; align-items: center; justify-content: center;
            font-size: 1.2rem;
            flex-shrink: 0;
        }

        .icon-pdf  { background: rgba(239,68,68,0.15);  color: #f87171; }
        .icon-docx { background: rgba(59,130,246,0.15); color: #93c5fd; }
        .icon-xlsx { background: rgba(16,185,129,0.15); color: #6ee7b7; }
        .icon-txt  { background: rgba(148,163,184,0.15); color: #cbd5e1; }
        .icon-file { background: rgba(99,102,241,0.15); color: #a5b4fc; }

        .result-body { flex: 1; min-width: 0; }

        .result-title {
            font-size: 0.95rem;
            font-weight: 600;
            color: var(--text);
            margin-bottom: 0.2rem;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        .result-filename {
            font-size: 0.78rem;
            color: var(--text-muted);
            margin-bottom: 0.4rem;
        }

        .result-snippet {
            font-size: 0.8rem;
            color: rgba(255,255,255,0.55);
            line-height: 1.5;
            margin-bottom: 0.5rem;
        }

        .result-snippet mark {
            background: rgba(99,102,241,0.25);
            color: #a5b4fc;
            border-radius: 3px;
            padding: 0 2px;
        }

        .result-meta {
            display: flex;
            align-items: center;
            gap: 0.75rem;
            flex-wrap: wrap;
        }

        .meta-pill {
            display: inline-flex;
            align-items: center;
            gap: 0.25rem;
            font-size: 0.72rem;
            color: var(--text-muted);
        }

        /* ── Badges ── */
        .badge-filetype { display: inline-block; padding: 0.15rem 0.5rem; border-radius: 5px; font-size: 0.65rem; font-weight: 700; text-transform: uppercase; }
        .badge-pdf   { background: rgba(239,68,68,0.18);  color: #f87171; }
        .badge-docx  { background: rgba(59,130,246,0.18); color: #93c5fd; }
        .badge-xlsx  { background: rgba(16,185,129,0.18); color: #6ee7b7; }
        .badge-txt   { background: rgba(148,163,184,0.18); color: #cbd5e1; }
        .badge-file  { background: rgba(99,102,241,0.18); color: #a5b4fc; }

        .badge-indexed  { background: rgba(16,185,129,0.15); color: #34d399; border-radius: 20px; padding: 0.15rem 0.55rem; font-size: 0.68rem; font-weight: 600; }
        .badge-pending  { background: rgba(245,158,11,0.15); color: #fbbf24; border-radius: 20px; padding: 0.15rem 0.55rem; font-size: 0.68rem; font-weight: 600; }

        /* ── Relevance bar ── */
        .relevance-bar-wrap { width: 60px; height: 4px; background: rgba(255,255,255,0.08); border-radius: 99px; overflow: hidden; }
        .relevance-bar { height: 100%; background: linear-gradient(90deg, #6366f1, #8b5cf6); border-radius: 99px; }

        /* ── Result actions ── */
        .result-actions { display: flex; flex-direction: column; gap: 0.4rem; flex-shrink: 0; }

        .result-action-btn {
            width: 32px; height: 32px;
            border-radius: 8px;
            display: flex; align-items: center; justify-content: center;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.08);
            color: var(--text-muted);
            font-size: 0.9rem;
            text-decoration: none;
            transition: background 0.18s, color 0.18s;
        }

        .result-action-btn:hover { background: rgba(99,102,241,0.15); color: #a5b4fc; border-color: rgba(99,102,241,0.3); }

        /* ── Empty / Error state ── */
        .empty-results {
            text-align: center;
            padding: 4rem 1rem;
        }

        .empty-results i { font-size: 3.5rem; color: rgba(255,255,255,0.1); display: block; margin-bottom: 1rem; }
        .empty-results h2 { font-size: 1.25rem; font-weight: 600; color: var(--text); margin-bottom: 0.4rem; }
        .empty-results p  { font-size: 0.875rem; color: var(--text-muted); margin-bottom: 1.25rem; }

        .btn-try-again {
            padding: 0.65rem 1.5rem;
            background: linear-gradient(135deg,#6366f1,#8b5cf6);
            border: none; border-radius: 10px;
            color: #fff; font-size: 0.88rem; font-weight: 600;
            text-decoration: none; display: inline-block;
            transition: filter 0.18s;
            font-family: inherit;
        }
        .btn-try-again:hover { filter: brightness(1.1); }

        /* ── Pagination ── */
        .pagination-wrap {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 0.4rem;
            margin-top: 2rem;
            flex-wrap: wrap;
        }

        .page-btn {
            min-width: 38px; height: 38px;
            padding: 0 0.75rem;
            border-radius: 9px;
            display: flex; align-items: center; justify-content: center;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.08);
            color: var(--text-muted);
            font-size: 0.84rem;
            text-decoration: none;
            transition: all 0.18s;
        }

        .page-btn:hover   { background: rgba(99,102,241,0.12); color: #a5b4fc; border-color: rgba(99,102,241,0.3); }
        .page-btn.active  { background: linear-gradient(135deg,#6366f1,#8b5cf6); border-color: transparent; color: #fff; font-weight: 600; }
        .page-btn.disabled { opacity: 0.35; pointer-events: none; }

        /* ── Error alert ── */
        .search-error { background: rgba(239,68,68,0.1); border: 1px solid rgba(239,68,68,0.2); border-radius: 12px; padding: 0.85rem 1.1rem; color: #fca5a5; font-size: 0.85rem; margin-bottom: 1.25rem; display: flex; align-items: center; gap: 0.5rem; }

        /* ── Responsive ── */
        @media (max-width: 992px) { .sidebar { transform: translateX(-100%); } .sidebar.open { transform: translateX(0); } .main-wrapper { margin-left: 0; } .topnav { left: 0; } }
        @media (max-width: 576px) { .main-content { padding: calc(var(--nav-h) + 1rem) 1rem 2rem; } .result-card { flex-direction: column; } .result-actions { flex-direction: row; } }
    </style>
</head>
<body>

<!-- ══ Sidebar ══ -->
<jsp:include page="/WEB-INF/jsp/layout/sidebar.jsp"/>

<div class="main-wrapper">

    <!-- ══ Topnav ══ -->
    <jsp:include page="/WEB-INF/jsp/layout/navbar.jsp"/>

    <!-- ══ Content ══ -->
    <main class="main-content">

        <!-- Sticky Search Bar -->
        <form action="${pageContext.request.contextPath}/search" method="get" id="resultsForm">
            <div class="results-search-bar">
                <div class="results-search-wrap">
                    <i class="bi bi-search results-search-icon"></i>
                    <input type="text"
                           name="q"
                           id="resultsSearchInput"
                           class="results-search-input"
                           value="${not empty query.keyword ? query.keyword : ''}"
                           placeholder="Refine your search…"
                           autocomplete="off">
                    <c:if test="${not empty query.fileType}">
                        <input type="hidden" name="fileType" value="${query.fileType}">
                    </c:if>
                    <c:if test="${not empty query.dateFrom}">
                        <input type="hidden" name="dateFrom" value="${query.dateFrom}">
                    </c:if>
                    <c:if test="${not empty query.dateTo}">
                        <input type="hidden" name="dateTo" value="${query.dateTo}">
                    </c:if>
                    <button type="submit" class="results-search-btn">
                        <i class="bi bi-search me-1"></i>Search
                    </button>
                </div>

                <a href="${pageContext.request.contextPath}/search" style="font-size:0.82rem; color:var(--text-muted); text-decoration:none;">
                    <i class="bi bi-x me-1"></i>Clear
                </a>
            </div>
        </form>

        <!-- Error Banner -->
        <c:if test="${not empty searchError}">
            <div class="search-error">
                <i class="bi bi-exclamation-triangle-fill"></i>
                ${searchError}
            </div>
        </c:if>

        <!-- Active Filters -->
        <c:if test="${not empty query.fileType or not empty query.dateFrom or not empty query.dateTo}">
            <div class="active-filters">
                <c:if test="${not empty query.fileType}">
                    <span class="active-chip">
                        <i class="bi bi-funnel-fill"></i>
                        Type: ${query.fileType == 'application/pdf' ? 'PDF' :
                               query.fileType == 'text/plain'       ? 'TXT' : query.fileType}
                        <a href="${pageContext.request.contextPath}/search?q=${query.keyword}">×</a>
                    </span>
                </c:if>
                <c:if test="${not empty query.dateFrom}">
                    <span class="active-chip">
                        <i class="bi bi-calendar"></i> From: ${query.dateFrom}
                        <a href="${pageContext.request.contextPath}/search?q=${query.keyword}&fileType=${query.fileType}&dateTo=${query.dateTo}">×</a>
                    </span>
                </c:if>
                <c:if test="${not empty query.dateTo}">
                    <span class="active-chip">
                        <i class="bi bi-calendar-check"></i> To: ${query.dateTo}
                        <a href="${pageContext.request.contextPath}/search?q=${query.keyword}&fileType=${query.fileType}&dateFrom=${query.dateFrom}">×</a>
                    </span>
                </c:if>
            </div>
        </c:if>

        <!-- Results Meta -->
        <c:if test="${not empty pagination}">
            <div class="results-meta">
                <span class="results-count">
                    <c:choose>
                        <c:when test="${pagination.totalCount == 0}">
                            No results for <strong>"${query.keyword}"</strong>
                        </c:when>
                        <c:otherwise>
                            <strong>${pagination.summary}</strong> for
                            "<strong>${query.keyword}</strong>"
                        </c:otherwise>
                    </c:choose>
                </span>
                <span class="results-timing">
                    <i class="bi bi-lightning-charge"></i> ${searchMs}ms
                </span>
            </div>
        </c:if>

        <!-- ══ Results List ══ -->
        <c:choose>

            <c:when test="${empty results}">
                <div class="empty-results">
                    <i class="bi bi-search"></i>
                    <h2>No documents found</h2>
                    <p>
                        <c:choose>
                            <c:when test="${not empty query.keyword}">
                                No results matched "<strong style="color:var(--text);">${query.keyword}</strong>".
                                Try a different keyword or upload more documents.
                            </c:when>
                            <c:otherwise>
                                Enter a keyword above to search across your documents.
                            </c:otherwise>
                        </c:choose>
                    </p>
                    <a href="${pageContext.request.contextPath}/search" class="btn-try-again">
                        <i class="bi bi-arrow-left me-1"></i>Back to Search
                    </a>
                </div>
            </c:when>

            <c:otherwise>
                <c:forEach var="result" items="${results}" varStatus="status">
                    <div class="result-card">

                        <!-- File Type Icon -->
                        <div class="result-icon
                            ${result.fileExtension eq 'PDF'  ? 'icon-pdf'  :
                              result.fileExtension eq 'DOCX' ? 'icon-docx' :
                              result.fileExtension eq 'XLSX' ? 'icon-xlsx' :
                              result.fileExtension eq 'TXT'  ? 'icon-txt'  : 'icon-file'}">
                            <i class="bi
                                ${result.fileExtension eq 'PDF'  ? 'bi-file-earmark-pdf'   :
                                  result.fileExtension eq 'DOCX' ? 'bi-file-earmark-word'  :
                                  result.fileExtension eq 'XLSX' ? 'bi-file-earmark-excel' :
                                  result.fileExtension eq 'TXT'  ? 'bi-file-earmark-text'  :
                                                                   'bi-file-earmark'}">
                            </i>
                        </div>

                        <!-- Result Body -->
                        <div class="result-body">

                            <div class="result-title"
                                 title="${result.originalFilename}">
                                ${not empty result.title ? result.title : result.originalFilename}
                            </div>

                            <div class="result-filename">
                                <i class="bi bi-folder2" style="margin-right:3px;"></i>
                                ${result.originalFilename}
                            </div>

                            <!-- Snippet / Matched Keywords -->
                            <c:if test="${not empty result.snippet}">
                                <div class="result-snippet">
                                    <i class="bi bi-tag me-1" style="color:#6366f1;"></i>
                                    Matched: ${result.snippet}
                                </div>
                            </c:if>

                            <!-- Meta row -->
                            <div class="result-meta">
                                <span class="badge-filetype badge-${result.fileExtension.toLowerCase()}">
                                    ${result.fileExtension}
                                </span>

                                <span class="meta-pill">
                                    <i class="bi bi-hdd"></i>
                                    ${result.fileSizeKb} KB
                                </span>

                                <span class="meta-pill">
                                    <i class="bi bi-calendar3"></i>
                                    <fmt:formatDate value="${result.uploadDate}" pattern="dd MMM yyyy" type="date"/>
                                </span>

                                <c:if test="${not empty result.uploaderUsername}">
                                    <span class="meta-pill">
                                        <i class="bi bi-person"></i>
                                        ${result.uploaderUsername}
                                    </span>
                                </c:if>

                                <!-- Relevance bar -->
                                <span class="meta-pill" title="Relevance: ${result.relevancePercent}%">
                                    <i class="bi bi-bar-chart-fill" style="color:#6366f1;"></i>
                                    <div class="relevance-bar-wrap">
                                        <div class="relevance-bar"
                                             style="width:${result.relevancePercent}%"></div>
                                    </div>
                                </span>

                                <c:choose>
                                    <c:when test="${result.status eq 'INDEXED'}">
                                        <span class="badge-indexed">Indexed</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-pending">${result.status}</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- Actions -->
                        <div class="result-actions">
                            <a href="${pageContext.request.contextPath}/documents/view?id=${result.documentId}"
                               class="result-action-btn" title="View document">
                                <i class="bi bi-eye"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/bookmarks/add?docId=${result.documentId}"
                               class="result-action-btn" title="Bookmark">
                                <i class="bi bi-bookmark-plus"></i>
                            </a>
                            <a href="${pageContext.request.contextPath}/documents/download?id=${result.documentId}"
                               class="result-action-btn" title="Download">
                                <i class="bi bi-download"></i>
                            </a>
                        </div>

                    </div>
                </c:forEach>

                <!-- ══ Pagination ══ -->
                <c:if test="${pagination.totalPages > 1}">
                    <div class="pagination-wrap">

                        <!-- Previous -->
                        <a href="${pageContext.request.contextPath}/search?q=${query.keyword}&fileType=${query.fileType}&dateFrom=${query.dateFrom}&dateTo=${query.dateTo}&page=${pagination.previousPage}"
                           class="page-btn ${pagination.hasPrevious() ? '' : 'disabled'}">
                            <i class="bi bi-chevron-left"></i>
                        </a>

                        <!-- Page numbers (show up to 7 around current) -->
                        <c:forEach begin="1" end="${pagination.totalPages}" var="p">
                            <c:if test="${p == 1 or p == pagination.totalPages
                                         or (p >= pagination.currentPage - 2
                                             and p <= pagination.currentPage + 2)}">
                                <a href="${pageContext.request.contextPath}/search?q=${query.keyword}&fileType=${query.fileType}&dateFrom=${query.dateFrom}&dateTo=${query.dateTo}&page=${p}"
                                   class="page-btn ${p == pagination.currentPage ? 'active' : ''}">
                                    ${p}
                                </a>
                            </c:if>
                        </c:forEach>

                        <!-- Next -->
                        <a href="${pageContext.request.contextPath}/search?q=${query.keyword}&fileType=${query.fileType}&dateFrom=${query.dateFrom}&dateTo=${query.dateTo}&page=${pagination.nextPage}"
                           class="page-btn ${pagination.hasNext() ? '' : 'disabled'}">
                            <i class="bi bi-chevron-right"></i>
                        </a>

                    </div>

                    <p style="text-align:center; font-size:0.75rem; color:var(--text-muted); margin-top:0.75rem;">
                        Page ${pagination.currentPage} of ${pagination.totalPages}
                    </p>
                </c:if>

            </c:otherwise>
        </c:choose>

    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    const toggle  = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    if (toggle) { toggle.addEventListener('click', () => sidebar.classList.toggle('open')); }
    document.addEventListener('click', e => {
        if (window.innerWidth < 992 && sidebar && sidebar.classList.contains('open')
            && !sidebar.contains(e.target) && toggle && !toggle.contains(e.target)) {
            sidebar.classList.remove('open');
        }
    });
</script>

</body>
</html>
