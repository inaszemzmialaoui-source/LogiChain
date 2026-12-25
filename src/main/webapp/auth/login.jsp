<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion | LogiChain</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="icon" type="image/jpeg" href="${pageContext.request.contextPath}/resources/images/favicon.jpg?v=2">
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        :root {
            --green-dark: #0F5C4A;
            --green-darker: #0A4538;
            --green: #1D9E75;
            --green-light: #E3F4EE;
            --blue-dark: #0A2540;
            --black: #0B0F14;
            --bg: #F4F7F6;
            --line: #E2E8F0;
            --muted: #718096;
        }

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            min-height: 100vh;
            font-family: 'Inter', sans-serif;
            color: var(--black);
            background: var(--bg);
        }

        .login-page {
            display: grid;
            grid-template-columns: 1.05fr .95fr;
            min-height: 100vh;
        }

        /* LEFT SIDE */

        .login-visual {
            position: relative;
            overflow: hidden;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            padding: 55px 65px;
            color: white;
            background:
                    radial-gradient(circle at 85% 15%, rgba(29,158,117,.28), transparent 35%),
                    linear-gradient(145deg, var(--blue-dark), var(--green-darker) 65%, var(--green-dark));
        }

        .login-visual::before,
        .login-visual::after {
            content: "";
            position: absolute;
            border: 1px solid rgba(255,255,255,.10);
            border-radius: 50%;
            pointer-events: none;
        }

        .login-visual::before {
            width: 500px;
            height: 500px;
            right: -180px;
            top: 80px;
        }

        .login-visual::after {
            width: 340px;
            height: 340px;
            right: -100px;
            top: 160px;
        }

        .brand {
            position: relative;
            z-index: 1;
            display: flex;
            align-items: center;
            gap: 13px;
            font-size: 24px;
            font-weight: 800;
            letter-spacing: -.8px;
        }

        .brand-icon {
            width: 47px;
            height: 47px;
            display: grid;
            place-items: center;
            background: rgba(255,255,255,.12);
            border: 1px solid rgba(255,255,255,.2);
            border-radius: 14px;
            font-size: 23px;
        }

        .brand-info small {
            display: block;
            margin-top: 3px;
            color: #B7DCD0;
            font-size: 9px;
            letter-spacing: 2px;
            font-weight: 600;
        }

        .visual-content {
            position: relative;
            z-index: 1;
            max-width: 530px;
            margin: 60px 0;
        }

        .eyebrow {
            display: inline-flex;
            align-items: center;
            gap: 9px;
            color: #8FE0C2;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 2px;
            text-transform: uppercase;
        }

        .eyebrow::before {
            content: "";
            width: 25px;
            height: 2px;
            background: var(--green);
        }

        .visual-content h1 {
            margin: 22px 0 18px;
            font-size: clamp(32px, 4vw, 49px);
            line-height: 1.2;
            letter-spacing: -1.8px;
        }

        .visual-content h1 span {
            color: #72D4B1;
        }

        .visual-content p {
            max-width: 450px;
            color: #C6D9D4;
            font-size: 14px;
            line-height: 1.9;
        }

        .visual-features {
            display: grid;
            gap: 17px;
            margin-top: 38px;
        }

        .visual-feature {
            display: flex;
            align-items: center;
            gap: 14px;
            color: #E4F1EC;
            font-size: 13px;
        }

        .visual-feature i {
            width: 37px;
            height: 37px;
            display: grid;
            place-items: center;
            color: #8FE0C2;
            background: rgba(255,255,255,.09);
            border: 1px solid rgba(255,255,255,.08);
            border-radius: 11px;
            font-size: 17px;
        }

        .visual-footer {
            position: relative;
            z-index: 1;
            color: #A8C5BA;
            font-size: 11px;
        }

        /* RIGHT SIDE */

        .login-form-side {
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 45px 30px;
            background: var(--bg);
        }

        .login-card {
            width: 100%;
            max-width: 425px;
        }

        .mobile-brand {
            display: none;
        }

        .form-heading {
            margin-bottom: 34px;
        }

        .form-heading .welcome {
            color: var(--green-dark);
            font-size: 11px;
            font-weight: 800;
            letter-spacing: 1.8px;
            text-transform: uppercase;
        }

        .form-heading h2 {
            margin: 13px 0 10px;
            color: var(--blue-dark);
            font-size: 32px;
            font-weight: 800;
            letter-spacing: -1.2px;
        }

        .form-heading p {
            margin: 0;
            color: var(--muted);
            font-size: 13px;
            line-height: 1.8;
        }

        .erreur {
            display: flex;
            align-items: center;
            gap: 11px;
            margin-bottom: 22px;
            padding: 14px 15px;
            color: #B42318;
            background: #FEF2F2;
            border: 1px solid #FECACA;
            border-radius: 11px;
            font-size: 12px;
        }

        .form-group {
            margin-bottom: 23px;
        }

        .form-group label {
            display: block;
            margin-bottom: 10px;
            color: var(--blue-dark);
            font-size: 12px;
            font-weight: 700;
        }

        .input-wrapper {
            position: relative;
        }

        .input-wrapper > i {
            position: absolute;
            top: 50%;
            left: 16px;
            transform: translateY(-50%);
            color: #94A3B8;
            font-size: 17px;
        }

        .input-wrapper input {
            width: 100%;
            height: 53px;
            padding: 0 47px;
            color: var(--black);
            background: white;
            border: 1px solid var(--line);
            border-radius: 11px;
            outline: none;
            font-family: inherit;
            font-size: 13px;
            transition: .2s;
        }

        .input-wrapper input:focus {
            border-color: var(--green);
            box-shadow: 0 0 0 4px rgba(29,158,117,.10);
        }

        .input-wrapper input::placeholder {
            color: #AAB5C1;
        }

        .password-toggle {
            position: absolute;
            top: 50%;
            right: 14px;
            transform: translateY(-50%);
            padding: 6px;
            color: #94A3B8;
            background: transparent;
            border: 0;
            cursor: pointer;
            font-size: 16px;
        }

        .password-toggle:hover {
            color: var(--green-dark);
        }

        .submit-button {
            width: 100%;
            height: 53px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 11px;
            margin-top: 10px;
            color: white;
            background: linear-gradient(110deg, var(--green-darker), var(--green));
            border: 0;
            border-radius: 11px;
            font-family: inherit;
            font-size: 13px;
            font-weight: 700;
            cursor: pointer;
            box-shadow: 0 8px 18px rgba(15,92,74,.17);
            transition: .2s;
        }

        .submit-button:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 22px rgba(15,92,74,.23);
        }

        .security-note {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            margin-top: 27px;
            color: #89969B;
            font-size: 11px;
        }

        .security-note i {
            color: var(--green);
        }

        .form-divider {
            height: 1px;
            margin: 28px 0 0;
            background: var(--line);
        }

        /* RESPONSIVE */

        @media(max-width: 850px) {
            .login-page {
                grid-template-columns: 1fr;
            }

            .login-visual {
                display: none;
            }

            .login-form-side {
                min-height: 100vh;
                padding: 35px 24px;
            }

            .mobile-brand {
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 11px;
                margin-bottom: 48px;
                color: var(--green-dark);
                font-size: 24px;
                font-weight: 800;
            }

            .mobile-brand i {
                font-size: 27px;
            }
        }

        @media(max-width: 480px) {
            .login-form-side {
                padding: 28px 21px;
            }

            .form-heading h2 {
                font-size: 28px;
            }

            .form-heading {
                margin-bottom: 28px;
            }
        }
    </style>
</head>

<body>

<div class="login-page">

    <!-- PARTIE GAUCHE -->

    <section class="login-visual">

        <div class="brand">
            <div class="brand-icon">
                <i class="bi bi-box-seam"></i>
            </div>

            <div class="brand-info">
                <span>LogiChain</span>
                <small>LOGISTICS PLATFORM</small>
            </div>
        </div>

        <div class="visual-content">

            <span class="eyebrow">Plateforme de traçabilité</span>

            <h1>
                La logistique maîtrisée,
                <span>de bout en bout.</span>
            </h1>

            <p>
                Centralisez la gestion de vos produits, suivez vos lots
                et gardez une visibilité complète sur chaque étape
                de votre chaîne logistique.
            </p>

            <div class="visual-features">

                <div class="visual-feature">
                    <i class="bi bi-boxes"></i>
                    <span>Gestion centralisée des produits et des lots</span>
                </div>

                <div class="visual-feature">
                    <i class="bi bi-diagram-3"></i>
                    <span>Suivi des étapes et des mouvements</span>
                </div>

                <div class="visual-feature">
                    <i class="bi bi-clock-history"></i>
                    <span>Historique et traçabilité des opérations</span>
                </div>

            </div>
        </div>

        <div class="visual-footer">
            LogiChain © 2026 — Gestion intelligente de la chaîne logistique
        </div>

    </section>

    <!-- PARTIE DROITE -->

    <section class="login-form-side">

        <div class="login-card">

            <div class="mobile-brand">
                <i class="bi bi-box-seam"></i>
                LogiChain
            </div>

            <div class="form-heading">

                <span class="welcome">Bienvenue</span>

                <h2>Connectez-vous</h2>

                <p>
                    Accédez à votre espace de travail en utilisant
                    vos identifiants.
                </p>

            </div>

            <% if (request.getAttribute("erreur") != null) {
                String erreur = String.valueOf(request.getAttribute("erreur"));
                erreur = erreur.replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        .replace("\"", "&quot;")
                        .replace("'", "&#39;");
            %>

            <div class="erreur">
                <i class="bi bi-exclamation-circle"></i>
                <span><%= erreur %></span>
            </div>

            <% } %>

            <form action="${pageContext.request.contextPath}/login" method="post">

                <div class="form-group">

                    <label for="email">Adresse e-mail</label>

                    <div class="input-wrapper">

                        <i class="bi bi-envelope"></i>

                        <input
                                type="email"
                                id="email"
                                name="email"
                                placeholder="exemple@demo.ma"
                                autocomplete="username"
                                required>

                    </div>
                </div>

                <div class="form-group">

                    <label for="motDePasse">Mot de passe</label>

                    <div class="input-wrapper">

                        <i class="bi bi-lock"></i>

                        <input
                                type="password"
                                id="motDePasse"
                                name="motDePasse"
                                placeholder="Saisissez votre mot de passe"
                                autocomplete="current-password"
                                required>

                        <button
                                type="button"
                                class="password-toggle"
                                id="togglePassword"
                                aria-label="Afficher ou masquer le mot de passe">

                            <i class="bi bi-eye"></i>

                        </button>

                    </div>
                </div>

                <button type="submit" class="submit-button">
                    Se connecter
                    <i class="bi bi-arrow-right"></i>
                </button>

            </form>

            <div class="form-divider"></div>

            <div class="security-note">
                <i class="bi bi-shield-lock"></i>
                Connexion sécurisée à votre espace LogiChain
            </div>

        </div>

    </section>

</div>

<script>
    const passwordInput = document.getElementById("motDePasse");
    const togglePassword = document.getElementById("togglePassword");

    togglePassword.addEventListener("click", function () {

        const visible = passwordInput.type === "text";

        passwordInput.type = visible ? "password" : "text";

        togglePassword.innerHTML = visible
            ? '<i class="bi bi-eye"></i>'
            : '<i class="bi bi-eye-slash"></i>';

    });
</script>

</body>
</html>
