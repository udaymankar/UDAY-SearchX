<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account — UDAY SearchX</title>
    <meta name="description" content="Create your UDAY SearchX account and start searching inside your documents instantly.">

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
                radial-gradient(ellipse at 85% 50%, rgba(99,102,241,0.12) 0%, transparent 55%),
                radial-gradient(ellipse at 15% 20%, rgba(139,92,246,0.10) 0%, transparent 55%),
                radial-gradient(ellipse at 50% 95%, rgba(59,130,246,0.07) 0%, transparent 55%);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 1.5rem;
        }

        .auth-wrapper { width: 100%; max-width: 460px; }

        /* ── Brand ── */
        .brand { text-align: center; margin-bottom: 1.75rem; }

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
            margin-bottom: 1.6rem;
        }

        /* ── Alert ── */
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

        .alert-auth i { font-size: 1rem; flex-shrink: 0; margin-top: 0.05rem; }

        /* ── Form fields ── */
        .form-row {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 0 1rem;
        }

        .field-group { margin-bottom: 1rem; }

        .form-label {
            font-size: 0.79rem;
            font-weight: 500;
            color: rgba(255,255,255,0.62);
            margin-bottom: 0.4rem;
            display: block;
            letter-spacing: 0.2px;
        }

        .input-group-auth { position: relative; }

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
            font-size: 0.88rem;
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

        .form-control-auth.is-invalid {
            border-color: rgba(239,68,68,0.55) !important;
        }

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

        /* ── Password strength ── */
        .strength-bar-wrap {
            height: 3px;
            background: rgba(255,255,255,0.07);
            border-radius: 99px;
            margin-top: 6px;
            overflow: hidden;
        }

        .strength-bar {
            height: 100%;
            border-radius: 99px;
            width: 0;
            transition: width 0.3s, background 0.3s;
        }

        .strength-label {
            font-size: 0.72rem;
            color: rgba(255,255,255,0.35);
            margin-top: 4px;
            display: block;
        }

        /* ── Hint text ── */
        .field-hint {
            font-size: 0.72rem;
            color: rgba(255,255,255,0.3);
            margin-top: 4px;
            display: block;
        }

        /* ── Submit ── */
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
            margin-top: 0.4rem;
            box-shadow: 0 4px 18px rgba(99,102,241,0.3);
        }

        .btn-submit:hover {
            transform: translateY(-1.5px);
            box-shadow: 0 10px 28px rgba(99,102,241,0.42);
            filter: brightness(1.08);
        }

        .btn-submit:active { transform: translateY(0); }
        .btn-submit:disabled { opacity: 0.7; cursor: not-allowed; }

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

        /* ── Terms ── */
        .terms-text {
            font-size: 0.75rem;
            color: rgba(255,255,255,0.3);
            text-align: center;
            margin-top: 0.85rem;
            line-height: 1.5;
        }

        @media (max-width: 520px) {
            .auth-card { padding: 1.75rem 1.5rem; }
            .form-row  { grid-template-columns: 1fr; }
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
        <h1 class="auth-heading">Create your account</h1>
        <p class="auth-subheading">Join UDAY SearchX — it's free</p>

        <!-- Error Message -->
        <c:if test="${not empty errorMessage}">
            <div class="alert-auth error" role="alert">
                <i class="bi bi-exclamation-circle-fill"></i>
                <span>${errorMessage}</span>
            </div>
        </c:if>

        <!-- Register Form -->
        <form action="${pageContext.request.contextPath}/register"
              method="post" id="registerForm" novalidate>

            <!-- Username + Email Row -->
            <div class="form-row">

                <!-- Username -->
                <div class="field-group">
                    <label for="username" class="form-label">Username</label>
                    <div class="input-group-auth">
                        <i class="bi bi-at input-icon"></i>
                        <input type="text"
                               id="username"
                               name="username"
                               class="form-control-auth"
                               placeholder="e.g. uday_21"
                               value="${not empty username ? username : ''}"
                               autocomplete="username"
                               maxlength="50"
                               required>
                    </div>
                    <span class="field-hint">3–50 chars, letters &amp; numbers</span>
                </div>

                <!-- Email -->
                <div class="field-group">
                    <label for="email" class="form-label">Email</label>
                    <div class="input-group-auth">
                        <i class="bi bi-envelope input-icon"></i>
                        <input type="email"
                               id="email"
                               name="email"
                               class="form-control-auth"
                               placeholder="you@example.com"
                               value="${not empty email ? email : ''}"
                               autocomplete="email"
                               required>
                    </div>
                </div>

            </div>

            <!-- Password -->
            <div class="field-group">
                <label for="password" class="form-label">Password</label>
                <div class="input-group-auth">
                    <i class="bi bi-lock input-icon"></i>
                    <input type="password"
                           id="password"
                           name="password"
                           class="form-control-auth"
                           placeholder="Min. 8 characters"
                           autocomplete="new-password"
                           oninput="updateStrength(this.value)"
                           required>
                    <button type="button"
                            class="toggle-password"
                            onclick="togglePassword('password', this)"
                            aria-label="Toggle password visibility">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
                <!-- Password strength indicator -->
                <div class="strength-bar-wrap">
                    <div class="strength-bar" id="strengthBar"></div>
                </div>
                <span class="strength-label" id="strengthLabel">Enter a password</span>
            </div>

            <!-- Confirm Password -->
            <div class="field-group">
                <label for="confirmPassword" class="form-label">Confirm Password</label>
                <div class="input-group-auth">
                    <i class="bi bi-lock-fill input-icon"></i>
                    <input type="password"
                           id="confirmPassword"
                           name="confirmPassword"
                           class="form-control-auth"
                           placeholder="Re-enter your password"
                           autocomplete="new-password"
                           required>
                    <button type="button"
                            class="toggle-password"
                            onclick="togglePassword('confirmPassword', this)"
                            aria-label="Toggle confirm password visibility">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
            </div>

            <!-- Submit -->
            <button type="submit" id="registerBtn" class="btn-submit">
                <i class="bi bi-person-plus me-1"></i> Create Account
            </button>

            <p class="terms-text">
                By creating an account you agree to the
                <a href="#" style="color:#a78bfa;">Terms of Service</a> and
                <a href="#" style="color:#a78bfa;">Privacy Policy</a>.
            </p>

        </form>

        <div class="auth-footer" style="margin-top:1rem;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login">Sign in</a>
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

    // Password strength indicator
    function updateStrength(value) {
        const bar   = document.getElementById('strengthBar');
        const label = document.getElementById('strengthLabel');
        let score   = 0;
        if (value.length >= 8)               score++;
        if (/[A-Z]/.test(value))             score++;
        if (/[0-9]/.test(value))             score++;
        if (/[^a-zA-Z0-9]/.test(value))      score++;

        const levels = [
            { pct: '0%',   bg: 'transparent',               text: 'Enter a password' },
            { pct: '25%',  bg: '#ef4444',                   text: 'Weak' },
            { pct: '55%',  bg: '#f97316',                   text: 'Fair' },
            { pct: '78%',  bg: '#eab308',                   text: 'Good' },
            { pct: '100%', bg: '#22c55e',                   text: 'Strong' },
        ];

        const l = levels[score] || levels[0];
        bar.style.width      = value.length ? l.pct  : '0%';
        bar.style.background = l.bg;
        label.textContent    = value.length ? l.text : 'Enter a password';
    }

    // Client-side match validation
    document.getElementById('registerForm').addEventListener('submit', function (e) {
        const pwd     = document.getElementById('password').value;
        const confirm = document.getElementById('confirmPassword').value;

        if (pwd !== confirm) {
            e.preventDefault();
            document.getElementById('confirmPassword').classList.add('is-invalid');
            // Show inline error
            let errDiv = document.querySelector('.alert-auth.error');
            if (!errDiv) {
                errDiv = document.createElement('div');
                errDiv.className = 'alert-auth error';
                errDiv.innerHTML = '<i class="bi bi-exclamation-circle-fill"></i><span>Passwords do not match.</span>';
                document.getElementById('registerForm').prepend(errDiv);
            } else {
                errDiv.querySelector('span').textContent = 'Passwords do not match.';
            }
            return;
        }

        // Prevent double-submit
        const btn = document.getElementById('registerBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status"></span>Creating account...';
    });
</script>

</body>
</html>
