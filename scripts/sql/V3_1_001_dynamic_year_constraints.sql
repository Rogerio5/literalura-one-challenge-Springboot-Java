BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

LOCK TABLE public.autor, public.livro
IN ACCESS EXCLUSIVE MODE;

CREATE TEMP TABLE migration_counts_before
ON COMMIT DROP AS
SELECT
    (SELECT COUNT(*) FROM public.autor) AS autores,
    (SELECT COUNT(*) FROM public.livro) AS livros;

DO $$
DECLARE
    legacy_count integer;
BEGIN

    SELECT COUNT(*)
    INTO legacy_count
    FROM pg_constraint c
    WHERE c.contype = 'c'
      AND (
          (
              c.conrelid = 'public.autor'::regclass
              AND c.conname IN (
                  'autor_ano_nascimento_check',
                  'autor_ano_falecimento_check'
              )
          )
          OR
          (
              c.conrelid = 'public.livro'::regclass
              AND c.conname = 'livro_ano_publicacao_check'
          )
      )
      AND pg_get_constraintdef(c.oid) LIKE '%2025%';

    IF legacy_count <> 3 THEN
        RAISE EXCEPTION
            'Expected 3 legacy constraints, found %',
            legacy_count;
    END IF;

END $$;

ALTER TABLE public.autor
    DROP CONSTRAINT autor_ano_nascimento_check,
    DROP CONSTRAINT autor_ano_falecimento_check;

ALTER TABLE public.livro
    DROP CONSTRAINT livro_ano_publicacao_check;

ALTER TABLE public.autor
    ADD CONSTRAINT autor_ano_nascimento_check
    CHECK (
        ano_nascimento >= 1000
        AND ano_nascimento <=
            EXTRACT(YEAR FROM CURRENT_DATE)::integer
    ),
    ADD CONSTRAINT autor_ano_falecimento_check
    CHECK (
        ano_falecimento >= 1000
        AND ano_falecimento <=
            EXTRACT(YEAR FROM CURRENT_DATE)::integer
    );

ALTER TABLE public.livro
    ADD CONSTRAINT livro_ano_publicacao_check
    CHECK (
        ano_publicacao >= 1000
        AND ano_publicacao <=
            EXTRACT(YEAR FROM CURRENT_DATE)::integer
    );

DO $$
DECLARE
    autores_before bigint;
    livros_before bigint;
    legacy_remaining integer;
BEGIN

    SELECT autores, livros
    INTO autores_before, livros_before
    FROM migration_counts_before;

    IF autores_before <>
        (SELECT COUNT(*) FROM public.autor) THEN
        RAISE EXCEPTION 'Author count changed';
    END IF;

    IF livros_before <>
        (SELECT COUNT(*) FROM public.livro) THEN
        RAISE EXCEPTION 'Book count changed';
    END IF;

    SELECT COUNT(*)
    INTO legacy_remaining
    FROM pg_constraint
    WHERE conrelid IN (
        'public.autor'::regclass,
        'public.livro'::regclass
    )
      AND contype = 'c'
      AND pg_get_constraintdef(oid) LIKE '%2025%';

    IF legacy_remaining <> 0 THEN
        RAISE EXCEPTION 'Legacy constraints remain';
    END IF;

END $$;

SELECT
    conrelid::regclass AS tabela,
    conname AS constraint_name,
    pg_get_constraintdef(oid) AS definition
FROM pg_constraint
WHERE conrelid IN (
    'public.autor'::regclass,
    'public.livro'::regclass
)
AND contype = 'c'
ORDER BY tabela, constraint_name;

COMMIT;