/* BarberApp - Base de datos */

DROP DATABASE IF EXISTS barberapp;
CREATE DATABASE barberapp;
USE barberapp;

CREATE TABLE rol (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL,

    CONSTRAINT UQ_ROL_NOMBRE UNIQUE (nombre)
);

CREATE TABLE servicio (
    id_servicio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    ruta_imagen VARCHAR(1024),
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT UQ_SERVICIO_NOMBRE UNIQUE (nombre),
    CONSTRAINT CK_SERVICIO_PRECIO CHECK (precio > 0)
);

CREATE TABLE barbero (
    id_barbero INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(255),
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT CK_BARBERO_HORARIO CHECK (hora_fin > hora_inicio)
);

CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    id_rol INT NOT NULL,
    id_barbero INT NULL,

    CONSTRAINT UQ_USUARIOS_CORREO UNIQUE (correo),
    CONSTRAINT UQ_USUARIOS_BARBERO UNIQUE (id_barbero),

    CONSTRAINT FK_USUARIOS_ROL
    FOREIGN KEY (id_rol)
    REFERENCES rol(id_rol),

    CONSTRAINT FK_USUARIOS_BARBERO
    FOREIGN KEY (id_barbero)
    REFERENCES barbero(id_barbero)
);

CREATE TABLE barbero_servicio (
    id_barbero_servicio INT AUTO_INCREMENT PRIMARY KEY,
    id_barbero INT NOT NULL,
    id_servicio INT NOT NULL,

    CONSTRAINT UQ_BARBERO_SERVICIO UNIQUE (id_barbero, id_servicio),

    CONSTRAINT FK_BARBERO_SERVICIO_BARBERO
    FOREIGN KEY (id_barbero)
    REFERENCES barbero(id_barbero),

    CONSTRAINT FK_BARBERO_SERVICIO_SERVICIO
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio)
);

CREATE TABLE cita (
    id_cita BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente BIGINT NOT NULL,
    id_servicio INT NOT NULL,
    id_barbero INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'RESERVADA',

    CONSTRAINT CK_CITA_ESTADO
    CHECK (estado IN ('RESERVADA','COMPLETADA','CANCELADA')),

    CONSTRAINT FK_CITA_CLIENTE
    FOREIGN KEY (id_cliente)
    REFERENCES usuarios(id),

    CONSTRAINT FK_CITA_SERVICIO
    FOREIGN KEY (id_servicio)
    REFERENCES servicio(id_servicio),

    CONSTRAINT FK_CITA_BARBERO
    FOREIGN KEY (id_barbero)
    REFERENCES barbero(id_barbero)
);

CREATE TABLE pago (
    id_pago BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cita BIGINT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    metodo VARCHAR(20) NOT NULL,
    fecha_pago DATETIME NOT NULL,

    CONSTRAINT UQ_PAGO_CITA UNIQUE (id_cita),
    CONSTRAINT CK_PAGO_MONTO CHECK (monto > 0),
    CONSTRAINT CK_PAGO_METODO CHECK (metodo IN ('EFECTIVO','TARJETA','SINPE')),

    CONSTRAINT FK_PAGO_CITA
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

CREATE TABLE resena (
    id_resena BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cita BIGINT NOT NULL,
    calificacion INT NOT NULL,
    comentario VARCHAR(255),
    fecha DATE NOT NULL,

    CONSTRAINT UQ_RESENA_CITA UNIQUE (id_cita),
    CONSTRAINT CK_RESENA_CALIFICACION CHECK (calificacion BETWEEN 1 AND 5),

    CONSTRAINT FK_RESENA_CITA
    FOREIGN KEY (id_cita)
    REFERENCES cita(id_cita)
);

INSERT INTO rol (nombre)
VALUES
('ADMIN'),
('BARBERO'),
('CLIENTE');

INSERT INTO servicio (nombre, precio)
VALUES
('Corte', 4500.00),
('Barba', 3000.00),
('Cejas', 1000.00),
('Otros', 4000.00);

INSERT INTO barbero (nombre, descripcion, hora_inicio, hora_fin)
VALUES
('Carlos Mora', 'Especialista en cortes clasicos y degradados', '08:00:00', '17:00:00'),
('Andres Solis', 'Especialista en barba y perfilado', '10:00:00', '19:00:00'),
('Diego Vargas', 'Cortes modernos y diseno de cejas', '09:00:00', '18:00:00');

INSERT INTO usuarios (nombre_completo, correo, telefono, contrasena, id_rol, id_barbero)
VALUES
('Administrador', 'admin@barberapp.com', '00000000',
 '$2a$10$V61kgB1cTXAjpZsPJrquj.eBl79Z3VBI/2/miJrJALvzar.0Xh5OK', 1, NULL),
('Carlos Mora', 'carlos@barberapp.com', '88881111',
 '$2a$10$yMmsCGme8DLi3DWan9zAJOhCscM/Jm3B0dkK4dwa1bPeHdejK1OXq', 2, 1),
('Andres Solis', 'andres@barberapp.com', '88882222',
 '$2a$10$yMmsCGme8DLi3DWan9zAJOhCscM/Jm3B0dkK4dwa1bPeHdejK1OXq', 2, 2),
('Diego Vargas', 'diego@barberapp.com', '88883333',
 '$2a$10$yMmsCGme8DLi3DWan9zAJOhCscM/Jm3B0dkK4dwa1bPeHdejK1OXq', 2, 3),
('Maria Rojas', 'maria@correo.com', '87001111',
 '$2a$10$1598EfNsuD52wKFw/RujO.Di.o7OBjlTuXA.BR251sKTZ/EKjHzTq', 3, NULL),
('Jose Castro', 'jose@correo.com', '87002222',
 '$2a$10$1598EfNsuD52wKFw/RujO.Di.o7OBjlTuXA.BR251sKTZ/EKjHzTq', 3, NULL);

INSERT INTO barbero_servicio (id_barbero, id_servicio)
VALUES
(1, 1),
(1, 2),
(1, 4),
(2, 1),
(2, 2),
(3, 1),
(3, 3),
(3, 4);

INSERT INTO cita (id_cliente, id_servicio, id_barbero, fecha, hora, estado)
VALUES
(5, 1, 1, '2026-11-20', '09:00:00', 'COMPLETADA'),
(6, 2, 2, '2026-11-21', '11:00:00', 'COMPLETADA'),
(5, 3, 3, '2026-11-25', '10:00:00', 'COMPLETADA'),
(6, 1, 1, '2026-11-28', '14:00:00', 'CANCELADA'),
(6, 4, 3, '2026-12-01', '15:00:00', 'COMPLETADA'),
(5, 2, 2, '2026-12-22', '12:00:00', 'RESERVADA'),
(6, 1, 1, '2026-12-23', '09:00:00', 'RESERVADA'),
(5, 1, 3, '2026-12-28', '16:00:00', 'RESERVADA');

INSERT INTO pago (id_cita, monto, metodo, fecha_pago)
VALUES
(1, 4500.00, 'EFECTIVO', '2026-11-20 09:50:00'),
(2, 3000.00, 'SINPE', '2026-11-21 11:45:00'),
(3, 1000.00, 'TARJETA', '2026-11-25 10:30:00'),
(5, 4000.00, 'SINPE', '2026-12-01 15:55:00'),
(6, 3000.00, 'TARJETA', '2026-12-07 18:20:00'),
(7, 4500.00, 'SINPE', '2026-12-07 19:05:00'),
(8, 4500.00, 'EFECTIVO', '2026-12-07 20:10:00');

INSERT INTO resena (id_cita, calificacion, comentario, fecha)
VALUES
(1, 5, 'Excelente corte, muy puntual', '2026-11-20'),
(2, 4, 'Buen trabajo con la barba', '2026-11-22'),
(5, 5, 'Muy buena atencion', '2026-12-02');

SELECT 'rol' AS tabla, COUNT(*) AS registros FROM rol UNION ALL
SELECT 'servicio', COUNT(*) FROM servicio UNION ALL
SELECT 'barbero', COUNT(*) FROM barbero UNION ALL
SELECT 'usuarios', COUNT(*) FROM usuarios UNION ALL
SELECT 'barbero_servicio', COUNT(*) FROM barbero_servicio UNION ALL
SELECT 'cita', COUNT(*) FROM cita UNION ALL
SELECT 'pago', COUNT(*) FROM pago UNION ALL
SELECT 'resena', COUNT(*) FROM resena;
