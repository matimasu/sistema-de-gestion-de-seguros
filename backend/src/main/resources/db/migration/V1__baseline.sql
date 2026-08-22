-- Baseline generado a partir del modelo JPA/Hibernate real (ver plan de Fase 1 - Seguridad y
-- robustez). Con `spring.flyway.baseline-on-migrate=true` y `baseline-version=1`, una base ya
-- existente (creada antes con ddl-auto=update) se marca como "ya aplicada hasta V1" sin volver a
-- ejecutar este script; una base nueva y vacia si lo ejecuta, creando el esquema completo.

    create table administrador (
        id bigint not null,
        primary key (id)
    ) engine=InnoDB;

    create table archivo_adjunto (
        validado bit not null,
        entidad_id bigint,
        fecha_subida datetime(6) not null,
        id bigint not null auto_increment,
        subido_por_id bigint,
        validado_por_id bigint,
        ruta_almacenamiento varchar(500),
        nombre_original varchar(255),
        datos_extraidos_json TEXT,
        tipo_entidad enum ('FORMULARIO','POLIZA'),
        primary key (id)
    ) engine=InnoDB;

    create table cliente (
        id bigint not null,
        tipo_cliente enum ('EMPRESA','PERSONA') not null,
        primary key (id)
    ) engine=InnoDB;

    create table cliente_empresa (
        es_colegio bit not null,
        id bigint not null,
        cuit varchar(20),
        razon_social varchar(150),
        primary key (id)
    ) engine=InnoDB;

    create table cliente_persona (
        fecha_nacimiento date,
        id bigint not null,
        dni varchar(20),
        apellido varchar(100),
        nombre varchar(100),
        primary key (id)
    ) engine=InnoDB;

    create table empleado (
        id bigint not null,
        legajo varchar(50),
        primary key (id)
    ) engine=InnoDB;

    create table formulario (
        fecha_siniestro date,
        hora_siniestro time(6),
        cliente_id bigint not null,
        fecha_envio datetime(6) not null,
        fecha_lectura datetime(6),
        id bigint not null auto_increment,
        leido_por_id bigint,
        poliza_id bigint,
        localidad varchar(100),
        provincia varchar(100),
        direccion varchar(255),
        detalle_hecho TEXT,
        estado_lectura enum ('EN_REVISION','LEIDO','NO_LEIDO') not null,
        tipo_formulario enum ('AUTOMOTORES','CRISTALES','INCENDIO','RESPONSABILIDAD_CIVIL','SALIDA_DIDACTICA') not null,
        primary key (id)
    ) engine=InnoDB;

    create table formulario_automotores (
        acta_policial bit,
        cantidad_terceros integer,
        destruccion_total_posible bit,
        tiene_datos_tercero bit not null,
        titular_conducia bit,
        titular_denuncia bit,
        vehiculo_circula bit,
        id bigint not null,
        terc_vehiculo_anio varchar(10),
        terc_sexo varchar(15),
        documento_titular_poliza varchar(20),
        patente varchar(20),
        terc_codigo_postal varchar(20),
        terc_vehiculo_patente varchar(20),
        estado_calzada varchar(30),
        estado_tiempo varchar(30),
        magnitud_dano varchar(30),
        terc_numero_documento varchar(30),
        terc_tipo_documento varchar(30),
        tipo_calzada varchar(30),
        telefono_contacto varchar(40),
        terc_telefono varchar(40),
        causa_siniestro varchar(50),
        estado_senalizacion varchar(50),
        numero_acta varchar(50),
        terc_tipo varchar(50),
        terc_vehiculo_tipo varchar(50),
        tipo_documento varchar(50),
        tipo_lugar varchar(50),
        tipo_senalizacion varchar(50),
        tipo_siniestro varchar(50),
        comisaria varchar(100),
        secretaria varchar(100),
        terc_localidad varchar(100),
        terc_nro_chasis_motor varchar(100),
        terc_provincia varchar(100),
        terc_uso_vehiculo varchar(100),
        terc_vehiculo_marca varchar(100),
        contacto varchar(150),
        nombre_titular_poliza varchar(150),
        terc_apellido_nombre varchar(150),
        terc_compania_seguro varchar(150),
        terc_correo varchar(150),
        partes_afectadas varchar(255),
        detalle_danos TEXT,
        terc_descripcion_danos TEXT,
        primary key (id)
    ) engine=InnoDB;

    create table formulario_cristales (
        id bigint not null,
        repuesto_por varchar(50),
        causa_siniestro varchar(100),
        primary key (id)
    ) engine=InnoDB;

    create table formulario_incendio (
        id bigint not null,
        causa_siniestro varchar(100),
        primary key (id)
    ) engine=InnoDB;

    create table formulario_resp_civil (
        fecha_accidente date,
        fecha_nacimiento_alumno date,
        id bigint not null,
        dni_alumno varchar(20),
        causa_siniestro varchar(50),
        grado_anio varchar(50),
        nombre_alumno varchar(150),
        causa_accidente varchar(255),
        lugar_accidente varchar(255),
        consecuencias_accidente TEXT,
        primary key (id)
    ) engine=InnoDB;

    create table formulario_salida_didactica (
        cantidad_alumnos integer,
        cantidad_docentes integer,
        hora_fin time(6),
        hora_inicio time(6),
        id bigint not null,
        responsable_nombre_cargo varchar(150),
        nombre_lugar varchar(255),
        observaciones TEXT,
        primary key (id)
    ) engine=InnoDB;

    create table poliza (
        fecha_fin date,
        fecha_inicio date,
        vigente bit not null,
        cliente_id bigint not null,
        id bigint not null auto_increment,
        patente varchar(20),
        titular_dni varchar(20),
        numero_poliza varchar(50) not null,
        titular_nombre varchar(150),
        ruta_archivo_pdf varchar(500),
        tipo_poliza enum ('AUTOMOTORES','CRISTALES','INCENDIO','RESPONSABILIDAD_CIVIL') not null,
        primary key (id)
    ) engine=InnoDB;

    create table usuario (
        activo bit not null,
        fecha_alta datetime(6) not null,
        id bigint not null auto_increment,
        telefono varchar(40),
        email varchar(150) not null,
        password_hash varchar(255) not null,
        rol enum ('ADMINISTRADOR','CLIENTE','EMPLEADO') not null,
        primary key (id)
    ) engine=InnoDB;

    alter table cliente_empresa
       add constraint UKt430dyt8yj1o7svgulj16oyq unique (cuit);

    alter table cliente_persona
       add constraint UKdf4o608of59q9ofiubfjstp12 unique (dni);

    alter table poliza
       add constraint UK58fnigorpj3vyqrc149567swb unique (numero_poliza);

    alter table usuario
       add constraint UK5171l57faosmj8myawaucatdw unique (email);

    alter table administrador
       add constraint FK2pojw9weqmkc0476cs86vyyrb
       foreign key (id)
       references usuario (id);

    alter table archivo_adjunto
       add constraint FKxfwu24fgm0mnandrw55wtg6s
       foreign key (subido_por_id)
       references usuario (id);

    alter table archivo_adjunto
       add constraint FK27mn1dyc034ol5n7gstlkbe3w
       foreign key (validado_por_id)
       references usuario (id);

    alter table cliente
       add constraint FKsitxst8o302fspskxfjatuyrl
       foreign key (id)
       references usuario (id);

    alter table cliente_empresa
       add constraint FK9d8g2xlmquflb2pavexplbtch
       foreign key (id)
       references cliente (id);

    alter table cliente_persona
       add constraint FK396reqgy4qkhkpd7wefyirkjm
       foreign key (id)
       references cliente (id);

    alter table empleado
       add constraint FK21ddfrduanruae8nw4y1gbfw
       foreign key (id)
       references usuario (id);

    alter table formulario
       add constraint FK2i1av4saq5ch3wx81omv22cjk
       foreign key (cliente_id)
       references cliente (id);

    alter table formulario
       add constraint FKsar0wscpaytuofio2abtnak3o
       foreign key (leido_por_id)
       references usuario (id);

    alter table formulario
       add constraint FKjkli2jy9ut8veh264cxp4mi82
       foreign key (poliza_id)
       references poliza (id);

    alter table formulario_automotores
       add constraint FKnfow8kj3ra93tchpk34ywrcsa
       foreign key (id)
       references formulario (id);

    alter table formulario_cristales
       add constraint FK9ep5t47xbk1b1mg986ia2fw25
       foreign key (id)
       references formulario (id);

    alter table formulario_incendio
       add constraint FKnc8kyamrq45g8p2d6lqdhkorj
       foreign key (id)
       references formulario (id);

    alter table formulario_resp_civil
       add constraint FKt0kaxhpiiecfq4t7g2ywwe04l
       foreign key (id)
       references formulario (id);

    alter table formulario_salida_didactica
       add constraint FKsnc1sqqae5ajogxwvnis4ia5b
       foreign key (id)
       references formulario (id);

    alter table poliza
       add constraint FKd75jfgvv0488xpmc3mka4nxu5
       foreign key (cliente_id)
       references cliente (id);
