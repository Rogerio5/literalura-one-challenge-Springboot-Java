import React, {
  useState,
  useEffect,
  useCallback
} from "react";

import { createRoot } from "react-dom/client";

import {
  request,
  authenticate,
  readDisplayIdentity,
  asList
} from "./api.js";

import "./styles.css";

function Login({ onLogin }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function submit(event) {
    event.preventDefault();
    if (busy) return;

    setBusy(true);
    setError("");

    try {
      const local = [
        "localhost", "127.0.0.1", "[::1]"
      ].includes(window.location.hostname);

      if (
        window.location.protocol !== "https:" &&
        !local
      ) {
        throw new Error("HTTPS obrigatorio.");
      }

      const auth = await authenticate(
        username.trim(),
        password
      );

      setPassword("");
      onLogin(auth);

    } catch (err) {
      setError(
        err.status === 401
          ? "Usuario ou senha invalidos."
          : "Nao foi possivel acessar a API."
      );
    } finally {
      setPassword("");
      setBusy(false);
    }
  }

  return (
    <main className="login-screen">
      <section className="login-card">
        <div className="brand">LiterAlura</div>
        <p className="muted">
          Enterprise Library Platform
        </p>
        <div className="version">Versao 3.2</div>

        <h1>Acessar plataforma</h1>
        <p className="muted">
          Autenticacao segura com JWT
        </p>

        <form onSubmit={submit}>
          <label htmlFor="user">Usuario</label>
          <input
            id="user"
            value={username}
            autoComplete="username"
            maxLength={100}
            required
            onChange={e => setUsername(e.target.value)}
          />

          <label htmlFor="pass">Senha</label>
          <input
            id="pass"
            type="password"
            value={password}
            autoComplete="current-password"
            maxLength={72}
            required
            onChange={e => setPassword(e.target.value)}
          />

          {error && (
            <div role="alert" className="error">
              {error}
            </div>
          )}

          <button className="primary" disabled={busy}>
            {busy ? "Autenticando..." : "Entrar"}
          </button>
        </form>
      </section>
    </main>
  );
}

function Catalog({ title, rows, type }) {
  const [search, setSearch] = useState("");

  const filtered = rows.filter(row =>
    JSON.stringify(row)
      .toLocaleLowerCase()
      .includes(search.toLocaleLowerCase())
  );

  return (
    <section className="panel">
      <div className="panel-header">
        <h2>{title}</h2>
        <input
          aria-label={`Pesquisar ${title}`}
          placeholder="Pesquisar..."
          value={search}
          onChange={e => setSearch(e.target.value)}
        />
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            {type === "books" ? (
              <tr>
                <th>ID</th>
                <th>Titulo</th>
                <th>Autor</th>
                <th>Ano</th>
              </tr>
            ) : (
              <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Nascimento</th>
                <th>Falecimento</th>
              </tr>
            )}
          </thead>

          <tbody>
            {filtered.map((row, index) => (
              <tr key={row.id ?? index}>
                <td>{row.id ?? "-"}</td>

                {type === "books" ? (
                  <>
                    <td>{row.titulo ?? "-"}</td>
                    <td>
                      {row.autor?.nome ??
                        row.nomeAutor ??
                        row.autorNome ??
                        row.autorId ??
                        "-"}
                    </td>
                    <td>{row.anoPublicacao ?? "-"}</td>
                  </>
                ) : (
                  <>
                    <td>{row.nome ?? "-"}</td>
                    <td>{row.anoNascimento ?? "-"}</td>
                    <td>{row.anoFalecimento ?? "-"}</td>
                  </>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {filtered.length === 0 && (
        <p className="empty">
          Nenhum registro encontrado.
        </p>
      )}

      <p className="muted">
        {filtered.length} registro(s)
      </p>
    </section>
  );
}

function Dashboard({ session, onLogout }) {
  const [page, setPage] = useState("Dashboard");
  const [books, setBooks] = useState([]);
  const [authors, setAuthors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [health, setHealth] = useState("Verificando");
  const [revision, setRevision] = useState(0);

  const identity = readDisplayIdentity(session.token);

  const isAdmin =
    identity.roles?.includes("ROLE_ADMIN");

  useEffect(() => {
    const controller = new AbortController();

    async function load() {
      setLoading(true);
      setError("");

      try {
        const options = {
          token: session.token,
          signal: controller.signal
        };

        const [bookData, authorData] = await Promise.all([
          request("/api/v1/livros", options),
          request("/api/v1/autores", options)
        ]);

        if (controller.signal.aborted) return;

        setBooks(asList(bookData));
        setAuthors(asList(authorData));

      } catch (err) {
        if (controller.signal.aborted) return;

        if (err.status === 401) {
          onLogout();
          return;
        }

        setBooks([]);
        setAuthors([]);
        setError(
          "Nao foi possivel carregar os catalogos."
        );

      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }

      try {
        const data = await request(
          "/actuator/health",
          { signal: controller.signal }
        );

        if (!controller.signal.aborted) {
          setHealth(
            data.status === "UP"
              ? "Online"
              : "Indisponivel"
          );
        }

      } catch {
        if (!controller.signal.aborted) {
          setHealth("Indisponivel");
        }
      }
    }

    load();

    return () => controller.abort();

  }, [session.token, onLogout, revision]);

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">LiterAlura</div>
        <small>ENTERPRISE V3.2</small>

        <nav>
          {["Dashboard", "Livros", "Autores"]
            .map(item => (
              <button
                key={item}
                className={page === item ? "active" : ""}
                onClick={() => setPage(item)}
              >
                {item}
              </button>
            ))}

          {isAdmin && (
            <a
              href="/docs-console.html"
              target="_blank"
              rel="noopener noreferrer"
            >
              Documentacao
            </a>
          )}

          <button onClick={onLogout}>Sair</button>
        </nav>

        <div className="sidebar-footer">
          Spring Boot | REST API v1
        </div>
      </aside>

      <main className="workspace">
        <header className="topbar">
          <div>
            <h1>{page}</h1>
            <p className="muted">
              Plataforma de gestao de biblioteca
            </p>
          </div>

          <div className="identity">
            <strong>{identity.username ?? "Usuario"}</strong>
            <span className="badge">
              {isAdmin ? "ADMIN" : "USER"}
            </span>
          </div>
        </header>

        <div className="toolbar">
          <button
            className="secondary"
            disabled={loading}
            onClick={() => setRevision(v => v + 1)}
          >
            Atualizar dados
          </button>
        </div>

        {error && (
          <div role="alert" className="error">
            {error}
          </div>
        )}

        {loading ? (
          <section className="panel">
            Carregando catalogos...
          </section>
        ) : (
          <>
            {page === "Dashboard" && (
              <div className="metrics">
                <article className="metric">
                  <span>Livros</span>
                  <strong>{error ? "-" : books.length}</strong>
                </article>

                <article className="metric">
                  <span>Autores</span>
                  <strong>{error ? "-" : authors.length}</strong>
                </article>

                <article className="metric">
                  <span>API Spring Boot</span>
                  <strong className={
                    health === "Online"
                      ? "success"
                      : "muted"
                  }>
                    {health}
                  </strong>
                </article>
              </div>
            )}

            {!error && page !== "Autores" && (
              <Catalog
                title="Catalogo de livros"
                rows={books}
                type="books"
              />
            )}

            {!error && page === "Autores" && (
              <Catalog
                title="Catalogo de autores"
                rows={authors}
                type="authors"
              />
            )}
          </>
        )}
      </main>
    </div>
  );
}

function App() {
  const [session, setSession] = useState(null);

  const logout = useCallback(() => {
    setSession(null);
  }, []);

  function login(auth) {
    setSession({
      token: auth.accessToken,
      expiresAt: Date.now() + auth.expiresIn * 1000
    });
  }

  useEffect(() => {
    if (!session) return;

    const timer = window.setTimeout(
      logout,
      Math.max(0, session.expiresAt - Date.now())
    );

    return () => window.clearTimeout(timer);

  }, [session, logout]);

  return session
    ? <Dashboard session={session} onLogout={logout} />
    : <Login onLogin={login} />;
}

createRoot(
  document.getElementById("root")
).render(<App />);
