-- ============================================================
-- SISTEMA BIBLIOTECARIO - Script de Base de Datos Completo
-- ============================================================

-- Extensión para encriptación de contraseñas
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================
-- 1. TABLAS DE PERSONAS Y USUARIOS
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

-- ============================================================
-- 2. TABLAS DE ROLES Y MENÚS
-- ============================================================

CREATE TABLE ROLES(
    CODR        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODR)
);

CREATE TABLE ROLUSU (
    CODR        INTEGER         NOT NULL,
    LOGIN       VARCHAR         NOT NULL,
    PRIMARY KEY (CODR, LOGIN),
    FOREIGN KEY (CODR) REFERENCES ROLES (CODR),
    FOREIGN KEY (LOGIN) REFERENCES USUARIOS (LOGIN)
);

CREATE TABLE MENUS (
    CODM        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODM)
);

CREATE TABLE ROLME (
    CODR        INTEGER         NOT NULL,
    CODM        INTEGER         NOT NULL,
    PRIMARY KEY (CODR, CODM),
    FOREIGN KEY (CODR) REFERENCES ROLES (CODR),
    FOREIGN KEY (CODM) REFERENCES MENUS (CODM)
);

CREATE TABLE PROCESOS (
    CODP        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ENLACE      VARCHAR(60)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODP)
);

CREATE TABLE MEPRO (
    CODM        INTEGER         NOT NULL,
    CODP        INTEGER         NOT NULL,
    PRIMARY KEY (CODM, CODP),
    FOREIGN KEY (CODM) REFERENCES MENUS (CODM),
    FOREIGN KEY (CODP) REFERENCES PROCESOS (CODP)
);

-- ============================================================
-- 3. TABLAS DEL CATÁLOGO
-- ============================================================

CREATE TABLE AREAS(
    CODA        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODA)
);

CREATE TABLE EDITORIALES (
    CODE        INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODE)
);

CREATE TABLE TIPOS (
    CODTIPO     INTEGER         NOT NULL,
    NOMBRE      VARCHAR(40)     NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    SW          INTEGER         NOT NULL,
    PRIMARY KEY (CODTIPO)
);

CREATE TABLE TEXTOS (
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
    FOREIGN KEY (CODT) REFERENCES TEXTOS (CODT),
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

CREATE TABLE ESCRIBEN (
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
    FOREIGN KEY (CODT) REFERENCES TEXTOS (CODT),
    FOREIGN KEY (PER_RESP) REFERENCES USUARIOS (LOGIN),
    FOREIGN KEY (PER_ANULA) REFERENCES USUARIOS (LOGIN)
);

-- ============================================================
-- 4. TABLAS DE PRÉSTAMOS Y DEVOLUCIONES
-- ============================================================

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
    FOREIGN KEY (CI) REFERENCES DATOS (CI),
    FOREIGN KEY (LOGIN) REFERENCES USUARIOS (LOGIN)
);

CREATE TABLE DPRESTAMO(
    CODP        INTEGER         NOT NULL,
    CODINV      INTEGER         NOT NULL,
    ESTADO      INTEGER         NOT NULL,
    PRIMARY KEY (CODP, CODINV),
    FOREIGN KEY (CODP) REFERENCES MPRESTAMO (CODP),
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
    FOREIGN KEY (CODP) REFERENCES MPRESTAMO (CODP)
);

CREATE TABLE DDEVOL(
    CODD        INTEGER         NOT NULL,
    CODINV      INTEGER         NOT NULL,
    PRIMARY KEY (CODD, CODINV),
    FOREIGN KEY (CODD) REFERENCES MDEVOL (CODD),
    FOREIGN KEY (CODINV) REFERENCES EJEMPLARES (CODINV)
);

-- ============================================================
-- 5. DATOS DE ROLES, MENÚS Y PROCESOS
-- ============================================================

-- ROLES
INSERT INTO ROLES (CODR, NOMBRE, ESTADO) VALUES (1, 'Administrador', 1);
INSERT INTO ROLES (CODR, NOMBRE, ESTADO) VALUES (2, 'Bibliotecario', 1);
INSERT INTO ROLES (CODR, NOMBRE, ESTADO) VALUES (3, 'Consulta', 1);

-- MENÚS (Inicio se maneja en el frontend, no en BD)
INSERT INTO MENUS (CODM, NOMBRE, ESTADO) VALUES (1, 'Sistema', 1);
INSERT INTO MENUS (CODM, NOMBRE, ESTADO) VALUES (2, 'Catálogo', 1);
INSERT INTO MENUS (CODM, NOMBRE, ESTADO) VALUES (3, 'Prestamos', 1);

-- PROCESOS (solo los que se usan)
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (1, 'Personal', '/personal', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (2, 'Areas', '/areas', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (3, 'Editoriales', '/editoriales', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (4, 'Tipos', '/tipos', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (5, 'Autores', '/autores', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (6, 'Menus', '/menus', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (9, 'Roles', '/roles', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (10, 'Textos', '/textos', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (11, 'Ejemplares', '/ejemplares', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (12, 'Prestamos', '/prestamos', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (13, 'Asignar Procesos', '/asignar-procesos', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (14, 'Asignar Menus', '/asignar-menus', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (15, 'Asignar Roles', '/asignar-roles', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (17, 'Devoluciones', '/devoluciones', 1);
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE, ESTADO) VALUES (18, 'Anular Devoluciones', '/anular-devoluciones', 1);

-- ============================================================
-- 6. ASIGNACIÓN DE MENÚS A ROLES (ROLME)
-- ============================================================

-- Administrador: acceso a todos los menús
INSERT INTO ROLME (CODR, CODM) VALUES (1, 1);
INSERT INTO ROLME (CODR, CODM) VALUES (1, 2);
INSERT INTO ROLME (CODR, CODM) VALUES (1, 3);

-- Bibliotecario: Catálogo y Préstamos
INSERT INTO ROLME (CODR, CODM) VALUES (2, 2);
INSERT INTO ROLME (CODR, CODM) VALUES (2, 3);

-- Consulta: sin menús (solo acceso a Inicio/Búsqueda en frontend)

-- ============================================================
-- 7. ASIGNACIÓN DE PROCESOS A MENÚS (MEPRO)
-- ============================================================

-- Menú 1: Sistema (incluye Personal)
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 1);   -- Personal
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 9);   -- Roles
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 6);   -- Menus
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 13);  -- Asignar Procesos
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 14);  -- Asignar Menus
INSERT INTO MEPRO (CODM, CODP) VALUES (1, 15);  -- Asignar Roles

-- Menú 2: Catálogo
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 2);   -- Areas
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 3);   -- Editoriales
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 4);   -- Tipos
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 5);   -- Autores
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 10);  -- Textos
INSERT INTO MEPRO (CODM, CODP) VALUES (2, 11);  -- Ejemplares

-- Menú 3: Préstamos
INSERT INTO MEPRO (CODM, CODP) VALUES (3, 12);  -- Prestamos
INSERT INTO MEPRO (CODM, CODP) VALUES (3, 17);  -- Devoluciones
INSERT INTO MEPRO (CODM, CODP) VALUES (3, 18);  -- Anular Devoluciones

-- ============================================================
-- 8. USUARIO ADMINISTRADOR POR DEFECTO
-- ============================================================

INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER, FOTO)
VALUES (1, 'Juan Pablo', 'Jimenez', '', 'M', 1, 'A', NULL);

INSERT INTO DATOS (CI, CODPER) VALUES (112233, 1);

-- Usuario: jpablo / Contraseña: 123
INSERT INTO USUARIOS (LOGIN, PASSWD, ESTADO, CODPER)
VALUES ('jpablo', crypt('123', gen_salt('bf')), 1, 1);

-- Asignar todos los roles al usuario administrador
INSERT INTO ROLUSU (CODR, LOGIN) VALUES (1, 'jpablo');
INSERT INTO ROLUSU (CODR, LOGIN) VALUES (2, 'jpablo');
INSERT INTO ROLUSU (CODR, LOGIN) VALUES (3, 'jpablo');

-- ============================================================
-- 9. DATOS DE PRUEBA - PERSONAS
-- ============================================================

INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER, FOTO) VALUES
(2,  'María Fernanda','Gutiérrez',   'Rojas',       'F', 1, 'A', NULL),
(3,  'Pedro',         'Vargas',      'Quispe',      'M', 1, 'A', NULL),
(4,  'Ana Lucía',     'Castro',      'Flores',      'F', 1, 'P', NULL),
(5,  'Luis Alberto',  'Huanca',      'Condori',     'M', 1, 'P', NULL),
(6,  'Carla',         'Rodríguez',   'Sánchez',     'F', 1, 'A', NULL),
(7,  'Roberto',       'Mendoza',     'López',       'M', 1, 'P', NULL),
(8,  'Patricia',      'Choque',      'Ticona',      'F', 1, 'A', NULL),
(9,  'Miguel Ángel',  'Ramos',       'Chávez',      'M', 1, 'A', NULL),
(10, 'Silvia',        'Navarro',     'Ortiz',       'F', 1, 'P', NULL),
(11, 'Jorge',         'Ríos',        'Salazar',     'M', 1, 'P', NULL),
(12, 'Daniela',       'Fernández',   'Aguilar',     'F', 1, 'A', NULL),
(13, 'Fernando',      'Reyes',       'Medina',      'M', 1, 'A', NULL),
(14, 'Gabriela',      'Suárez',      'Cruz',        'F', 1, 'P', NULL),
(15, 'Ricardo',       'Torres',      'Valdez',      'M', 1, 'A', NULL),
(16, 'Verónica',      'Ibáñez',      'Paredes',     'F', 1, 'A', NULL),
(17, 'Alejandro',     'Molina',      'Herrera',     'M', 1, 'P', NULL),
(18, 'Claudia',       'Arias',       'Cortez',      'F', 1, 'P', NULL),
(19, 'Diego',         'Peralta',     'Zamora',      'M', 1, 'A', NULL),
(20, 'Camila',        'Soto',        'Bustos',      'F', 1, 'A', NULL),
(21, 'Héctor',        'Núñez',       'Fuentes',     'M', 1, 'P', NULL),
(22, 'Lorena',        'Villarroel',  'Peña',        'F', 1, 'P', NULL),
(23, 'Gustavo',       'Cabrera',     'Acosta',      'M', 1, 'A', NULL),
(24, 'Isabel',        'Domínguez',   'Barrientos',  'F', 1, 'A', NULL),
(25, 'Mauricio',      'Escobar',     'Cárdenas',    'M', 1, 'P', NULL),
(26, 'Tatiana',       'Andrade',     'Sejas',       'F', 1, 'A', NULL),
(27, 'Cristian',      'Mejía',       'Alvarado',    'M', 1, 'A', NULL),
(28, 'Natalia',       'Rocha',       'Siles',       'F', 1, 'P', NULL),
(29, 'Álvaro',        'Guerrero',    'Luna',        'M', 1, 'P', NULL),
(30, 'Mónica',        'Barrera',     'Soliz',       'F', 1, 'A', NULL),
(31, 'Raúl',          'Céspedes',    'Ríos',        'M', 1, 'A', NULL),
(32, 'Paola',         'Villalba',    'Antelo',      'F', 1, 'P', NULL),
(33, 'Rodrigo',       'Salinas',     'Zeballos',    'M', 1, 'P', NULL),
(34, 'Cecilia',       'Quiroga',     'Pinto',       'F', 1, 'A', NULL),
(35, 'Omar',          'Villca',      'Yujra',       'M', 1, 'A', NULL),
(36, 'Alejandra',     'Cossío',      'Palma',       'F', 1, 'P', NULL),
(37, 'Marcelo',       'Chumacero',   'Brito',       'M', 1, 'P', NULL),
(38, 'Rosario',       'Aparicio',    'Camacho',     'F', 1, 'A', NULL),
(39, 'Iván',          'Carrasco',    'Aguirre',     'M', 1, 'A', NULL),
(40, 'Andrea',        'Limpias',     'Justiniano',  'F', 1, 'P', NULL),
(41, 'Wilson',        'Fernández',   'Chambi',      'M', 1, 'P', NULL),
(42, 'Viviana',       'Colque',      'Apaza',       'F', 1, 'A', NULL),
(43, 'Sergio',        'Arce',        'Catari',      'M', 1, 'A', NULL),
(44, 'Karina',        'Montero',     'Céspedes',    'F', 1, 'P', NULL),
(45, 'Eduardo',       'Bautista',    'Romero',      'M', 1, 'A', NULL),
(46, 'Marisol',       'Álvarez',     'Ferrufino',   'F', 1, 'A', NULL),
(47, 'Jaime',         'Mamani',      'Callisaya',   'M', 1, 'P', NULL),
(48, 'Ximena',        'Vásquez',     'Rocha',       'F', 1, 'P', NULL),
(49, 'Ramiro',        'Loayza',      'Pérez',       'M', 1, 'A', NULL),
(50, 'Beatriz',       'Orellana',    'Soruco',      'F', 1, 'A', NULL);

-- ============================================================
-- 10. DATOS DE PRUEBA - CATÁLOGO
-- ============================================================

-- Áreas
INSERT INTO AREAS (CODA, NOMBRE, ESTADO) VALUES
(1,  'Ciencias Exactas',    1), (2,  'Literatura',          1),
(3,  'Historia',            1), (4,  'Ciencias Sociales',   1),
(5,  'Tecnologia',          1), (6,  'Filosofia',           1),
(7,  'Matematicas',         1), (8,  'Fisica',              1),
(9,  'Quimica',             1), (10, 'Biologia',            1),
(11, 'Medicina',            1), (12, 'Ingenieria',          1),
(13, 'Arte',                1), (14, 'Musica',              1),
(15, 'Cine',                1), (16, 'Teatro',              1),
(17, 'Poesia',              1), (18, 'Novela',              1),
(19, 'Cuento',              1), (20, 'Ensayo',              1),
(21, 'Derecho',             1), (22, 'Economia',            1),
(23, 'Psicologia',          1), (24, 'Educacion',           1),
(25, 'Deportes',            1);

-- Editoriales
INSERT INTO EDITORIALES (CODE, NOMBRE, ESTADO) VALUES
(1,  'Santillana',                1), (2,  'Planeta',                   1),
(3,  'Alfaguara',                 1), (4,  'Penguin Random House',      1),
(5,  'Anaya',                     1), (6,  'Debolsillo',                1),
(7,  'Sudamericana',              1), (8,  'Fondo de Cultura Economica',1),
(9,  'Siglo XXI',                 1), (10, 'Anagrama',                  1),
(11, 'Tusquets',                  1), (12, 'Seix Barral',               1),
(13, 'Destino',                   1), (14, 'Ediciones B',               1),
(15, 'Plaza y Janes',             1), (16, 'Grijalbo',                  1),
(17, 'Vergara',                   1), (18, 'Booket',                    1),
(19, 'Espasa',                    1), (20, 'Aguilar',                   1),
(21, 'Taurus',                    1), (22, 'Debate',                    1),
(23, 'Critica',                   1), (24, 'Paidos',                    1),
(25, 'Akal',                      1);

-- Tipos
INSERT INTO TIPOS (CODTIPO, NOMBRE, ESTADO, SW) VALUES
(1,  'Libro Impreso',       1, 0), (2,  'Libro Digital',       1, 1),
(3,  'Revista',             1, 0), (4,  'Revista Digital',     1, 1),
(5,  'Articulo Cientifico', 1, 1), (6,  'Tesis',               1, 1),
(7,  'Monografia',          1, 0), (8,  'Enciclopedia',        1, 0),
(9,  'Diccionario',         1, 0), (10, 'Atlas',               1, 0),
(11, 'Manual',              1, 0), (12, 'Guia',                1, 0),
(13, 'Cuaderno',            1, 0), (14, 'Audiolibro',          1, 1),
(15, 'Ebook',               1, 1), (16, 'PDF',                 1, 1),
(17, 'Comic',               1, 0), (18, 'Manga',               1, 0),
(19, 'Novela Grafica',      1, 0), (20, 'Periodico',           1, 0),
(21, 'Boletin',             1, 0), (22, 'Anuario',             1, 0),
(23, 'Memoria',             1, 0), (24, 'Acta',                1, 0),
(25, 'Informe',             1, 0);

-- Autores
INSERT INTO AUTORES (CODA, NOMBRE, AP, AM, GENERO, ESTADO) VALUES
(1,  'Gabriel',  'Garcia',          'Marquez',      'M', 1),
(2,  'Isabel',   'Allende',         NULL,           'F', 1),
(3,  'Jorge',    'Luis',            'Borges',       'M', 1),
(4,  'Stephen',  'Hawking',         NULL,           'M', 1),
(5,  'Yuval',    'Noah',            'Harari',       'M', 1),
(6,  'Mario',    'Vargas',          'Llosa',        'M', 1),
(7,  'Julio',    'Cortazar',        NULL,           'M', 1),
(8,  'Pablo',    'Neruda',          NULL,           'M', 1),
(9,  'Octavio',  'Paz',             NULL,           'M', 1),
(10, 'Carlos',   'Fuentes',         NULL,           'M', 1),
(11, 'Jorge',    'Amado',           NULL,           'M', 1),
(12, 'Jorge',    'Ibarguengoitia',  NULL,           'M', 1),
(13, 'Laura',    'Esquivel',        NULL,           'F', 1),
(14, 'Elena',    'Poniatowska',     NULL,           'F', 1),
(15, 'Rosario',  'Castellanos',     NULL,           'F', 1),
(16, 'Sor',      'Juana',           'Ines de la Cruz', 'F', 1),
(17, 'Juan',     'Rulfo',           NULL,           'M', 1),
(18, 'Romulo',   'Gallegos',        NULL,           'M', 1),
(19, 'Alejo',    'Carpentier',      NULL,           'M', 1),
(20, 'Miguel',   'Angel',           'Asturias',     'M', 1),
(21, 'Paulo',    'Coelho',          NULL,           'M', 1),
(22, 'Jorge',    'Bucay',           NULL,           'M', 1),
(23, 'Eduardo',  'Galeano',         NULL,           'M', 1),
(24, 'Mario',    'Benedetti',       NULL,           'M', 1),
(25, 'Gioconda', 'Belli',           NULL,           'F', 1);

-- Textos
INSERT INTO TEXTOS (CODT, TITULO, RESUMEN, ISBN, EDICION, FECHAPUB, CODA, CODE, ESTADO) VALUES
(1,  'Cien anos de soledad',           'Novela cumbre del realismo magico',        '978-0307474728', 1, '1967-05-30', 2,  7,  1),
(2,  'La casa de los espiritus',       'Saga familiar chilena del siglo XX',       '978-8401242281', 1, '1982-01-01', 2,  15, 1),
(3,  'El Aleph',                       'Coleccion de cuentos fantasticos',         '978-8420633152', 1, '1949-01-01', 19, 6,  1),
(4,  'Breve historia del tiempo',      'Divulgacion cientifica sobre cosmologia',  '978-6073119629', 1, '1988-04-01', 8,  23, 1),
(5,  'Sapiens de animales a dioses',   'Recorrido por la historia de la humanidad','978-8499926223', 1, '2011-01-01', 3,  22, 1),
(6,  'La ciudad y los perros',         'Novela sobre la vida militar en Peru',     '978-8420471839', 1, '1963-01-01', 2,  12, 1),
(7,  'Rayuela',                        'Novela experimental argentina',            '978-8437604572', 1, '1963-06-28', 2,  7,  1),
(8,  'Veinte poemas de amor',          'Poemario romantico de Neruda',             '978-9500396554', 1, '1924-01-01', 17, 7,  1),
(9,  'El laberinto de la soledad',     'Ensayo sobre la identidad mexicana',       '978-6071607855', 1, '1950-01-01', 6,  8,  1),
(10, 'La muerte de Artemio Cruz',      'Novela sobre la revolucion mexicana',      '978-8437604428', 1, '1962-01-01', 2,  8,  1),
(11, 'Dona Flor y sus dos maridos',    'Novela brasilena de critica social',       '978-8401242281', 1, '1966-01-01', 2,  15, 1),
(12, 'Los relampagos de agosto',       'Novela satirica de la revolucion',         '978-6073119629', 1, '1964-01-01', 2,  2,  1),
(13, 'Como agua para chocolate',       'Novela de realismo magico mexicano',       '978-0385420174', 1, '1989-01-01', 2,  2,  1),
(14, 'La noche de Tlatelolco',         'Testimonio del movimiento estudiantil',    '978-9684114254', 1, '1971-01-01', 3,  8,  1),
(15, 'Balun Canan',                    'Novela indigenista chiapaneca',            '978-6071607855', 1, '1957-01-01', 2,  8,  1),
(16, 'Primero sueno',                  'Poema filosofico barroco',                 '978-8499926223', 1, '1692-01-01', 17, 8,  1),
(17, 'Pedro Paramo',                   'Novela fundacional del realismo magico',   '978-8437604183', 1, '1955-01-01', 2,  8,  1),
(18, 'Dona Barbara',                   'Novela venezolana de la llanura',          '978-8420633152', 1, '1929-01-01', 2,  19, 1),
(19, 'El siglo de las luces',          'Novela historica del Caribe',              '978-8437604572', 1, '1962-01-01', 2,  12, 1),
(20, 'El senor presidente',            'Novela sobre dictaduras latinoamericanas', '978-8499926223', 1, '1946-01-01', 2,  21, 1),
(21, 'El alquimista',                  'Fabula sobre seguir los suenos',           '978-0062315007', 1, '1988-01-01', 2,  2,  1),
(22, 'Cartas para Claudia',            'Ensayo psicologico sobre el crecimiento',  '978-6073119629', 1, '1986-01-01', 23, 16, 1),
(23, 'Las venas abiertas de America',  'Ensayo sobre la historia latinoamericana', '978-9682310245', 1, '1971-01-01', 4,  9,  1),
(24, 'La tregua',                      'Novela sobre la soledad y el amor',        '978-8420471839', 1, '1960-01-01', 2,  12, 1),
(25, 'La mujer habitada',              'Novela nicaraguense contemporanea',        '978-8499926223', 1, '1988-01-01', 2,  2,  1);

-- Tipos de Textos
INSERT INTO TIPOTEX (CODT, CODTIPO, DOCUM) VALUES
(1,  1,  NULL), (2,  1,  NULL), (3,  1,  NULL), (4,  1,  NULL), (5,  1,  NULL),
(6,  1,  NULL), (7,  1,  NULL), (8,  1,  NULL), (9,  1,  NULL), (10, 1,  NULL),
(11, 1,  NULL), (12, 1,  NULL), (13, 1,  NULL), (14, 1,  NULL), (15, 1,  NULL),
(16, 2,  NULL), (17, 2,  NULL), (18, 2,  NULL), (19, 2,  NULL), (20, 2,  NULL),
(21, 3,  NULL), (22, 3,  NULL), (23, 3,  NULL), (24, 3,  NULL), (25, 3,  NULL);

-- Autores que escriben Textos
INSERT INTO ESCRIBEN (CODA, CODT) VALUES
(1,  1), (2,  2), (3,  3), (4,  4), (5,  5),
(6,  6), (7,  7), (8,  8), (9,  9), (10, 10),
(11, 11), (12, 12), (13, 13), (14, 14), (15, 15),
(16, 16), (17, 17), (18, 18), (19, 19), (20, 20),
(21, 21), (22, 22), (23, 23), (24, 24), (25, 25);

-- Ejemplares
INSERT INTO EJEMPLARES (CODINV, DISPONIBLE, ESTADO, CODT, PER_RESP, PER_ANULA) VALUES
(1001, 1, 1, 1,  'jpablo', NULL), (1002, 1, 1, 2,  'jpablo', NULL),
(1003, 1, 1, 3,  'jpablo', NULL), (1004, 1, 1, 4,  'jpablo', NULL),
(1005, 1, 1, 5,  'jpablo', NULL), (1006, 1, 1, 6,  'jpablo', NULL),
(1007, 1, 1, 7,  'jpablo', NULL), (1008, 1, 1, 8,  'jpablo', NULL),
(1009, 1, 1, 9,  'jpablo', NULL), (1010, 1, 1, 10, 'jpablo', NULL),
(1011, 1, 1, 11, 'jpablo', NULL), (1012, 1, 1, 12, 'jpablo', NULL),
(1013, 1, 1, 13, 'jpablo', NULL), (1014, 1, 1, 14, 'jpablo', NULL),
(1015, 1, 1, 15, 'jpablo', NULL), (1016, 1, 1, 16, 'jpablo', NULL),
(1017, 1, 1, 17, 'jpablo', NULL), (1018, 1, 1, 18, 'jpablo', NULL),
(1019, 1, 1, 19, 'jpablo', NULL), (1020, 1, 1, 20, 'jpablo', NULL),
(1021, 0, 1, 21, 'jpablo', NULL), (1022, 0, 1, 22, 'jpablo', NULL),
(1023, 0, 1, 23, 'jpablo', NULL), (1024, 0, 1, 24, 'jpablo', NULL),
(1025, 0, 1, 25, 'jpablo', NULL);
