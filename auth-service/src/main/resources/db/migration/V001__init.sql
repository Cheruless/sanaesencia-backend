create schema if not exists auth;

create table auth.paciente (
    id uuid primary key default gen_random_uuid(),
    run_numero bigint not null,
    run_dv varchar(1) not null check (run_dv ~ '^[0-9Kk]$'),
    primer_nombre text not null,
    segundo_nombre text,
    apellido_paterno text not null,
    apellido_materno text not null,
    email text not null unique,
    telefono text not null,
    fecha_nacimiento date,
    direccion text,
    foto_url text,
    password_hash text not null,
    activo boolean not null default true,
    creado_en timestamptz not null default now(),
    actualizado_en timestamptz not null default now(),
    constraint paciente_run_unico unique (run_numero, run_dv)
);

create table auth.refresh_token (
    id bigint generated always as identity primary key,
    paciente_id uuid not null references auth.paciente(id) on delete cascade,
    token_hash text not null unique,
    creado_en timestamptz not null default now(),
    expira_en timestamptz not null,
    revocado boolean not null default false
);

create index refresh_token_paciente_idx on auth.refresh_token (paciente_id);
