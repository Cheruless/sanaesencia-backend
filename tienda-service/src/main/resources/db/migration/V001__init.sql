create schema if not exists tienda;

create table tienda.producto (
    id uuid primary key default gen_random_uuid(),
    nombre text not null,
    descripcion text not null,
    precio numeric(10,0) not null check (precio >= 0),
    categoria_especialidad text not null,
    stock integer not null default 0 check (stock >= 0),
    imagen_url text,
    activo boolean not null default true
);

create table tienda.carrito (
    id uuid primary key default gen_random_uuid(),
    paciente_id uuid not null unique,
    creado_en timestamptz not null default now()
);

create table tienda.carrito_item (
    id uuid primary key default gen_random_uuid(),
    carrito_id uuid not null references tienda.carrito(id) on delete cascade,
    producto_id uuid not null references tienda.producto(id),
    cantidad integer not null check (cantidad > 0),
    precio_unitario numeric(10,0) not null,
    unique (carrito_id, producto_id)
);

create table tienda.orden (
    id uuid primary key default gen_random_uuid(),
    paciente_id uuid not null,
    estado text not null default 'PENDIENTE'
        check (estado in ('PENDIENTE', 'PAGADA', 'FALLIDA', 'ANULADA')),
    total numeric(10,0) not null check (total >= 0),
    pasarela text,
    pasarela_ref text,
    creado_en timestamptz not null default now(),
    pagada_en timestamptz
);

create table tienda.orden_item (
    orden_id uuid not null references tienda.orden(id) on delete cascade,
    producto_id uuid not null,
    producto_nombre text not null,
    cantidad integer not null,
    precio_unitario numeric(10,0) not null,
    primary key (orden_id, producto_id)
);

create index orden_paciente_idx on tienda.orden (paciente_id, creado_en desc);
