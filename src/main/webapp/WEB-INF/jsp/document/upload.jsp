<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Upload Document — UDAY SearchX</title>
    <meta name="description" content="Upload PDF, DOCX or TXT documents to UDAY SearchX for full-text search.">

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

    <style>
        :root {
            --bg:#0d0d1a; --sidebar-bg:#111128; --sidebar-w:260px; --nav-h:64px;
            --card-bg:rgba(255,255,255,0.04); --card-border:rgba(255,255,255,0.07);
            --primary:#6366f1; --text:#f1f5f9; --text-muted:rgba(255,255,255,0.45); --radius:14px;
        }
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
        body { font-family:'Inter',-apple-system,sans-serif; background:var(--bg); color:var(--text); min-height:100vh; }

        /* ── Sidebar ── */
        .sidebar{position:fixed;left:0;top:0;bottom:0;width:var(--sidebar-w);background:var(--sidebar-bg);border-right:1px solid rgba(255,255,255,0.06);display:flex;flex-direction:column;z-index:1000;transition:transform 0.3s}
        .sidebar-brand{display:flex;align-items:center;gap:.75rem;padding:1.25rem 1.5rem 1rem;border-bottom:1px solid rgba(255,255,255,0.05)}
        .sidebar-brand-icon{width:36px;height:36px;border-radius:10px;background:linear-gradient(135deg,#6366f1,#8b5cf6);display:flex;align-items:center;justify-content:center;font-size:1rem;color:#fff;box-shadow:0 4px 12px rgba(99,102,241,0.35);flex-shrink:0}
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

        /* ── Topnav ── */
        .topnav{position:fixed;top:0;left:var(--sidebar-w);right:0;height:var(--nav-h);background:rgba(13,13,26,0.88);backdrop-filter:blur(20px);border-bottom:1px solid rgba(255,255,255,0.06);display:flex;align-items:center;gap:1rem;padding:0 1.5rem;z-index:900}
        .topnav-title{font-size:.95rem;font-weight:600;color:var(--text)}
        .topnav-right{margin-left:auto;display:flex;align-items:center;gap:.5rem}
        .topnav-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#6366f1,#8b5cf6);border:none;cursor:pointer;display:flex;align-items:center;justify-content:center;transition:box-shadow .2s}
        .topnav-avatar:hover{box-shadow:0 0 0 3px rgba(99,102,241,0.35)}
        .avatar-initial{font-size:.8rem;font-weight:700;color:#fff}
        .topnav-dropdown{background:#1a1a35;border:1px solid rgba(255,255,255,0.1);border-radius:12px;padding:.5rem;min-width:200px;box-shadow:0 20px 40px rgba(0,0,0,0.5)}
        .dropdown-header{padding:.5rem .75rem .25rem;display:flex;flex-direction:column}
        .dropdown-username{font-size:.85rem;font-weight:600;color:var(--text)}
        .dropdown-role{font-size:.7rem;color:var(--text-muted);text-transform:uppercase}
        .dropdown-divider-dark{border-color:rgba(255,255,255,0.08)}
        .dropdown-item-dark{color:rgba(255,255,255,0.7)!important;border-radius:8px;font-size:.84rem;padding:.5rem .75rem;transition:background .15s}
        .dropdown-item-dark:hover{background:rgba(255,255,255,0.07)!important;color:#fff!important}
        .text-danger-light{color:#f87171!important}

        /* ── Layout ── */
        .main-wrapper{margin-left:var(--sidebar-w);min-height:100vh}
        .main-content{padding:calc(var(--nav-h) + 2rem) 1.75rem 3rem;max-width:760px}

        /* ── Upload Card ── */
        .upload-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: var(--radius);
            padding: 2rem;
        }

        .upload-title {
            font-size: 1.25rem;
            font-weight: 700;
            color: var(--text);
            margin-bottom: 0.25rem;
        }

        .upload-sub {
            font-size: 0.84rem;
            color: var(--text-muted);
            margin-bottom: 1.75rem;
        }

        /* ── Drop Zone ── */
        .drop-zone {
            border: 2px dashed rgba(99,102,241,0.35);
            border-radius: 14px;
            background: rgba(99,102,241,0.04);
            padding: 3rem 2rem;
            text-align: center;
            cursor: pointer;
            transition: border-color 0.25s, background 0.25s;
            position: relative;
        }

        .drop-zone:hover, .drop-zone.drag-over {
            border-color: rgba(99,102,241,0.7);
            background: rgba(99,102,241,0.09);
        }

        .drop-zone input[type="file"] {
            position: absolute;
            inset: 0;
            opacity: 0;
            cursor: pointer;
            width: 100%;
            height: 100%;
        }

        .drop-icon {
            font-size: 3rem;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
            margin-bottom: 0.75rem;
            line-height: 1;
        }

        .drop-label {
            font-size: 1rem;
            font-weight: 600;
            color: var(--text);
            margin-bottom: 0.35rem;
        }

        .drop-sub {
            font-size: 0.8rem;
            color: var(--text-muted);
        }

        /* ── File preview ── */
        .file-preview {
            display: none;
            align-items: center;
            gap: 1rem;
            background: rgba(99,102,241,0.08);
            border: 1px solid rgba(99,102,241,0.25);
            border-radius: 11px;
            padding: 0.9rem 1.1rem;
            margin-top: 1.1rem;
        }

        .file-preview.visible { display: flex; }

        .file-preview-icon {
            width: 42px; height: 42px;
            border-radius: 10px;
            display: flex; align-items: center; justify-content: center;
            font-size: 1.2rem;
            flex-shrink: 0;
        }

        .file-preview-info { flex: 1; min-width: 0; }
        .file-preview-name {
            font-size: 0.88rem; font-weight: 600; color: var(--text);
            white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
        }
        .file-preview-size { font-size: 0.74rem; color: var(--text-muted); }

        .file-preview-remove {
            background: none; border: none;
            color: var(--text-muted); font-size: 1.1rem;
            cursor: pointer; padding: 2px;
            transition: color 0.2s; flex-shrink: 0;
        }
        .file-preview-remove:hover { color: #f87171; }

        /* ── Form fields ── */
        .form-section { margin-top: 1.5rem; }
        .form-label-dark { font-size: 0.8rem; font-weight: 500; color: var(--text-muted); margin-bottom: 0.4rem; display: block; }
        .form-control-dark {
            width: 100%;
            padding: 0.65rem 0.9rem;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.09);
            border-radius: 10px;
            color: var(--text);
            font-size: 0.88rem;
            font-family: inherit;
            outline: none;
            transition: border-color 0.2s, box-shadow 0.2s;
        }
        .form-control-dark::placeholder { color: rgba(255,255,255,0.2); }
        .form-control-dark:focus { border-color: rgba(99,102,241,0.55); box-shadow: 0 0 0 3px rgba(99,102,241,0.1); }

        /* ── Progress bar ── */
        .progress-section {
            display: none;
            margin-top: 1.25rem;
        }

        .progress-label {
            font-size: 0.78rem;
            color: var(--text-muted);
            margin-bottom: 0.4rem;
            display: flex;
            justify-content: space-between;
        }

        .progress-track {
            height: 6px;
            background: rgba(255,255,255,0.08);
            border-radius: 99px;
            overflow: hidden;
        }

        .progress-fill {
            height: 100%;
            background: linear-gradient(90deg, #6366f1, #8b5cf6);
            border-radius: 99px;
            width: 0%;
            transition: width 0.3s ease;
        }

        .progress-status {
            font-size: 0.75rem;
            color: var(--text-muted);
            margin-top: 0.4rem;
        }

        /* ── Allowed types chips ── */
        .allowed-types {
            display: flex;
            gap: 0.5rem;
            margin-top: 0.9rem;
            flex-wrap: wrap;
        }

        .type-chip {
            display: inline-flex;
            align-items: center;
            gap: 0.3rem;
            padding: 0.25rem 0.7rem;
            border-radius: 20px;
            font-size: 0.72rem;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.03em;
        }

        .type-pdf  { background: rgba(239,68,68,0.12);  color: #f87171; }
        .type-docx { background: rgba(59,130,246,0.12); color: #93c5fd; }
        .type-txt  { background: rgba(148,163,184,0.12); color: #cbd5e1; }

        /* ── Submit button ── */
        .btn-upload {
            width: 100%;
            padding: 0.85rem;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            border: none;
            border-radius: 12px;
            color: #fff;
            font-size: 0.95rem;
            font-weight: 600;
            font-family: inherit;
            cursor: pointer;
            transition: filter 0.2s, transform 0.15s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 0.5rem;
            margin-top: 1.5rem;
        }

        .btn-upload:hover   { filter: brightness(1.1); }
        .btn-upload:active  { transform: scale(0.99); }
        .btn-upload:disabled { opacity: 0.5; cursor: not-allowed; filter: none; }

        /* ── Error/Success alerts ── */
        .alert-error {
            background: rgba(239,68,68,0.1);
            border: 1px solid rgba(239,68,68,0.2);
            border-radius: 12px;
            padding: 0.85rem 1.1rem;
            color: #fca5a5;
            font-size: 0.85rem;
            margin-bottom: 1.25rem;
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }

        /* ── Responsive ── */
        @media (max-width: 992px) { .sidebar{transform:translateX(-100%)} .sidebar.open{transform:translateX(0)} .main-wrapper{margin-left:0} .topnav{left:0} }
        @media (max-width: 576px) { .main-content{padding:calc(var(--nav-h) + 1rem) 1rem 2rem} }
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

        <!-- Page Header -->
        <div style="margin-bottom:1.75rem;">
            <h1 style="font-size:1.5rem;font-weight:700;color:var(--text);margin-bottom:.2rem;">
                Upload Document
            </h1>
            <p style="font-size:.85rem;color:var(--text-muted);">
                Upload a PDF, DOCX, or TXT file. It will be indexed and become searchable.
            </p>
        </div>

        <!-- Error Alert -->
        <c:if test="${not empty uploadError}">
            <div class="alert-error">
                <i class="bi bi-exclamation-triangle-fill"></i>
                ${uploadError}
            </div>
        </c:if>

        <!-- Upload Card -->
        <div class="upload-card">

            <form id="uploadForm"
                  action="${pageContext.request.contextPath}/documents/upload"
                  method="post"
                  enctype="multipart/form-data">

                <!-- ── Drop Zone ── -->
                <div class="drop-zone" id="dropZone">
                    <input type="file"
                           name="file"
                           id="fileInput"
                           accept=".pdf,.docx,.txt,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document,text/plain">

                    <div class="drop-icon"><i class="bi bi-cloud-upload"></i></div>
                    <div class="drop-label">Drag & drop your file here</div>
                    <div class="drop-sub">or click to browse</div>
                </div>

                <!-- ── Allowed Type Chips ── -->
                <div class="allowed-types">
                    <span class="type-chip type-pdf"><i class="bi bi-file-earmark-pdf"></i> PDF</span>
                    <span class="type-chip type-docx"><i class="bi bi-file-earmark-word"></i> DOCX</span>
                    <span class="type-chip type-txt"><i class="bi bi-file-earmark-text"></i> TXT</span>
                    <span style="font-size:.72rem;color:var(--text-muted);align-self:center;">· Max 50 MB</span>
                </div>

                <!-- ── File Preview ── -->
                <div class="file-preview" id="filePreview">
                    <div class="file-preview-icon" id="previewIcon">
                        <i class="bi bi-file-earmark" style="color:#a5b4fc;"></i>
                    </div>
                    <div class="file-preview-info">
                        <div class="file-preview-name" id="previewName">—</div>
                        <div class="file-preview-size" id="previewSize">—</div>
                    </div>
                    <button type="button" class="file-preview-remove" id="removeFile" title="Remove file">
                        <i class="bi bi-x-circle"></i>
                    </button>
                </div>

                <!-- ── Progress Bar ── -->
                <div class="progress-section" id="progressSection">
                    <div class="progress-label">
                        <span>Uploading…</span>
                        <span id="progressPct">0%</span>
                    </div>
                    <div class="progress-track">
                        <div class="progress-fill" id="progressFill"></div>
                    </div>
                    <div class="progress-status" id="progressStatus">Preparing upload…</div>
                </div>

                <!-- ── Submit ── -->
                <button type="submit"
                        class="btn-upload"
                        id="uploadBtn"
                        disabled>
                    <i class="bi bi-cloud-upload"></i>
                    Upload & Index Document
                </button>

            </form>

        </div>

        <!-- ── Format Info ── -->
        <div style="margin-top:1.5rem;background:var(--card-bg);border:1px solid var(--card-border);border-radius:var(--radius);padding:1.25rem 1.5rem;">
            <p style="font-size:.82rem;font-weight:600;color:var(--text);margin-bottom:.75rem;">
                <i class="bi bi-info-circle" style="color:#6366f1;margin-right:.4rem;"></i>
                What happens after upload?
            </p>
            <div class="row g-3">
                <div class="col-md-4">
                    <div style="display:flex;gap:.6rem;align-items:flex-start;">
                        <div style="width:28px;height:28px;border-radius:8px;background:rgba(99,102,241,0.15);display:flex;align-items:center;justify-content:center;font-size:.8rem;color:#a5b4fc;flex-shrink:0;">1</div>
                        <div>
                            <div style="font-size:.8rem;font-weight:600;color:var(--text);">File Saved</div>
                            <div style="font-size:.73rem;color:var(--text-muted);">Renamed with UUID, stored securely</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div style="display:flex;gap:.6rem;align-items:flex-start;">
                        <div style="width:28px;height:28px;border-radius:8px;background:rgba(99,102,241,0.15);display:flex;align-items:center;justify-content:center;font-size:.8rem;color:#a5b4fc;flex-shrink:0;">2</div>
                        <div>
                            <div style="font-size:.8rem;font-weight:600;color:var(--text);">Text Extracted</div>
                            <div style="font-size:.73rem;color:var(--text-muted);">PDFBox / POI parses content</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div style="display:flex;gap:.6rem;align-items:flex-start;">
                        <div style="width:28px;height:28px;border-radius:8px;background:rgba(16,185,129,0.15);display:flex;align-items:center;justify-content:center;font-size:.8rem;color:#34d399;flex-shrink:0;">3</div>
                        <div>
                            <div style="font-size:.8rem;font-weight:600;color:var(--text);">Indexed</div>
                            <div style="font-size:.73rem;color:var(--text-muted);">Keywords stored, ready to search</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // ── File selection handler ──
    const fileInput   = document.getElementById('fileInput');
    const dropZone    = document.getElementById('dropZone');
    const preview     = document.getElementById('filePreview');
    const previewName = document.getElementById('previewName');
    const previewSize = document.getElementById('previewSize');
    const previewIcon = document.getElementById('previewIcon');
    const removeBtn   = document.getElementById('removeFile');
    const uploadBtn   = document.getElementById('uploadBtn');
    const progressSec = document.getElementById('progressSection');

    const TYPE_ICONS = {
        'pdf':  '<i class="bi bi-file-earmark-pdf" style="color:#f87171;font-size:1.2rem;"></i>',
        'docx': '<i class="bi bi-file-earmark-word" style="color:#93c5fd;font-size:1.2rem;"></i>',
        'txt':  '<i class="bi bi-file-earmark-text" style="color:#cbd5e1;font-size:1.2rem;"></i>'
    };

    function formatBytes(bytes) {
        if (bytes < 1024)     return bytes + ' B';
        if (bytes < 1048576)  return (bytes/1024).toFixed(1) + ' KB';
        return (bytes/1048576).toFixed(2) + ' MB';
    }

    function showPreview(file) {
        const ext = file.name.split('.').pop().toLowerCase();
        previewName.textContent = file.name;
        previewSize.textContent = formatBytes(file.size);
        previewIcon.innerHTML   = TYPE_ICONS[ext] || '<i class="bi bi-file-earmark" style="color:#a5b4fc;font-size:1.2rem;"></i>';
        preview.classList.add('visible');
        uploadBtn.disabled = false;
    }

    function clearFile() {
        fileInput.value = '';
        preview.classList.remove('visible');
        uploadBtn.disabled = true;
    }

    fileInput.addEventListener('change', () => {
        if (fileInput.files.length > 0) showPreview(fileInput.files[0]);
        else clearFile();
    });

    removeBtn.addEventListener('click', clearFile);

    // ── Drag & drop ──
    ['dragenter','dragover'].forEach(evt => {
        dropZone.addEventListener(evt, e => {
            e.preventDefault();
            dropZone.classList.add('drag-over');
        });
    });
    ['dragleave','drop'].forEach(evt => {
        dropZone.addEventListener(evt, e => {
            e.preventDefault();
            dropZone.classList.remove('drag-over');
        });
    });
    dropZone.addEventListener('drop', e => {
        const dt = e.dataTransfer;
        if (dt.files.length > 0) {
            // Transfer files to the input
            const dataTransfer = new DataTransfer();
            dataTransfer.items.add(dt.files[0]);
            fileInput.files = dataTransfer.files;
            showPreview(dt.files[0]);
        }
    });

    // ── Progress bar on submit (XHR) ──
    document.getElementById('uploadForm').addEventListener('submit', function(e) {
        e.preventDefault();

        if (fileInput.files.length === 0) return;

        const formData = new FormData(this);
        const xhr      = new XMLHttpRequest();

        progressSec.style.display = 'block';
        uploadBtn.disabled = true;

        xhr.upload.addEventListener('progress', function(e) {
            if (e.lengthComputable) {
                const pct = Math.round((e.loaded / e.total) * 100);
                document.getElementById('progressFill').style.width = pct + '%';
                document.getElementById('progressPct').textContent  = pct + '%';
                document.getElementById('progressStatus').textContent =
                    pct < 100 ? 'Uploading file…' : 'Processing & indexing…';
            }
        });

        xhr.addEventListener('load', function() {
            document.getElementById('progressFill').style.width = '100%';
            document.getElementById('progressPct').textContent  = '100%';
            document.getElementById('progressStatus').textContent = 'Done! Redirecting…';
            // Follow the redirect
            window.location.href = xhr.responseURL || '${pageContext.request.contextPath}/documents';
        });

        xhr.addEventListener('error', function() {
            progressSec.style.display = 'none';
            uploadBtn.disabled = false;
            alert('Upload failed. Please try again.');
        });

        xhr.open('POST', '${pageContext.request.contextPath}/documents/upload');
        xhr.send(formData);
    });

    // ── Mobile sidebar ──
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
