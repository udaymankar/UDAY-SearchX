<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${document.title} — UDAY SearchX</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        :root{--bg:#0d0d1a;--sidebar-bg:#111128;--sidebar-w:260px;--nav-h:64px;--card-bg:rgba(255,255,255,0.04);--card-border:rgba(255,255,255,0.07);--text:#f1f5f9;--text-muted:rgba(255,255,255,0.45);--radius:14px}
        *,*::before,*::after{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Inter',-apple-system,sans-serif;background:var(--bg);color:var(--text);min-height:100vh}
        .sidebar{position:fixed;left:0;top:0;bottom:0;width:var(--sidebar-w);background:var(--sidebar-bg);border-right:1px solid rgba(255,255,255,0.06);display:flex;flex-direction:column;z-index:1000;transition:transform .3s}
        .sidebar-brand{display:flex;align-items:center;gap:.75rem;padding:1.25rem 1.5rem 1rem;border-bottom:1px solid rgba(255,255,255,0.05)}
        .sidebar-brand-icon{width:36px;height:36px;border-radius:10px;background:linear-gradient(135deg,#6366f1,#8b5cf6);display:flex;align-items:center;justify-content:center;font-size:1rem;color:#fff;box-shadow:0 4px 12px rgba(99,102,241,.35);flex-shrink:0}
        .sidebar-brand-name{font-size:.95rem;font-weight:700;background:linear-gradient(135deg,#a5b4fc,#c4b5fd);-webkit-background-clip:text;-webkit-text-fill-color:transparent;background-clip:text}
        .sidebar-nav{flex:1;padding:1rem .75rem;overflow-y:auto}
        .sidebar-nav-label{font-size:.65rem;font-weight:600;letter-spacing:.08em;color:var(--text-muted);padding:.25rem .75rem .5rem;text-transform:uppercase}
        .sidebar-link{display:flex;align-items:center;gap:.7rem;padding:.6rem .75rem;border-radius:10px;color:rgba(255,255,255,0.55);text-decoration:none;font-size:.875rem;font-weight:500;transition:all .18s;margin-bottom:2px}
        .sidebar-link i{font-size:1rem;width:1.2rem;text-align:center}
        .sidebar-link:hover{color:var(--text);background:rgba(255,255,255,0.06)}
        .sidebar-link.active{color:#a5b4fc;background:rgba(99,102,241,0.14)}
        .sidebar-link.active i{color:#6366f1}
        .sidebar-footer{padding:1rem;border-top:1px solid rgba(255,255,255,0.05);display:flex;align-items:center;gap:.75rem}
        .sidebar-user{display:flex;align-items:center;gap:.6rem;flex:1;min-width:0}
        .sidebar-avatar{width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#6366f1,#8b5cf6);display:flex;align-items:center;justify-content:center;font-size:.8rem;font-weight:700;color:#fff;flex-shrink:0}
        .sidebar-user-info{display:flex;flex-direction:column;min-width:0}
        .sidebar-username{font-size:.82rem;font-weight:600;color:var(--text);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
        .sidebar-role{font-size:.68rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:.04em}
        .sidebar-logout{color:var(--text-muted);font-size:1rem;transition:color .2s;text-decoration:none;padding:4px}
        .sidebar-logout:hover{color:#f87171}
        .topnav{position:fixed;top:0;left:var(--sidebar-w);right:0;height:var(--nav-h);background:rgba(13,13,26,0.88);backdrop-filter:blur(20px);border-bottom:1px solid rgba(255,255,255,0.06);display:flex;align-items:center;gap:1rem;padding:0 1.5rem;z-index:900}
        .topnav-title{font-size:.95rem;font-weight:600;color:var(--text)}
        .topnav-right{margin-left:auto;display:flex;align-items:center;gap:.5rem}
        .topnav-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#6366f1,#8b5cf6);border:none;cursor:pointer;display:flex;align-items:center;justify-content:center}
        .avatar-initial{font-size:.8rem;font-weight:700;color:#fff}
        .topnav-dropdown{background:#1a1a35;border:1px solid rgba(255,255,255,0.1);border-radius:12px;padding:.5rem;min-width:200px;box-shadow:0 20px 40px rgba(0,0,0,.5)}
        .dropdown-header{padding:.5rem .75rem .25rem;display:flex;flex-direction:column}
        .dropdown-username{font-size:.85rem;font-weight:600;color:var(--text)}
        .dropdown-role{font-size:.7rem;color:var(--text-muted);text-transform:uppercase}
        .dropdown-divider-dark{border-color:rgba(255,255,255,0.08)}
        .dropdown-item-dark{color:rgba(255,255,255,0.7)!important;border-radius:8px;font-size:.84rem;padding:.5rem .75rem;transition:background .15s}
        .dropdown-item-dark:hover{background:rgba(255,255,255,0.07)!important;color:#fff!important}
        .text-danger-light{color:#f87171!important}
        .main-wrapper{margin-left:var(--sidebar-w);min-height:100vh}
        .main-content{padding:calc(var(--nav-h) + 1.75rem) 1.75rem 3rem;max-width:820px}

        /* ── Breadcrumb ── */
        .breadcrumb-dark{display:flex;align-items:center;gap:.4rem;font-size:.78rem;color:var(--text-muted);margin-bottom:1.25rem}
        .breadcrumb-dark a{color:var(--text-muted);text-decoration:none;transition:color .18s}
        .breadcrumb-dark a:hover{color:var(--text)}
        .breadcrumb-sep{opacity:.4}

        /* ── Document hero ── */
        .doc-hero{display:flex;align-items:flex-start;gap:1.25rem;margin-bottom:1.75rem;flex-wrap:wrap}
        .doc-type-icon{width:56px;height:56px;border-radius:14px;display:flex;align-items:center;justify-content:center;font-size:1.6rem;flex-shrink:0}
        .icon-pdf{background:rgba(239,68,68,0.15);color:#f87171}
        .icon-docx{background:rgba(59,130,246,0.15);color:#93c5fd}
        .icon-txt{background:rgba(148,163,184,0.15);color:#cbd5e1}
        .icon-file{background:rgba(99,102,241,0.15);color:#a5b4fc}
        .doc-hero-info{flex:1}
        .doc-hero-title{font-size:1.35rem;font-weight:700;color:var(--text);margin-bottom:.25rem;word-break:break-word}
        .doc-hero-filename{font-size:.82rem;color:var(--text-muted);margin-bottom:.6rem}
        .doc-hero-actions{display:flex;gap:.5rem;flex-wrap:wrap}

        /* ── Action buttons ── */
        .btn-action{padding:.5rem 1rem;border-radius:9px;font-size:.82rem;font-weight:600;font-family:inherit;cursor:pointer;text-decoration:none;display:inline-flex;align-items:center;gap:.4rem;transition:all .18s;border:none}
        .btn-download{background:linear-gradient(135deg,#6366f1,#8b5cf6);color:#fff}
        .btn-download:hover{filter:brightness(1.1);color:#fff}
        .btn-search{background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.1);color:rgba(255,255,255,0.75)}
        .btn-search:hover{background:rgba(99,102,241,0.12);border-color:rgba(99,102,241,0.3);color:#a5b4fc}
        .btn-delete{background:rgba(239,68,68,0.1);border:1px solid rgba(239,68,68,0.2);color:#f87171}
        .btn-delete:hover{background:rgba(239,68,68,0.18);border-color:rgba(239,68,68,0.4)}
        .btn-back{background:rgba(255,255,255,0.05);border:1px solid rgba(255,255,255,0.09);color:rgba(255,255,255,0.6)}
        .btn-back:hover{background:rgba(255,255,255,0.09);color:var(--text)}

        /* ── Info grid ── */
        .info-card{background:var(--card-bg);border:1px solid var(--card-border);border-radius:var(--radius);padding:1.25rem 1.5rem;margin-bottom:1rem}
        .info-card-title{font-size:.8rem;font-weight:600;color:var(--text-muted);text-transform:uppercase;letter-spacing:.05em;margin-bottom:1rem}
        .info-row{display:flex;align-items:center;justify-content:space-between;padding:.55rem 0;border-bottom:1px solid rgba(255,255,255,0.04)}
        .info-row:last-child{border-bottom:none}
        .info-key{font-size:.8rem;color:var(--text-muted)}
        .info-val{font-size:.84rem;color:var(--text);font-weight:500;text-align:right;word-break:break-all;max-width:60%}

        /* ── Status ── */
        .badge-status{display:inline-block;padding:.2rem .6rem;border-radius:20px;font-size:.72rem;font-weight:600}
        .badge-indexed{background:rgba(16,185,129,0.15);color:#34d399}
        .badge-pending{background:rgba(245,158,11,0.15);color:#fbbf24}
        .badge-failed{background:rgba(239,68,68,0.15);color:#f87171}

        @media (max-width:992px){.sidebar{transform:translateX(-100%)}.sidebar.open{transform:translateX(0)}.main-wrapper{margin-left:0}.topnav{left:0}}
        @media (max-width:576px){.main-content{padding:calc(var(--nav-h) + 1rem) 1rem 2rem}.doc-hero{flex-direction:column}}
    </style>
</head>
<body>

<jsp:include page="/WEB-INF/jsp/layout/sidebar.jsp"/>

<div class="main-wrapper">
    <jsp:include page="/WEB-INF/jsp/layout/navbar.jsp"/>

    <main class="main-content">

        <!-- Breadcrumb -->
        <nav class="breadcrumb-dark">
            <a href="${pageContext.request.contextPath}/dashboard">Home</a>
            <span class="breadcrumb-sep">›</span>
            <a href="${pageContext.request.contextPath}/documents">Documents</a>
            <span class="breadcrumb-sep">›</span>
            <span>${document.title}</span>
        </nav>

        <!-- ── Document Hero ── -->
        <div class="doc-hero">
            <div class="doc-type-icon
                ${document.fileExtension eq 'PDF'  ? 'icon-pdf'  :
                  document.fileExtension eq 'DOCX' ? 'icon-docx' :
                  document.fileExtension eq 'TXT'  ? 'icon-txt'  : 'icon-file'}">
                <i class="bi
                    ${document.fileExtension eq 'PDF'  ? 'bi-file-earmark-pdf'   :
                      document.fileExtension eq 'DOCX' ? 'bi-file-earmark-word'  :
                      document.fileExtension eq 'TXT'  ? 'bi-file-earmark-text'  :
                                                         'bi-file-earmark'}">
                </i>
            </div>

            <div class="doc-hero-info">
                <div class="doc-hero-title">${document.title}</div>
                <div class="doc-hero-filename">${document.originalName}</div>

                <div class="doc-hero-actions">
                    <a href="${pageContext.request.contextPath}/documents/download?id=${document.id}"
                       class="btn-action btn-download">
                        <i class="bi bi-download"></i> Download
                    </a>
                    <a href="${pageContext.request.contextPath}/search?q=${document.title}"
                       class="btn-action btn-search">
                        <i class="bi bi-search"></i> Search Inside
                    </a>
                    <button class="btn-action btn-delete"
                            onclick="confirmDelete(${document.id}, '${document.originalName}')">
                        <i class="bi bi-trash"></i> Delete
                    </button>
                    <a href="${pageContext.request.contextPath}/documents"
                       class="btn-action btn-back">
                        <i class="bi bi-arrow-left"></i> Back
                    </a>
                </div>
            </div>
        </div>

        <!-- ── Metadata Card ── -->
        <div class="info-card">
            <div class="info-card-title"><i class="bi bi-info-circle" style="color:#6366f1;margin-right:.3rem;"></i>File Details</div>

            <div class="info-row">
                <span class="info-key">Original Filename</span>
                <span class="info-val">${document.originalName}</span>
            </div>
            <div class="info-row">
                <span class="info-key">Stored As (UUID)</span>
                <span class="info-val" style="font-size:.75rem;color:var(--text-muted);">${document.filename}</span>
            </div>
            <div class="info-row">
                <span class="info-key">File Type</span>
                <span class="info-val">${document.fileType}</span>
            </div>
            <div class="info-row">
                <span class="info-key">File Size</span>
                <span class="info-val">${document.fileSizeKb} KB (${document.fileSize} bytes)</span>
            </div>
            <div class="info-row">
                <span class="info-key">Upload Date</span>
                <span class="info-val">
                    <fmt:formatDate value="${document.uploadDate}" pattern="dd MMMM yyyy, HH:mm" type="date"/>
                </span>
            </div>
            <div class="info-row">
                <span class="info-key">Index Status</span>
                <span class="info-val">
                    <c:choose>
                        <c:when test="${document.status eq 'INDEXED'}"><span class="badge-status badge-indexed">Indexed</span></c:when>
                        <c:when test="${document.status eq 'PENDING'}"><span class="badge-status badge-pending">Pending Indexing</span></c:when>
                        <c:otherwise><span class="badge-status badge-failed">Indexing Failed</span></c:otherwise>
                    </c:choose>
                </span>
            </div>
        </div>

        <!-- ── Index Status Note ── -->
        <c:if test="${document.status eq 'PENDING'}">
            <div style="background:rgba(245,158,11,0.08);border:1px solid rgba(245,158,11,0.2);border-radius:12px;padding:.85rem 1.1rem;font-size:.82rem;color:#fbbf24;display:flex;align-items:center;gap:.5rem;">
                <i class="bi bi-hourglass-split"></i>
                This document is being indexed in the background. Search results will appear within a few seconds.
            </div>
        </c:if>
        <c:if test="${document.status eq 'FAILED'}">
            <div style="background:rgba(239,68,68,0.08);border:1px solid rgba(239,68,68,0.2);border-radius:12px;padding:.85rem 1.1rem;font-size:.82rem;color:#fca5a5;display:flex;align-items:center;gap:.5rem;">
                <i class="bi bi-exclamation-triangle-fill"></i>
                Indexing failed for this document. The file may be corrupted or in an unsupported format. You can delete and re-upload it.
            </div>
        </c:if>

    </main>
</div>

<!-- Delete Modal -->
<div class="modal fade" id="deleteModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background:#1a1a35;border:1px solid rgba(255,255,255,0.1);border-radius:16px;">
            <div class="modal-header" style="border-bottom:1px solid rgba(255,255,255,0.08);padding:1.25rem 1.5rem;">
                <h5 class="modal-title" style="color:var(--text);font-size:.95rem;font-weight:700;">Delete Document</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body" style="padding:1.25rem 1.5rem;">
                <p style="color:rgba(255,255,255,0.7);font-size:.875rem;">
                    Permanently delete <strong id="deleteDocName" style="color:#f1f5f9;"></strong>?
                    This removes it from the search index and disk. This action cannot be undone.
                </p>
            </div>
            <div class="modal-footer" style="border-top:1px solid rgba(255,255,255,0.08);padding:1rem 1.5rem;gap:.5rem;">
                <button type="button" data-bs-dismiss="modal"
                    style="padding:.55rem 1.1rem;background:rgba(255,255,255,0.07);border:1px solid rgba(255,255,255,0.1);border-radius:9px;color:rgba(255,255,255,0.7);font-size:.84rem;cursor:pointer;font-family:inherit;">Cancel</button>
                <form id="deleteForm" action="${pageContext.request.contextPath}/documents/delete" method="post">
                    <input type="hidden" name="id" id="deleteDocId">
                    <button type="submit"
                        style="padding:.55rem 1.1rem;background:rgba(239,68,68,0.8);border:none;border-radius:9px;color:#fff;font-size:.84rem;font-weight:600;cursor:pointer;font-family:inherit;">
                        <i class="bi bi-trash me-1"></i>Delete
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function confirmDelete(docId, docName) {
        document.getElementById('deleteDocId').value = docId;
        document.getElementById('deleteDocName').textContent = docName;
        new bootstrap.Modal(document.getElementById('deleteModal')).show();
    }
    const toggle = document.getElementById('sidebarToggle');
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
