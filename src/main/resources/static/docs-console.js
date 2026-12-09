"use strict";

(() => {

    const form = document.getElementById("login-form");
    const loginPanel = document.getElementById("login-panel");
    const sessionPanel = document.getElementById("session-panel");
    const loginButton = document.getElementById("login-button");
    const logoutButton = document.getElementById("logout-button");
    const username = document.getElementById("username");
    const password = document.getElementById("password");
    const status = document.getElementById("status");
    const swagger = document.getElementById("swagger-ui");

    let accessToken = null;
    let expirationTimer = null;
    let swaggerUi = null;
    let expiresAt = 0;

    function setStatus(message) {
        status.textContent = message;
    }

    function logout(message) {

        accessToken = null;
        expiresAt = 0;

        if (expirationTimer !== null) {
            window.clearTimeout(expirationTimer);
            expirationTimer = null;
        }

        if (swaggerUi !== null) {
            swaggerUi.authActions.logout(["bearerAuth"]);
            swaggerUi = null;
        }

        swagger.replaceChildren();
        password.value = "";
        sessionPanel.hidden = true;
        loginPanel.hidden = false;
        loginButton.disabled = false;

        setStatus(message || "Sessao encerrada.");
    }

    logoutButton.addEventListener("click", () => {
        logout("Sessao encerrada.");
    });

    form.addEventListener("submit", async (event) => {

        event.preventDefault();
        loginButton.disabled = true;

        setStatus("Autenticando...");

        try {

            if (
                window.location.protocol !== "https:" &&
                !["localhost", "127.0.0.1", "[::1]"]
                    .includes(window.location.hostname)
            ) {
                throw new Error(
                    "HTTPS obrigatorio fora do ambiente local."
                );
            }

            const response = await fetch("/api/v1/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                cache: "no-store",
                credentials: "omit",
                redirect: "error",
                body: JSON.stringify({
                    username: username.value.trim(),
                    password: password.value
                })
            });

            password.value = "";

            if (!response.ok) {
                throw new Error(
                    "Nao foi possivel autenticar."
                );
            }

            const auth = await response.json();

            if (
                typeof auth.accessToken !== "string" ||
                auth.accessToken.length === 0 ||
                !Number.isFinite(auth.expiresIn) ||
                auth.expiresIn <= 0 ||
                auth.expiresIn > 3600
            ) {
                throw new Error(
                    "Resposta de autenticacao invalida."
                );
            }

            accessToken = auth.accessToken;

            expiresAt = Date.now() + auth.expiresIn * 1000;

            const docs = await fetch("/v3/api-docs/v1", {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + accessToken
                },
                cache: "no-store",
                credentials: "omit",
                redirect: "error"
            });

            if (docs.status === 403) {
                throw new Error(
                    "A documentacao exige perfil ADMIN."
                );
            }

            if (!docs.ok) {
                throw new Error(
                    "Documentacao indisponivel."
                );
            }

            const specification = await docs.json();

            // Restringe a documentacao ao servidor atual.
            specification.servers = [
                { url: window.location.origin }
            ];

            loginPanel.hidden = true;
            sessionPanel.hidden = false;

            swaggerUi = SwaggerUIBundle({
                spec: specification,
                dom_id: "#swagger-ui",
                deepLinking: false,
                persistAuthorization: false,
                validatorUrl: null,

                presets: [
                    SwaggerUIBundle.presets.apis
                ],

                // Nesta fase, documentacao somente leitura.
                supportedSubmitMethods: ["get"],

                requestInterceptor: (request) => {

                    const url = new URL(
                        request.url,
                        window.location.origin
                    );

                    if (
                        url.origin !== window.location.origin
                    ) {
                        throw new Error(
                            "Requisicao externa bloqueada."
                        );
                    }

                    if (
                        !accessToken ||
                        Date.now() >= expiresAt
                    ) {
                        throw new Error(
                            "Sessao expirada."
                        );
                    }

                    if (
                        String(request.method || "GET")
                            .toUpperCase() !== "GET" ||
                        !url.pathname.startsWith("/api/v1/")
                    ) {
                        throw new Error(
                            "Operacao indisponivel neste console."
                        );
                    }

                    request.headers = request.headers || {};

                    request.headers.Authorization =
                        "Bearer " + accessToken;

                    return request;
                },

                responseInterceptor: (response) => {

                    if (response.status === 401) {

                        window.setTimeout(() => {
                            logout("Sessao expirada ou invalida.");
                        }, 0);
                    }

                    return response;
                }
            });

            expirationTimer = window.setTimeout(
                () => logout("Sessao expirada."),
                Math.max(0, expiresAt - Date.now())
            );

            setStatus("Acesso administrativo autorizado.");

        } catch (error) {

            logout(
                error instanceof Error
                    ? error.message
                    : "Falha de autenticacao."
            );

        } finally {

            password.value = "";
            loginButton.disabled = false;
        }
    });

})();
