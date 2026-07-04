<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — UDAY SearchX</title>
    <meta name="description" content="Sign in to UDAY SearchX and search anything inside your documents.">

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">

    <!-- Bootstrap 5.3 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

    <style>
        *, *::before, *::after { box-sizing: border-box; }

        body {
            min-height: 100vh;
            margin: 0;
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
            background: #0d0d1a;
            background-image:
                radial-gradient(ellipse at 15% 50%, rgba(99,102,241,0.12) 0%, transparent 55%),
                radial-gradient(ellipse at 85% 15%, rgba(139,92,246,0.10) 0%, transparent 55%),
                radial-gradient(ellipse at 50% 90%, rgba(59,130,246,0.07) 0%, transparent 55%);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 1.5rem;
        }

        /* ── Auth Wrapper ── */
        .auth-wrapper {
            width: 100%;
            max-width: 430px;
        }

        /* ── Brand ── */
        .brand { text-align: center; margin-bottom: 2rem; }

        .brand-icon {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 52px; height: 52px;
            border-radius: 14px;
            background: linear-gradient(135deg, #6366f1, #8b5cf6);
            margin-bottom: 0.85rem;
            box-shadow: 0 8px 24px rgba(99,102,241,0.35);
        }

        .brand-icon i { font-size: 1.5rem; color: #fff; }

        .brand-name {
            display: block;
            font-size: 1.6rem;
            font-weight: 700;
            background: linear-gradient(135deg, #a5b4fc, #c4b5fd, #93c5fd);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
            letter-spacing: -0.4px;
        }

        .brand-tagline {
            display: block;
            font-size: 0.78rem;
            color: rgba(255,255,255,0.38);
            letter-spacing: 0.5px;
            margin-top: 0.2rem;
        }

        /* ── Card ── */
        .auth-card {
            background: rgba(255,255,255,0.042);
            backdrop-filter: blur(28px);
            -webkit-backdrop-filter: blur(28px);
            border: 1px solid rgba(255,255,255,0.08);
            border-radius: 22px;
            padding: 2.25rem 2.5rem;
            box-shadow:
                0 32px 64px rgba(0,0,0,0.55),
                inset 0 1px 0 rgba(255,255,255,0.06);
        }

        .auth-heading {
            font-size: 1.4rem;
            font-weight: 600;
            color: #f8fafc;
            margin-bottom: 0.3rem;
        }

        .auth-subheading {
            font-size: 0.84rem;
            color: rgba(255,255,255,0.42);
            margin-bottom: 1.75rem;
        }

        /* ── Alerts ── */
        .alert-auth {
            display: flex;
            align-items: flex-start;
            gap: 0.6rem;
            padding: 0.75rem 1rem;
            border-radius: 12px;
            font-size: 0.84rem;
            margin-bottom: 1.25rem;
            line-height: 1.4;
        }

        .alert-auth.error {
            background: rgba(239,68,68,0.1);
            border: 1px solid rgba(239,68,68,0.22);
            color: #fca5a5;
        }

        .alert-auth.success {
            background: rgba(34,197,94,0.1);
            border: 1px solid rgba(34,197,94,0.22);
            color: #86efac;
        }

        .alert-auth i { font-size: 1rem; flex-shrink: 0; margin-top: 0.05rem; }

        /* ── Form ── */
        .form-label {
            font-size: 0.79rem;
            font-weight: 500;
            color: rgba(255,255,255,0.62);
            margin-bottom: 0.4rem;
            display: block;
            letter-spacing: 0.2px;
        }

        .input-group-auth {
            position: relative;
            margin-bottom: 1.1rem;
        }

        .input-icon {
            position: absolute;
            left: 13px;
            top: 50%;
            transform: translateY(-50%);
            color: rgba(255,255,255,0.28);
            font-size: 0.95rem;
            pointer-events: none;
            z-index: 2;
        }

        .form-control-auth {
            width: 100%;
            padding: 0.68rem 2.75rem 0.68rem 2.5rem;
            background: rgba(255,255,255,0.05);
            border: 1px solid rgba(255,255,255,0.09);
            border-radius: 11px;
            color: #f1f5f9;
            font-size: 0.9rem;
            font-family: inherit;
            transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
            outline: none;
        }

        .form-control-auth::placeholder { color: rgba(255,255,255,0.22); }

        .form-control-auth:focus {
            background: rgba(255,255,255,0.08);
            border-color: rgba(99,102,241,0.65);
            box-shadow: 0 0 0 3.5px rgba(99,102,241,0.14);
        }

        /* Password toggle button */
        .toggle-password {
            position: absolute;
            right: 12px;
            top: 50%;
            transform: translateY(-50%);
            background: none;
            border: none;
            color: rgba(255,255,255,0.3);
            cursor: pointer;
            font-size: 0.95rem;
            padding: 0;
            transition: color 0.2s;
            z-index: 2;
        }
        .toggle-password:hover { color: rgba(255,255,255,0.65); }

        /* ── Submit Button ── */
        .btn-submit {
            width: 100%;
            padding: 0.72rem;
            border: none;
            border-radius: 11px;
            background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
            color: #fff;
            font-size: 0.9rem;
            font-weight: 600;
            font-family: inherit;
            letter-spacing: 0.2px;
            cursor: pointer;
            transition: transform 0.18s, box-shadow 0.18s, filter 0.18s;
            margin-top: 0.5rem;
            box-shadow: 0 4px 18px rgba(99,102,241,0.3);
        }

        .btn-submit:hover {
            transform: translateY(-1.5px);
            box-shadow: 0 10px 28px rgba(99,102,241,0.42);
            filter: brightness(1.08);
        }

        .btn-submit:active { transform: translateY(0); }

        /* ── Divider ── */
        .auth-divider {
            display: flex;
            align-items: center;
            gap: 0.85rem;
            margin: 1.3rem 0;
        }

        .auth-divider::before,
        .auth-divider::after {
            content: '';
            flex: 1;
            height: 1px;
            background: rgba(255,255,255,0.07);
        }

        .auth-divider span {
            font-size: 0.74rem;
            color: rgba(255,255,255,0.28);
            white-space: nowrap;
        }

        /* ── Footer link ── */
        .auth-footer {
            text-align: center;
            margin-top: 1.4rem;
            font-size: 0.84rem;
            color: rgba(255,255,255,0.4);
        }

        .auth-footer a {
            color: #a78bfa;
            text-decoration: none;
            font-weight: 500;
            transition: color 0.2s;
        }

        .auth-footer a:hover { color: #c4b5fd; text-decoration: underline; }

        /* ── Responsive ── */
        @media (max-width: 480px) {
            .auth-card { padding: 1.75rem 1.5rem; }
        }
    </style>
</head>
<body>

<div class="auth-wrapper">

    <!-- Brand -->
    <div class="brand">
        <div class="brand-icon">
            <i class="bi bi-search-heart"></i>
        </div>
        <span class="brand-name">UDAY SearchX</span>
        <span class="brand-tagline">Search Anything Inside Documents</span>
    </div>

    <!-- Card -->
    <div class="auth-card">
        <h1 class="auth-heading">Welcome back</h1>
        <p class="auth-subheading">Sign in to your account to continue</p>

        <!-- Error Message -->
        <c:if test="${not empty errorMessage}">
            <div class="alert-auth error" role="alert">
                <i class="bi bi-exclamation-circle-fill"></i>
                <span>${errorMessage}</span>
            </div>
        </c:if>

        <!-- Registered Success Banner -->
        <c:if test="${param.registered == 'true'}">
            <div class="alert-auth success" role="alert">
                <i class="bi bi-check-circle-fill"></i>
                <span>Account created successfully! Sign in to get started.</span>
            </div>
        </c:if>

        <!-- Logout Success Banner -->
        <c:if test="${param.logout == 'true'}">
            <div class="alert-auth success" role="alert">
                <i class="bi bi-box-arrow-left"></i>
                <span>You have been signed out successfully.</span>
            </div>
        </c:if>

        <!-- Login Form -->
        <form action="${pageContext.request.contextPath}/login"
              method="post" id="loginForm" novalidate>

            <!-- Username -->
            <div>
                <label for="username" class="form-label">Username</label>
                <div class="input-group-auth">
                    <i class="bi bi-person input-icon"></i>
                    <input type="text"
                           id="username"
                           name="username"
                           class="form-control-auth"
                           placeholder="Enter your username"
                           value="${not empty username ? username : ''}"
                           autocomplete="username"
                           required>
                </div>
            </div>

            <!-- Password -->
            <div>
                <label for="password" class="form-label">Password</label>
                <div class="input-group-auth">
                    <i class="bi bi-lock input-icon"></i>
                    <input type="password"
                           id="password"
                           name="password"
                           class="form-control-auth"
                           placeholder="Enter your password"
                           autocomplete="current-password"
                           required>
                    <button type="button"
                            class="toggle-password"
                            aria-label="Toggle password visibility"
                            onclick="togglePassword('password', this)">
                        <i class="bi bi-eye" id="eyeIcon-password"></i>
                    </button>
                </div>
            </div>

            <!-- Submit -->
            <button type="submit" id="loginBtn" class="btn-submit">
                <i class="bi bi-box-arrow-in-right me-1"></i> Sign In
            </button>

        </form>

        <div class="auth-divider"><span>Don't have an account?</span></div>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/register">
                Create a free account <i class="bi bi-arrow-right"></i>
            </a>
        </div>
    </div>

</div>

<!-- Bootstrap 5 JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    // Password visibility toggle
    function togglePassword(fieldId, btn) {
        const input = document.getElementById(fieldId);
        const icon  = btn.querySelector('i');
        if (input.type === 'password') {
            input.type = 'text';
            icon.className = 'bi bi-eye-slash';
        } else {
            input.type = 'password';
            icon.className = 'bi bi-eye';
        }
    }

    // Prevent double-submit
    document.getElementById('loginForm').addEventListener('submit', function () {
        const btn = document.getElementById('loginBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status"></span>Signing in...';
    });
</script>

</body>
</html>
