<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Documents — UDAY SearchX</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        :root { --bg:#0d0d1a;--sidebar-bg:#111128;--sidebar-w:260px;--nav-h:64px;--card-bg:rgba(255,255,255,0.04);--card-border:rgba(255,255,255,0.07);--primary:#6366f1;--text:#f1f5f9;--text-muted:rgba(255,255,255,0.45);--radius:14px; }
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
        .main-content{padding:calc(var(--nav-h) + 1.75rem) 1.75rem 2rem}

        /* ── Page header ── */
        .page-header{display:flex;align-items:center;justify-content:space-between;margin-bottom:1.5rem;flex-wrap:wrap;gap:1rem}
        .page-title{font-size:1.4rem;font-weight:700;color:var(--text)}
        .btn-primary-grad{padding:.6rem 1.25rem;background:linear-gradient(135deg,#6366f1,#8b5cf6);border:none;border-radius:10px;color:#fff;font-size:.85rem;font-weight:600;font-family:inherit;cursor:pointer;text-decoration:none;display:inline-flex;align-items:center;gap:.4rem;transition:filter .18s}
        .btn-primary-grad:hover{filter:brightness(1.1);color:#fff}

        /* ── Alerts ── */
        .alert-success{background:rgba(16,185,129,0.1);border:1px solid rgba(16,185,129,0.2);border-radius:12px;padding:.75rem 1rem;color:#6ee7b7;font-size:.84rem;margin-bottom:1.25rem;display:flex;align-items:center;gap:.5rem}
        .alert-error{background:rgba(239,68,68,0.1);border:1px solid rgba(239,68,68,0.2);border-radius:12px;padding:.75rem 1rem;color:#fca5a5;font-size:.84rem;margin-bottom:1.25rem;display:flex;align-items:center;gap:.5rem}

        /* ── Table card ── */
        .table-card{background:var(--card-bg);border:1px solid var(--card-border);border-radius:var(--radius);overflow:hidden}
        .table-head{display:flex;align-items:center;justify-content:space-between;padding:.9rem 1.25rem;border-bottom:1px solid rgba(255,255,255,0.06)}
        .table-title{font-size:.88rem;font-weight:600;color:var(--text)}
        .doc-count{font-size:.78rem;color:var(--text-muted)}
        .dark-table{width:100%;border-collapse:collapse}
        .dark-table th{font-size:.7rem;font-weight:600;text-transform:uppercase;letter-spacing:.06em;color:var(--text-muted);padding:.65rem 1.25rem;text-align:left;border-bottom:1px solid rgba(255,255,255,0.06);white-space:nowrap}
        .dark-table td{padding:.8rem 1.25rem;font-size:.84rem;color:rgba(255,255,255,0.75);border-bottom:1px solid rgba(255,255,255,0.04);vertical-align:middle}
        .dark-table tr:last-child td{border-bottom:none}
        .dark-table tr:hover td{background:rgba(255,255,255,0.025)}

        /* ── Badges ── */
        .badge-filetype{display:inline-block;padding:.15rem .5rem;border-radius:5px;font-size:.65rem;font-weight:700;text-transform:uppercase}
        .badge-pdf{background:rgba(239,68,68,0.18);color:#f87171}
        .badge-docx{background:rgba(59,130,246,0.18);color:#93c5fd}
        .badge-txt{background:rgba(148,163,184,0.18);color:#cbd5e1}
        .badge-file{background:rgba(99,102,241,0.18);color:#a5b4fc}
        .badge-status{display:inline-block;padding:.2rem .6rem;border-radius:20px;font-size:.7rem;font-weight:600}
        .badge-indexed{background:rgba(16,185,129,0.15);color:#34d399}
        .badge-pending{background:rgba(245,158,11,0.15);color:#fbbf24}
        .badge-failed{background:rgba(239,68,68,0.15);color:#f87171}

        /* ── Action buttons ── */
        .action-btns{display:flex;gap:.4rem}
        .action-btn{width:30px;height:30px;border-radius:7px;display:flex;align-items:center;justify-content:center;font-size:.85rem;text-decoration:none;transition:background .18s,color .18s;border:1px solid rgba(255,255,255,0.08);background:rgba(255,255,255,0.04);color:var(--text-muted)}
        .action-btn:hover{background:rgba(99,102,241,0.15);color:#a5b4fc;border-color:rgba(99,102,241,0.3)}
        .action-btn.danger:hover{background:rgba(239,68,68,0.12);color:#f87171;border-color:rgba(239,68,68,0.3)}

        /* ── Empty state ── */
        .empty-state{text-align:center;padding:3.5rem 1rem;color:var(--text-muted)}
        .empty-state i{font-size:3rem;opacity:.25;display:block;margin-bottom:.75rem}
        .empty-state p{font-size:.875rem;margin-bottom:1.25rem}

        @media (max-width:992px){.sidebar{transform:translateX(-100%)}.sidebar.open{transform:translateX(0)}.main-wrapper{margin-left:0}.topnav{left:0}}
        @media (max-width:576px){.main-content{padding:calc(var(--nav-h) + 1rem) 1rem 2rem}}
    </style>
</head>
<body>

<jsp:include page="/WEB-INF/jsp/layout/sidebar.jsp"/>

<div class="main-wrapper">
    <jsp:include page="/WEB-INF/jsp/layout/navbar.jsp"/>

    <main class="main-content">

        <!-- Page Header -->
        <div class="page-header">
            <h1 class="page-title"><i class="bi bi-folder2-open" style="color:#6366f1;margin-right:.5rem;"></i>My Documents</h1>
            <a href="${pageContext.request.contextPath}/documents/upload" class="btn-primary-grad">
                <i class="bi bi-cloud-upload"></i> Upload Document
            </a>
        </div>

        <!-- Success/Error Banners -->
        <c:if test="${param.uploaded eq 'true'}">
            <div class="alert-success">
                <i class="bi bi-check-circle-fill"></i>
                Document uploaded successfully! It is being indexed in the background.
            </div>
        </c:if>
        <c:if test="${param.deleted eq 'true'}">
            <div class="alert-success">
                <i class="bi bi-check-circle-fill"></i>
                Document deleted successfully.
            </div>
        </c:if>
        <c:if test="${param.error eq 'delete_failed'}">
            <div class="alert-error">
                <i class="bi bi-exclamation-triangle-fill"></i>
                Delete failed. The document may not exist or you do not own it.
            </div>
        </c:if>

        <!-- Documents Table -->
        <div class="table-card">
            <div class="table-head">
                <span class="table-title"><i class="bi bi-files" style="color:#6366f1;margin-right:.4rem;"></i>All Documents</span>
                <span class="doc-count">${documents.size()} file(s)</span>
            </div>

            <c:choose>
                <c:when test="${empty documents}">
                    <div class="empty-state">
                        <i class="bi bi-cloud-upload"></i>
                        <p>No documents uploaded yet.</p>
                        <a href="${pageContext.request.contextPath}/documents/upload" class="btn-primary-grad">
                            <i class="bi bi-plus-lg"></i> Upload Your First Document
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
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="doc" items="${documents}">
                                <tr>
                                    <td style="max-width:260px;">
                                        <div style="display:flex;align-items:center;gap:.5rem;">
                                            <i class="bi bi-file-earmark" style="color:#6366f1;flex-shrink:0;"></i>
                                            <div>
                                                <div style="font-size:.84rem;color:#e2e8f0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:220px;" title="${doc.originalName}">
                                                    ${doc.originalName}
                                                </div>
                                                <div style="font-size:.72rem;color:var(--text-muted);">${doc.title}</div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${doc.fileType eq 'application/pdf'}"><span class="badge-filetype badge-pdf">PDF</span></c:when>
                                            <c:when test="${doc.fileExtension eq 'DOCX'}"><span class="badge-filetype badge-docx">DOCX</span></c:when>
                                            <c:when test="${doc.fileType eq 'text/plain'}"><span class="badge-filetype badge-txt">TXT</span></c:when>
                                            <c:otherwise><span class="badge-filetype badge-file">${doc.fileExtension}</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="white-space:nowrap;">${doc.fileSizeKb} KB</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${doc.status eq 'INDEXED'}"><span class="badge-status badge-indexed">Indexed</span></c:when>
                                            <c:when test="${doc.status eq 'PENDING'}"><span class="badge-status badge-pending">Pending</span></c:when>
                                            <c:otherwise><span class="badge-status badge-failed">Failed</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="white-space:nowrap;color:var(--text-muted);">
                                        <fmt:formatDate value="${doc.uploadDate}" pattern="dd MMM yyyy" type="date"/>
                                    </td>
                                    <td>
                                        <div class="action-btns">
                                            <a href="${pageContext.request.contextPath}/documents/view?id=${doc.id}" class="action-btn" title="View"><i class="bi bi-eye"></i></a>
                                            <a href="${pageContext.request.contextPath}/search?q=${doc.title}" class="action-btn" title="Search inside"><i class="bi bi-search"></i></a>
                                            <a href="${pageContext.request.contextPath}/documents/download?id=${doc.id}" class="action-btn" title="Download"><i class="bi bi-download"></i></a>
                                            <button class="action-btn danger"
                                                    title="Delete"
                                                    onclick="confirmDelete(${doc.id}, '${doc.originalName}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>

    </main>
</div>

<!-- Delete Confirm Modal -->
<div class="modal fade" id="deleteModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content" style="background:#1a1a35;border:1px solid rgba(255,255,255,0.1);border-radius:16px;">
            <div class="modal-header" style="border-bottom:1px solid rgba(255,255,255,0.08);padding:1.25rem 1.5rem;">
                <h5 class="modal-title" style="color:var(--text);font-size:.95rem;font-weight:700;">Delete Document</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body" style="padding:1.25rem 1.5rem;">
                <p style="color:rgba(255,255,255,0.7);font-size:.875rem;">
                    Are you sure you want to delete <strong id="deleteDocName" style="color:#f1f5f9;"></strong>?
                    This will also remove it from the search index. This action cannot be undone.
                </p>
            </div>
            <div class="modal-footer" style="border-top:1px solid rgba(255,255,255,0.08);padding:1rem 1.5rem;gap:.5rem;">
                <button type="button" data-bs-dismiss="modal"
                    style="padding:.55rem 1.1rem;background:rgba(255,255,255,0.07);border:1px solid rgba(255,255,255,0.1);border-radius:9px;color:rgba(255,255,255,0.7);font-size:.84rem;cursor:pointer;font-family:inherit;">
                    Cancel
                </button>
                <form id="deleteForm" method="post">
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
        document.getElementById('deleteForm').action =
            '${pageContext.request.contextPath}/documents/delete';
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
