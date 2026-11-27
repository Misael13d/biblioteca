-- ============================================================
-- SISTEMA BIBLIOTECARIO - Script de Creación + Poblado Completo
-- Contraseña por defecto para TODOS los usuarios: 123456
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================
-- 1. TABLAS
-- ============================================================

CREATE TABLE PERSONAS(
    CODPER      INTEGER         NOT NULL,
    NOMBRE      VARCHAR(60)     NOT NULL,
    AP          VARCHAR(40),
    AM          VARCHAR(40),
    GENERO      VARCHAR(1)      NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    TIPOPER     VARCHAR(1)      NOT NULL,
    FOTO        VARCHAR(40),
    PRIMARY KEY (CODPER)
);

CREATE TABLE USUARIOS (
    LOGIN       VARCHAR(15)     NOT NULL,
    PASSWD      VARCHAR(200)    NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    CODPER      INTEGER         NOT NULL,
    PRIMARY KEY (LOGIN),
    FOREIGN KEY (CODPER) REFERENCES PERSONAS (CODPER)
);

CREATE TABLE DATOS (
    CI          INTEGER         NOT NULL,
    CODPER      INTEGER         NOT NULL,
    PRIMARY KEY (CI),
    FOREIGN KEY (CODPER) REFERENCES PERSONAS (CODPER)
);

CREATE TABLE TELEFONOS(
    CODPER      INTEGER         NOT NULL,
    NUMERO      VARCHAR(20)     NOT NULL,
    PRIMARY KEY (CODPER, NUMERO),
    FOREIGN KEY (CODPER) REFERENCES PERSONAS (CODPER)
);

CREATE TABLE ROLES(
    CODR        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODR)
);

CREATE TABLE ROLUSU(
    CODR        INTEGER         NOT NULL,
    LOGIN       VARCHAR(15)     NOT NULL,
    PRIMARY KEY (CODR, LOGIN),
    FOREIGN KEY (CODR)  REFERENCES ROLES (CODR),
    FOREIGN KEY (LOGIN) REFERENCES USUARIOS (LOGIN)
);

CREATE TABLE MENUS(
    CODM        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODM)
);

CREATE TABLE ROLME(
    CODR        INTEGER         NOT NULL,
    CODM        INTEGER         NOT NULL,
    PRIMARY KEY (CODR, CODM),
    FOREIGN KEY (CODR) REFERENCES ROLES (CODR),
    FOREIGN KEY (CODM) REFERENCES MENUS (CODM)
);

CREATE TABLE PROCESOS(
    CODP        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ENLACE      VARCHAR(60)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODP)
);

CREATE TABLE MEPRO(
    CODM        INTEGER         NOT NULL,
    CODP        INTEGER         NOT NULL,
    PRIMARY KEY (CODM, CODP),
    FOREIGN KEY (CODM) REFERENCES MENUS (CODM),
    FOREIGN KEY (CODP) REFERENCES PROCESOS (CODP)
);

CREATE TABLE AREAS(
    CODA        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODA)
);

CREATE TABLE EDITORIALES(
    CODE        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODE)
);

CREATE TABLE TIPOS(
    CODTIPO     INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    SW          INTEGER         NOT NULL,
    PRIMARY KEY (CODTIPO)
);

CREATE TABLE TEXTOS(
    CODT        INTEGER         NOT NULL,
    TITULO      VARCHAR(150)    NOT NULL,
    RESUMEN     VARCHAR(1000),
    ISBN        VARCHAR(20),
    EDICION     INTEGER,
    FECHAPUB    DATE,
    ESTADO      INTEGER         NOT NULL,
    CODA        INTEGER         NOT NULL,
    CODE        INTEGER         NOT NULL,
    PRIMARY KEY (CODT),
    FOREIGN KEY (CODA) REFERENCES AREAS (CODA),
    FOREIGN KEY (CODE) REFERENCES EDITORIALES (CODE)
);

CREATE TABLE TIPOTEX(
    CODT        INTEGER         NOT NULL,
    CODTIPO     INTEGER         NOT NULL,
    DOCUM       VARCHAR(200),
    PRIMARY KEY (CODT, CODTIPO),
    FOREIGN KEY (CODT)    REFERENCES TEXTOS (CODT),
    FOREIGN KEY (CODTIPO) REFERENCES TIPOS (CODTIPO)
);

CREATE TABLE AUTORES(
    CODA        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(60)     NOT NULL,
    AP          VARCHAR(40),
    AM          VARCHAR(40),
    GENERO      VARCHAR(1),
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODA)
);

CREATE TABLE ESCRIBEN(
    CODA        INTEGER         NOT NULL,
    CODT        INTEGER         NOT NULL,
    PRIMARY KEY (CODA, CODT),
    FOREIGN KEY (CODA) REFERENCES AUTORES (CODA),
    FOREIGN KEY (CODT) REFERENCES TEXTOS (CODT)
);

CREATE TABLE EJEMPLARES(
    CODINV      INTEGER         NOT NULL,
    DISPONIBLE  INTEGER         NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    CODT        INTEGER         NOT NULL,
    PER_RESP    VARCHAR(15)     NOT NULL,
    PER_ANULA   VARCHAR(15),
    PRIMARY KEY (CODINV),
    FOREIGN KEY (CODT)      REFERENCES TEXTOS (CODT),
    FOREIGN KEY (PER_RESP)  REFERENCES USUARIOS (LOGIN),
    FOREIGN KEY (PER_ANULA) REFERENCES USUARIOS (LOGIN)
);

CREATE TABLE MPRESTAMO(
    CODP        INTEGER         NOT NULL,
    FECHA       DATE            NOT NULL,
    FINI        DATE            NOT NULL,
    FFIN        DATE            NOT NULL,
    TIPOPRES    INTEGER         NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    CI          INTEGER         NOT NULL,
    LOGIN       VARCHAR(15)     NOT NULL,
    PRIMARY KEY (CODP),
    FOREIGN KEY (CI)    REFERENCES DATOS (CI),
    FOREIGN KEY (LOGIN) REFERENCES USUARIOS (LOGIN)
);

CREATE TABLE DPRESTAMO(
    CODP        INTEGER         NOT NULL,
    CODINV      INTEGER         NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODP, CODINV),
    FOREIGN KEY (CODP)   REFERENCES MPRESTAMO (CODP),
    FOREIGN KEY (CODINV) REFERENCES EJEMPLARES (CODINV)
);

CREATE TABLE MDEVOL(
    CODD        INTEGER         NOT NULL,
    FECHA       DATE            NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    LOGIN       VARCHAR(15)     NOT NULL,
    CODP        INTEGER         NOT NULL,
    PRIMARY KEY (CODD),
    FOREIGN KEY (LOGIN) REFERENCES USUARIOS (LOGIN),
    FOREIGN KEY (CODP)  REFERENCES MPRESTAMO (CODP)
);

CREATE TABLE DDEVOL(
    CODD        INTEGER         NOT NULL,
    CODINV      INTEGER         NOT NULL,
    PRIMARY KEY (CODD, CODINV),
    FOREIGN KEY (CODD)   REFERENCES MDEVOL (CODD),
    FOREIGN KEY (CODINV) REFERENCES EJEMPLARES (CODINV)
);

-- ============================================================
-- 2. ROLES / MENÚS / PROCESOS
-- ============================================================

INSERT INTO ROLES (CODR, NOMBRE, ESTADO) VALUES
(1, 'Administrador', 1),
(2, 'Bibliotecario', 1),
(3, 'Consulta',      1);

INSERT INTO MENUS (CODM, NOMBRE, ESTADO) VALUES
(1, 'Sistema',   1),
(2, 'Catalogo',  1),
(3, 'Prestamos', 1);

INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES
(1,  'Personal',             '/personal',             1),
(2,  'Areas',                '/areas',                1),
(3,  'Editoriales',          '/editoriales',          1),
(4,  'Tipos',                '/tipos',                1),
(5,  'Autores',              '/autores',              1),
(6,  'Menus',                '/menus',                1),
(9,  'Roles',                '/roles',                1),
(10, 'Textos',               '/textos',               1),
(11, 'Ejemplares',           '/ejemplares',           1),
(12, 'Prestamos',            '/prestamos',            1),
(13, 'Asignar Procesos',     '/asignar-procesos',     1),
(14, 'Asignar Menus',        '/asignar-menus',        1),
(15, 'Asignar Roles',        '/asignar-roles',        1),
(17, 'Devoluciones',         '/devoluciones',         1),
(18, 'Anular Devoluciones',  '/anular-devoluciones',  1);

-- Rol 1 (Admin): los 3 menús
INSERT INTO ROLME (CODR, CODM) VALUES (1, 1), (1, 2), (1, 3);
-- Rol 2 (Bibliotecario): catálogo + préstamos
INSERT INTO ROLME (CODR, CODM) VALUES (2, 2), (2, 3);
-- Rol 3 (Consulta): sin menús

-- MEPRO
INSERT INTO MEPRO (CODM, CODP) VALUES
(1, 1),  (1, 9),  (1, 6),  (1, 13), (1, 14), (1, 15),
(2, 2),  (2, 3),  (2, 4),  (2, 5),  (2, 10), (2, 11),
(3, 12), (3, 17), (3, 18);

-- ============================================================
-- 3. PERSONAS
-- ============================================================
-- ESTADO = 1 activo
-- TIPOPER = 'A' staff con login / 'P' patrón sin login
-- ============================================================

-- --- STAFF (con login) ---
INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER, FOTO) VALUES
(1,  'Juan Pablo',     'Jimenez',   'García',   'M', 1, 'A', 'jpablo.jpg'),      -- COMPLETO
(2,  'María Fernanda', 'Gutiérrez', 'Rojas',    'F', 1, 'A', 'mgutierrez.jpg'),  -- COMPLETO
(3,  'Pedro',          'Vargas',    'Quispe',   'M', 1, 'A', 'pvargas.jpg'),     -- COMPLETO
(4,  'Ana Lucía',      'Castro',    'Flores',   'F', 1, 'A', NULL),             -- INCOMPLETO (sin foto, sin tel)
(5,  'Roberto',        'Mendoza',   NULL,       'M', 1, 'A', NULL);             -- INCOMPLETO (sin foto, sin CI, sin AM)

-- --- PATRONES (sin login) ---
INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER, FOTO) VALUES
(6,  'Luis Alberto',  'Huanca',   'Condori',  'M', 1, 'P', 'lhuanca.jpg'),      -- COMPLETO (con préstamos)
(7,  'Patricia',      'Choque',   'Ticona',   'F', 1, 'P', NULL),               -- INCOMPLETO (con préstamos)
(8,  'Miguel Ángel',  'Ramos',    'Chávez',   'M', 1, 'P', 'mramos.jpg'),       -- COMPLETO (con préstamos)
(9,  'Jorge',         'Ríos',     'Salazar',  'M', 1, 'P', 'jrios.jpg'),        -- COMPLETO (con préstamos)
(10, 'Daniela',       'Fernández','Aguilar',  'F', 1, 'P', NULL),               -- INCOMPLETO (con préstamos)
(11, 'Fernando',      'Reyes',    NULL,       'M', 1, 'P', NULL),               -- INCOMPLETO (sin préstamos)
(12, 'Gabriela',      'Suárez',   'Cruz',     'F', 1, 'P', NULL),               -- INCOMPLETO (sin CI, sin préstamos)
(13, 'Ricardo',       'Torres',   'Valdez',   'M', 1, 'P', 'rtorres.jpg'),      -- COMPLETO (sin préstamos)
(14, 'Verónica',      'Ibáñez',   'Paredes',  'F', 1, 'P', NULL),               -- INCOMPLETO (sin préstamos)
(15, 'Camila',        'Soto',     'Bustos',   'F', 1, 'P', 'csoto.jpg');        -- COMPLETO (sin préstamos)

-- ============================================================
-- 4. USUARIOS (contraseña: 123456 para todos)
-- ============================================================

INSERT INTO USUARIOS (LOGIN, PASSWD, ESTADO, CODPER) VALUES
('jpablo',     crypt('123456', gen_salt('bf')), 1, 1),
('mgutierrez', crypt('123456', gen_salt('bf')), 1, 2),
('pvargas',    crypt('123456', gen_salt('bf')), 1, 3),
('acastro',    crypt('123456', gen_salt('bf')), 1, 4),
('rmendoza',   crypt('123456', gen_salt('bf')), 1, 5);

-- ============================================================
-- 5. DATOS (CI)  — solo quienes tienen carnet
-- ============================================================

INSERT INTO DATOS (CI, CODPER) VALUES
(112233, 1),   -- jpablo
(234567, 2),   -- mgutierrez
(345678, 3),   -- pvargas
(456789, 4),   -- acastro
-- (rmendoza) SIN CI
(567890, 6),   -- lhuanca
(678901, 7),   -- pchoque
(789012, 8),   -- mramos
(890123, 9),   -- jrios
(901234, 10),  -- dfernandez
(112345, 11),  -- freyes
-- (gsuarez) SIN CI
(223456, 13),  -- rtorres
(334567, 14),  -- vibanez
(445678, 15);  -- csoto

-- ============================================================
-- 6. TELÉFONOS
-- ============================================================

INSERT INTO TELEFONOS (CODPER, NUMERO) VALUES
(1, '666555'),  (1, '777888'),
(2, '70011122'),
(3, '70022233'),
-- (4 acastro) SIN teléfono
(5, '70033344'),
(6, '70044455'),
-- (7 pchoque) SIN teléfono
(8, '70055566'),
(9, '70066677'),
-- (10 dfernandez) SIN teléfono
(11, '70077788'),
-- (12 gsuarez) SIN teléfono
(13, '70088899'),
-- (14 vibanez) SIN teléfono
(15, '70099900');

-- ============================================================
-- 7. ROLES DE USUARIO
-- ============================================================

INSERT INTO ROLUSU (CODR, LOGIN) VALUES
(1, 'jpablo'), (2, 'jpablo'), (3, 'jpablo'),   -- admin con los 3 roles
(2, 'mgutierrez'),                             -- bibliotecario
(3, 'pvargas'),                                -- consulta
(2, 'acastro'),                                -- bibliotecario
(2, 'rmendoza');                               -- bibliotecario

-- ============================================================
-- 8. CATÁLOGO BASE (áreas, editoriales, tipos, autores)
-- ============================================================

INSERT INTO AREAS (CODA, NOMBRE, ESTADO) VALUES
(1,'Ciencias Exactas',1),(2,'Literatura',1),(3,'Historia',1),(4,'Ciencias Sociales',1),
(5,'Tecnologia',1),(6,'Filosofia',1),(7,'Matematicas',1),(8,'Fisica',1),
(9,'Quimica',1),(10,'Biologia',1),(11,'Medicina',1),(12,'Ingenieria',1),
(13,'Arte',1),(14,'Musica',1),(15,'Cine',1),(16,'Teatro',1),
(17,'Poesia',1),(18,'Novela',1),(19,'Cuento',1),(20,'Ensayo',1),
(21,'Derecho',1),(22,'Economia',1),(23,'Psicologia',1),(24,'Educacion',1),
(25,'Deportes',1);

INSERT INTO EDITORIALES (CODE, NOMBRE, ESTADO) VALUES
(1,'Santillana',1),(2,'Planeta',1),(3,'Alfaguara',1),(4,'Penguin Random House',1),
(5,'Anaya',1),(6,'Debolsillo',1),(7,'Sudamericana',1),(8,'Fondo de Cultura Economica',1),
(9,'Siglo XXI',1),(10,'Anagrama',1),(11,'Tusquets',1),(12,'Seix Barral',1),
(13,'Destino',1),(14,'Ediciones B',1),(15,'Plaza y Janes',1),(16,'Grijalbo',1),
(17,'Vergara',1),(18,'Booket',1),(19,'Espasa',1),(20,'Aguilar',1),
(21,'Taurus',1),(22,'Debate',1),(23,'Critica',1),(24,'Paidos',1),
(25,'Akal',1);

INSERT INTO TIPOS (CODTIPO, NOMBRE, ESTADO, SW) VALUES
(1,'Libro Impreso',1,0),(2,'Libro Digital',1,1),(3,'Revista',1,0),(4,'Revista Digital',1,1),
(5,'Articulo Cientifico',1,1),(6,'Tesis',1,1),(7,'Monografia',1,0),(8,'Enciclopedia',1,0),
(9,'Diccionario',1,0),(10,'Atlas',1,0),(11,'Manual',1,0),(12,'Guia',1,0),
(13,'Cuaderno',1,0),(14,'Audiolibro',1,1),(15,'Ebook',1,1),(16,'PDF',1,1),
(17,'Comic',1,0),(18,'Manga',1,0),(19,'Novela Grafica',1,0),(20,'Periodico',1,0),
(21,'Boletin',1,0),(22,'Anuario',1,0),(23,'Memoria',1,0),(24,'Acta',1,0),
(25,'Informe',1,0);

INSERT INTO AUTORES (CODA, NOMBRE, AP, AM, GENERO, ESTADO) VALUES
(1,'Gabriel','Garcia','Marquez','M',1),(2,'Isabel','Allende',NULL,'F',1),
(3,'Jorge','Luis','Borges','M',1),(4,'Stephen','Hawking',NULL,'M',1),
(5,'Yuval','Noah','Harari','M',1),(6,'Mario','Vargas','Llosa','M',1),
(7,'Julio','Cortazar',NULL,'M',1),(8,'Pablo','Neruda',NULL,'M',1),
(9,'Octavio','Paz',NULL,'M',1),(10,'Carlos','Fuentes',NULL,'M',1),
(11,'Jorge','Amado',NULL,'M',1),(12,'Jorge','Ibarguengoitia',NULL,'M',1),
(13,'Laura','Esquivel',NULL,'F',1),(14,'Elena','Poniatowska',NULL,'F',1),
(15,'Rosario','Castellanos',NULL,'F',1),(16,'Sor','Juana','Ines de la Cruz','F',1),
(17,'Juan','Rulfo',NULL,'M',1),(18,'Romulo','Gallegos',NULL,'M',1),
(19,'Alejo','Carpentier',NULL,'M',1),(20,'Miguel','Angel','Asturias','M',1),
(21,'Paulo','Coelho',NULL,'M',1),(22,'Jorge','Bucay',NULL,'M',1),
(23,'Eduardo','Galeano',NULL,'M',1),(24,'Mario','Benedetti',NULL,'M',1),
(25,'Gioconda','Belli',NULL,'F',1);

-- ============================================================
-- 9. TEXTOS
-- ============================================================
-- 24 activos, el 25 dado de baja (ESTADO = 0)
-- ============================================================

INSERT INTO TEXTOS (CODT, TITULO, RESUMEN, ISBN, EDICION, FECHAPUB, ESTADO, CODA, CODE) VALUES
(1,'Cien anos de soledad','Novela cumbre del realismo magico','978-0307474728',1,'1967-05-30',1,2,7),
(2,'La casa de los espiritus','Saga familiar chilena del siglo XX','978-8401242281',1,'1982-01-01',1,2,15),
(3,'El Aleph','Coleccion de cuentos fantasticos','978-8420633152',1,'1949-01-01',1,19,6),
(4,'Breve historia del tiempo','Divulgacion cientifica sobre cosmologia','978-6073119629',1,'1988-04-01',1,8,23),
(5,'Sapiens de animales a dioses','Recorrido por la historia de la humanidad','978-8499926223',1,'2011-01-01',1,3,22),
(6,'La ciudad y los perros','Novela sobre la vida militar en Peru','978-8420471839',1,'1963-01-01',1,2,12),
(7,'Rayuela','Novela experimental argentina','978-8437604572',1,'1963-06-28',1,2,7),
(8,'Veinte poemas de amor','Poemario romantico de Neruda','978-9500396554',1,'1924-01-01',1,17,7),
(9,'El laberinto de la soledad','Ensayo sobre la identidad mexicana','978-6071607855',1,'1950-01-01',1,6,8),
(10,'La muerte de Artemio Cruz','Novela sobre la revolucion mexicana','978-8437604428',1,'1962-01-01',1,2,8),
(11,'Dona Flor y sus dos maridos','Novela brasilena de critica social','978-8401242281',1,'1966-01-01',1,2,15),
(12,'Los relampagos de agosto','Novela satirica de la revolucion','978-6073119629',1,'1964-01-01',1,2,2),
(13,'Como agua para chocolate','Novela de realismo magico mexicano','978-0385420174',1,'1989-01-01',1,2,2),
(14,'La noche de Tlatelolco','Testimonio del movimiento estudiantil','978-9684114254',1,'1971-01-01',1,3,8),
(15,'Balun Canan','Novela indigenista chiapaneca','978-6071607855',1,'1957-01-01',1,2,8),
(16,'Primero sueno','Poema filosofico barroco','978-8499926223',1,'1692-01-01',1,17,8),
(17,'Pedro Paramo','Novela fundacional del realismo magico','978-8437604183',1,'1955-01-01',1,2,8),
(18,'Dona Barbara','Novela venezolana de la llanura','978-8420633152',1,'1929-01-01',1,2,19),
(19,'El siglo de las luces','Novela historica del Caribe','978-8437604572',1,'1962-01-01',1,2,12),
(20,'El senor presidente','Novela sobre dictaduras latinoamericanas','978-8499926223',1,'1946-01-01',1,2,21),
(21,'El alquimista','Fabula sobre seguir los suenos','978-0062315007',1,'1988-01-01',1,2,2),
(22,'Cartas para Claudia','Ensayo psicologico sobre el crecimiento','978-6073119629',1,'1986-01-01',1,23,16),
(23,'Las venas abiertas de America','Ensayo sobre la historia latinoamericana','978-9682310245',1,'1971-01-01',1,4,9),
(24,'La tregua','Novela sobre la soledad y el amor','978-8420471839',1,'1960-01-01',1,2,12),
(25,'Libro dado de baja (demo)','Texto inactivo de ejemplo','000-0000000000',1,'2000-01-01',0,2,2);

-- Tipos de cada texto
INSERT INTO TIPOTEX (CODT, CODTIPO, DOCUM) VALUES
(1,1,NULL),(2,1,NULL),(3,1,NULL),(4,1,NULL),(5,1,NULL),
(6,1,NULL),(7,1,NULL),(8,1,NULL),(9,1,NULL),(10,1,NULL),
(11,1,NULL),(12,1,NULL),(13,1,NULL),(14,1,NULL),(15,1,NULL),
(16,2,NULL),(17,2,NULL),(18,2,NULL),(19,2,NULL),(20,2,NULL),
(21,3,NULL),(22,3,NULL),(23,3,NULL),(24,3,NULL),(25,3,NULL);

-- Autores -> Textos
INSERT INTO ESCRIBEN (CODA, CODT) VALUES
(1,1),(2,2),(3,3),(4,4),(5,5),
(6,6),(7,7),(8,8),(9,9),(10,10),
(11,11),(12,12),(13,13),(14,14),(15,15),
(16,16),(17,17),(18,18),(19,19),(20,20),
(21,21),(22,22),(23,23),(24,24),(25,25);

-- ============================================================
-- 10. EJEMPLARES
-- ============================================================
-- DISPONIBLE = 0 si está en préstamo activo
-- DISPONIBLE = 1 si está en estantería (nunca salió o ya volvió)
-- ============================================================

INSERT INTO EJEMPLARES (CODINV, DISPONIBLE, ESTADO, CODT, PER_RESP, PER_ANULA) VALUES
-- En préstamo activo (DISPONIBLE = 0)
(1001, 0, 1, 1,  'jpablo', NULL),   -- préstamo 1
(1002, 0, 1, 2,  'jpablo', NULL),   -- préstamo 1
(1003, 0, 1, 3,  'jpablo', NULL),   -- préstamo 2
(1004, 0, 1, 4,  'jpablo', NULL),   -- préstamo 3
(1005, 0, 1, 5,  'jpablo', NULL),   -- préstamo 4
-- Devueltos (DISPONIBLE = 1, ya volvieron)
(1006, 1, 1, 6,  'jpablo', NULL),   -- préstamo 5
(1007, 1, 1, 7,  'jpablo', NULL),   -- préstamo 5
(1008, 1, 1, 8,  'jpablo', NULL),   -- préstamo 6
-- Anulado (DISPONIBLE = 1, nunca salió)
(1009, 1, 1, 9,  'jpablo', NULL),   -- préstamo 7
-- Disponibles
(1010, 1, 1, 10, 'jpablo', NULL),
(1011, 1, 1, 11, 'jpablo', NULL),
(1012, 1, 1, 12, 'jpablo', NULL),
(1013, 1, 1, 13, 'jpablo', NULL),
(1014, 1, 1, 14, 'jpablo', NULL),
(1015, 1, 1, 15, 'jpablo', NULL),
(1016, 1, 1, 16, 'jpablo', NULL),
(1017, 1, 1, 17, 'jpablo', NULL),
(1018, 1, 1, 18, 'jpablo', NULL),
(1019, 1, 1, 19, 'jpablo', NULL),
(1020, 1, 1, 20, 'jpablo', NULL),
(1021, 1, 1, 21, 'jpablo', NULL),
(1022, 1, 1, 22, 'jpablo', NULL),
(1023, 1, 1, 23, 'jpablo', NULL),
(1024, 1, 1, 24, 'jpablo', NULL),
-- Ejemplar inactivo (dado de baja)
(1025, 1, 0, 25, 'jpablo', 'jpablo');

-- ============================================================
-- 11. PRÉSTAMOS
-- ============================================================
-- CODP 1-4: ACTIVOS (aún sin devolver)
-- CODP 5-6: DEVUELTOS (tienen MDEVOL)
-- CODP 7:   ANULADO  (ESTADO = 0)
-- ============================================================

INSERT INTO MPRESTAMO (CODP, FECHA, FINI, FFIN, TIPOPRES, ESTADO, CI, LOGIN) VALUES
(1, '2024-11-01', '2024-11-01', '2024-11-15', 1, 1, 567890, 'mgutierrez'),  -- lhuanca
(2, '2024-11-20', '2024-11-20', '2024-12-04', 1, 1, 678901, 'acastro'),     -- pchoque
(3, '2024-11-25', '2024-11-25', '2024-12-09', 1, 1, 789012, 'mgutierrez'),  -- mramos
(4, '2024-11-26', '2024-11-26', '2024-12-10', 1, 1, 890123, 'jpablo'),      -- jrios
(5, '2024-10-01', '2024-10-01', '2024-10-15', 1, 1, 890123, 'mgutierrez'),  -- jrios (devuelto)
(6, '2024-09-15', '2024-09-15', '2024-09-29', 1, 1, 901234, 'acastro'),     -- dfernandez (devuelto)
(7, '2024-11-10', '2024-11-10', '2024-11-24', 1, 0, 678901, 'mgutierrez');  -- pchoque (ANULADO)

-- Detalle de préstamos
INSERT INTO DPRESTAMO (CODP, CODINV, ESTADO) VALUES
(1, 1001, 1),
(1, 1002, 1),
(2, 1003, 1),
(3, 1004, 1),
(4, 1005, 1),
(5, 1006, 1),
(5, 1007, 1),
(6, 1008, 1),
(7, 1009, 0);   -- detalle anulado

-- ============================================================
-- 12. DEVOLUCIONES (solo de los préstamos 5 y 6)
-- ============================================================

INSERT INTO MDEVOL (CODD, FECHA, ESTADO, LOGIN, CODP) VALUES
(1, '2024-10-10', 1, 'mgutierrez', 5),
(2, '2024-09-25', 1, 'mgutierrez', 6);

INSERT INTO DDEVOL (CODD, CODINV) VALUES
(1, 1006),
(1, 1007),
(2, 1008);