export class ApiError extends Error {
  constructor(status) {
    super(`HTTP ${status}`);
    this.name = "ApiError";
    this.status = status;
  }
}

export async function request(
  path,
  { method = "GET", token, body, signal } = {}
) {
  if (
    !path.startsWith("/api/v1/") &&
    path !== "/actuator/health"
  ) {
    throw new Error("Endpoint nao permitido.");
  }

  const url = new URL(path, window.location.origin);

  if (url.origin !== window.location.origin) {
    throw new Error("Origem nao permitida.");
  }

  const headers = {
    Accept: "application/json"
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(url, {
    method,
    headers,
    body: body === undefined
      ? undefined
      : JSON.stringify(body),
    cache: "no-store",
    credentials: "omit",
    redirect: "error",
    signal
  });

  if (!response.ok) {
    throw new ApiError(response.status);
  }

  return response.status === 204
    ? null
    : response.json();
}

export async function authenticate(username, password) {
  const data = await request("/api/v1/auth/login", {
    method: "POST",
    body: { username, password }
  });

  if (
    typeof data.accessToken !== "string" ||
    !data.accessToken ||
    !Number.isFinite(data.expiresIn) ||
    data.expiresIn <= 0 ||
    data.expiresIn > 3600
  ) {
    throw new Error("Resposta de login invalida.");
  }

  return data;
}

// Usado exclusivamente para apresentacao visual.
// A autorizacao real pertence ao Spring Security.
export function readDisplayIdentity(token) {
  try {
    const part = token.split(".")[1];
    if (!part) return {};

    const base64 = part
      .replace(/-/g, "+")
      .replace(/_/g, "/");

    const bytes = Uint8Array.from(
      atob(base64.padEnd(
        Math.ceil(base64.length / 4) * 4, "="
      )),
      char => char.charCodeAt(0)
    );

    const claims = JSON.parse(
      new TextDecoder().decode(bytes)
    );

    return {
      username: typeof claims.sub === "string"
        ? claims.sub
        : "Usuario",
      roles: Array.isArray(claims.roles)
        ? claims.roles
        : []
    };
  } catch {
    return {};
  }
}

export function asList(data) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  throw new Error("Formato de catalogo inesperado.");
}
