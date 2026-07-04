<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Search Documents — UDAY SearchX</title>
    <meta name="description" content="Search anything inside your documents with UDAY SearchX full-text search.">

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

        body {
            font-family: 'Inter', -apple-system, sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
        }

        /* ── Sidebar ── */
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
        .main-content { padding: calc(var(--nav-h) + 2.5rem) 1.75rem 2rem; }

        /* ── Hero Search Bar ── */
        .search-hero {
            text-align: center;
            margin-bottom: 3rem;
        }

        .search-hero-title {
            font-size: 2rem;
            font-weight: 700;
            color: var(--text);
            margin-bottom: 0.35rem;
            letter-spacing: -0.5px;
        }

        .search-hero-title span {
            background: linear-gradient(135deg, #a5b4fc, #c4b5fd);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
        }

        .search-hero-sub {
            font-size: 0.9rem;
            color: var(--text-muted);
            margin-bottom: 2rem;
        }

        .search-bar-wrapper {
            max-width: 680px;
            margin: 0 auto;
            position: relative;
        }

        .search-bar {
            width: 100%;
            padding: 1rem 5.5rem 1rem 3.5rem;
            background: rgba(255,255,255,0.06);
            border: 1.5px solid rgba(255,255,255,0.1);
            border-radius: 16px;
            color: var(--text);
            font-size: 1rem;
            font-family: inherit;
            outline: none;
            transition: border-color 0.2s, box-shadow 0.2s, background 0.2s;
        }

        .search-bar::placeholder { color: rgba(255,255,255,0.25); }

        .search-bar:focus {
            background: rgba(255,255,255,0.09);
            border-color: rgba(99,102,241,0.7);
            box-shadow: 0 0 0 4px rgba(99,102,241,0.12);
        }

        .search-bar-icon {
            position: absolute;
            left: 1.1rem;
            top: 50%;
            transform: translateY(-50%);
            color: rgba(255,255,255,0.35);
            font-size: 1.1rem;
            pointer-events: none;
        }

        .search-btn {
            position: absolute;
            right: 0.4rem;
            top: 50%;
            transform: translateY(-50%);
            padding: 0.55rem 1.2rem;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            border: none;
            border-radius: 11px;
            color: #fff;
            font-size: 0.88rem;
            font-weight: 600;
            font-family: inherit;
            cursor: pointer;
            transition: filter 0.18s, transform 0.18s;
        }

        .search-btn:hover { filter: brightness(1.1); transform: translateY(-50%) scale(1.02); }

        /* ── Filter pills ── */
        .filter-section {
            max-width: 680px;
            margin: 1.2rem auto 0;
            display: flex;
            align-items: center;
            gap: 0.5rem;
            flex-wrap: wrap;
        }

        .filter-label { font-size: 0.78rem; color: var(--text-muted); }

        .filter-chip {
            padding: 0.3rem 0.85rem;
            border-radius: 20px;
            border: 1px solid rgba(255,255,255,0.1);
            background: rgba(255,255,255,0.04);
            color: rgba(255,255,255,0.55);
            font-size: 0.78rem;
            font-weight: 500;
            cursor: pointer;
            text-decoration: none;
            transition: all 0.18s;
        }

        .filter-chip:hover, .filter-chip.active {
            background: rgba(99,102,241,0.15);
            border-color: rgba(99,102,241,0.4);
            color: #a5b4fc;
        }

        /* ── Advanced filter panel ── */
        .advanced-panel {
            max-width: 680px;
            margin: 1.5rem auto 0;
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: var(--radius);
            padding: 1.25rem 1.5rem;
        }

        .adv-label { font-size: 0.78rem; font-weight: 500; color: var(--text-muted); margin-bottom: 0.4rem; display: block; }

        .adv-input {
            width: 100%;
            padding: 0.55rem 0.85rem;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.09);
            border-radius: 9px;
            color: var(--text);
            font-size: 0.85rem;
            font-family: inherit;
            outline: none;
            transition: border-color 0.2s;
        }

        .adv-input:focus { border-color: rgba(99,102,241,0.55); }

        .adv-select {
            appearance: none;
            background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 16 16'%3E%3Cpath fill='rgba(255,255,255,0.4)' d='M7.247 11.14 2.451 5.658C1.885 5.013 2.345 4 3.204 4h9.592a1 1 0 0 1 .753 1.659l-4.796 5.48a1 1 0 0 1-1.506 0z'/%3E%3C/svg%3E");
            background-repeat: no-repeat;
            background-position: right 0.75rem center;
            padding-right: 2rem;
        }

        /* ── Tips / quick links ── */
        .search-tips {
            max-width: 680px;
            margin: 2.5rem auto 0;
        }

        .tips-title { font-size: 0.8rem; font-weight: 600; color: var(--text-muted); margin-bottom: 0.75rem; text-transform: uppercase; letter-spacing: 0.05em; }

        .tip-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 0.75rem; }

        .tip-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: 12px;
            padding: 1rem;
            text-decoration: none;
            transition: background 0.2s, border-color 0.2s, transform 0.18s;
        }

        .tip-card:hover { background: rgba(99,102,241,0.08); border-color: rgba(99,102,241,0.25); transform: translateY(-1px); }

        .tip-icon { font-size: 1.3rem; margin-bottom: 0.4rem; }
        .tip-title { font-size: 0.82rem; font-weight: 600; color: var(--text); }
        .tip-desc  { font-size: 0.74rem; color: var(--text-muted); margin-top: 0.15rem; }

        /* ── Responsive ── */
        @media (max-width: 992px) {
            .sidebar { transform: translateX(-100%); }
            .sidebar.open { transform: translateX(0); }
            .main-wrapper { margin-left: 0; }
            .topnav { left: 0; }
            .tip-grid { grid-template-columns: 1fr 1fr; }
        }

        @media (max-width: 576px) {
            .main-content { padding: calc(var(--nav-h) + 1.5rem) 1rem 2rem; }
            .search-hero-title { font-size: 1.5rem; }
            .tip-grid { grid-template-columns: 1fr; }
        }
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

        <!-- Hero Search Section -->
        <div class="search-hero">
            <h1 class="search-hero-title">
                Search <span>Anything</span> Inside Documents
            </h1>
            <p class="search-hero-sub">
                Find keywords, phrases, and content across all your uploaded files instantly.
            </p>

            <!-- Search Form -->
            <form action="${pageContext.request.contextPath}/search" method="get" id="searchForm">

                <div class="search-bar-wrapper">
                    <i class="bi bi-search search-bar-icon"></i>
                    <input type="text"
                           name="q"
                           id="searchInput"
                           class="search-bar"
                           placeholder="Search keywords, phrases, document names…"
                           value="${not empty param.q ? param.q : ''}"
                           autocomplete="off"
                           autofocus>
                    <button type="submit" class="search-btn">
                        <i class="bi bi-search me-1"></i>Search
                    </button>
                </div>

                <!-- File Type Filter Chips -->
                <div class="filter-section">
                    <span class="filter-label">Filter:</span>
                    <a href="#" class="filter-chip active" onclick="setFileType('', this)">All Files</a>
                    <a href="#" class="filter-chip" onclick="setFileType('application/pdf', this)">
                        <i class="bi bi-file-earmark-pdf me-1"></i>PDF
                    </a>
                    <a href="#" class="filter-chip" onclick="setFileType('application/vnd.openxmlformats-officedocument.wordprocessingml.document', this)">
                        <i class="bi bi-file-earmark-word me-1"></i>DOCX
                    </a>
                    <a href="#" class="filter-chip" onclick="setFileType('application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', this)">
                        <i class="bi bi-file-earmark-excel me-1"></i>XLSX
                    </a>
                    <a href="#" class="filter-chip" onclick="setFileType('text/plain', this)">
                        <i class="bi bi-file-earmark-text me-1"></i>TXT
                    </a>
                    <a href="#" class="filter-chip" id="advancedToggle" onclick="toggleAdvanced(event)">
                        <i class="bi bi-sliders me-1"></i>Advanced
                    </a>
                </div>

                <input type="hidden" name="fileType" id="fileTypeInput" value="">

                <!-- Advanced Filter Panel (hidden by default) -->
                <div class="advanced-panel" id="advancedPanel" style="display:none;">
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="adv-label" for="dateFrom">From Date</label>
                            <input type="date" id="dateFrom" name="dateFrom" class="adv-input"
                                   value="${not empty param.dateFrom ? param.dateFrom : ''}">
                        </div>
                        <div class="col-md-6">
                            <label class="adv-label" for="dateTo">To Date</label>
                            <input type="date" id="dateTo" name="dateTo" class="adv-input"
                                   value="${not empty param.dateTo ? param.dateTo : ''}">
                        </div>
                    </div>
                </div>

            </form>
        </div>

        <!-- ── Tips / Quick Start ── -->
        <div class="search-tips">
            <p class="tips-title">Quick Start</p>
            <div class="tip-grid">
                <a href="${pageContext.request.contextPath}/search?q=report" class="tip-card">
                    <div class="tip-icon">📊</div>
                    <div class="tip-title">Reports</div>
                    <div class="tip-desc">Search for report documents</div>
                </a>
                <a href="${pageContext.request.contextPath}/search?q=invoice&fileType=application%2Fpdf" class="tip-card">
                    <div class="tip-icon">🧾</div>
                    <div class="tip-title">PDF Invoices</div>
                    <div class="tip-desc">Find all PDF invoices</div>
                </a>
                <a href="${pageContext.request.contextPath}/documents/upload" class="tip-card">
                    <div class="tip-icon">☁️</div>
                    <div class="tip-title">Upload Documents</div>
                    <div class="tip-desc">Add files to your library</div>
                </a>
            </div>
        </div>

    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // File type chip selection
    function setFileType(mimeType, el) {
        document.getElementById('fileTypeInput').value = mimeType;
        document.querySelectorAll('.filter-chip').forEach(c => c.classList.remove('active'));
        el.classList.add('active');
    }

    // Advanced panel toggle
    function toggleAdvanced(e) {
        e.preventDefault();
        const panel = document.getElementById('advancedPanel');
        const isOpen = panel.style.display !== 'none';
        panel.style.display = isOpen ? 'none' : 'block';
        document.getElementById('advancedToggle').classList.toggle('active', !isOpen);
    }

    // Mobile sidebar toggle
    const toggle  = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    if (toggle) {
        toggle.addEventListener('click', () => sidebar.classList.toggle('open'));
    }
    document.addEventListener('click', e => {
        if (window.innerWidth < 992 && sidebar.classList.contains('open')
            && !sidebar.contains(e.target) && toggle && !toggle.contains(e.target)) {
            sidebar.classList.remove('open');
        }
    });
</script>

</body>
</html>
