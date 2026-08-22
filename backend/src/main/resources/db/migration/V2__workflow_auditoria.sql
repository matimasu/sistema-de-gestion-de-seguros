-- Fase 2: workflow operativo del siniestro, historial y auditoria (secciones 5, 8 y 9 del informe).
-- Columnas/tablas nuevas obtenidas del propio DDL que genera Hibernate a partir de las entidades
-- (mismo metodo que V1), agregando DEFAULT 'NUEVO' en estado_operativo porque la tabla formulario
-- ya puede tener filas existentes cuando esta migracion corre de verdad.

alter table formulario
    add column estado_operativo enum ('DOCUMENTACION_SOLICITADA','ENVIADO_A_COMPANIA','EN_ANALISIS','NUEVO','RECHAZADO','RESUELTO') not null default 'NUEVO';

alter table formulario
    add column responsable_id bigint;

alter table formulario
    add column fecha_ultimo_cambio_estado datetime(6);

alter table formulario
    add column motivo_cierre TEXT;

alter table formulario
    add constraint FK4a963hariwgmcacy8os8fwvwu
    foreign key (responsable_id)
    references usuario (id);

create table historial_formulario (
    fecha datetime(6) not null,
    formulario_id bigint not null,
    id bigint not null auto_increment,
    usuario_id bigint,
    descripcion varchar(500) not null,
    primary key (id)
) engine=InnoDB;

alter table historial_formulario
    add constraint FK48ly4qtem4y6u5rqtqvq4sway
    foreign key (formulario_id)
    references formulario (id);

alter table historial_formulario
    add constraint FKdaae7apyv0unql31rx0k7w71w
    foreign key (usuario_id)
    references usuario (id);

create table auditoria (
    entidad_id bigint,
    fecha datetime(6) not null,
    id bigint not null auto_increment,
    usuario_id bigint,
    entidad varchar(40) not null,
    ip varchar(45),
    accion varchar(60) not null,
    descripcion TEXT,
    primary key (id)
) engine=InnoDB;

alter table auditoria
    add constraint FK4ckabg4x8ns3xh5i1l6eam139
    foreign key (usuario_id)
    references usuario (id);
