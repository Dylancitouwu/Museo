-- =====================================================
-- Base de datos: Sistema Web The National Gallery
-- Motor: PostgreSQL
-- Autores: Dylan Aguilar y Andrés Chiluisa
-- =====================================================

-- Borramos las tablas si ya existen (para poder ejecutar el script varias veces)
DROP TABLE IF EXISTS detalle_compra CASCADE;
DROP TABLE IF EXISTS compras CASCADE;
DROP TABLE IF EXISTS bitacora CASCADE;
DROP TABLE IF EXISTS productos CASCADE;
DROP TABLE IF EXISTS obras CASCADE;
DROP TABLE IF EXISTS historia CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

-- =====================================================
-- DDL: creación de tablas
-- =====================================================

-- Usuarios del sistema (cliente, empleado y administrador)
CREATE TABLE usuarios (
    id_usuario     SERIAL PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    correo         VARCHAR(100) NOT NULL UNIQUE,
    contrasena     VARCHAR(255) NOT NULL,
    rol            VARCHAR(20)  NOT NULL
                   CHECK (rol IN ('cliente', 'empleado', 'administrador')),
    bloqueado      BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_registro TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Obras de la colección del museo
CREATE TABLE obras (
    id_obra     SERIAL PRIMARY KEY,
    titulo      VARCHAR(150) NOT NULL,
    artista     VARCHAR(100) NOT NULL,
    anio        INTEGER,
    descripcion TEXT,
    imagen      VARCHAR(255),
    sala        VARCHAR(50)
);

-- Contenido de la página de Historia (línea de tiempo del museo)
CREATE TABLE historia (
    id_historia SERIAL PRIMARY KEY,
    anio        INTEGER,
    titulo      VARCHAR(150) NOT NULL,
    contenido   TEXT         NOT NULL,
    imagen      VARCHAR(255)
);

-- Productos de la tienda (entradas, libros, postales y recuerdos)
CREATE TABLE productos (
    id_producto SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    tipo        VARCHAR(20)  NOT NULL
                CHECK (tipo IN ('entrada', 'libro', 'postal', 'recuerdo')),
    descripcion TEXT,
    precio      NUMERIC(8,2) NOT NULL CHECK (precio >= 0),
    stock       INTEGER      NOT NULL DEFAULT 0 CHECK (stock >= 0),
    imagen      VARCHAR(255)
);

-- Compras realizadas por los clientes
CREATE TABLE compras (
    id_compra    SERIAL PRIMARY KEY,
    id_usuario   INTEGER       NOT NULL REFERENCES usuarios(id_usuario),
    fecha        TIMESTAMP     NOT NULL DEFAULT NOW(),
    fecha_visita DATE,
    total        NUMERIC(10,2) NOT NULL DEFAULT 0,
    estado       VARCHAR(20)   NOT NULL DEFAULT 'pendiente'
                 CHECK (estado IN ('pendiente', 'aprobada', 'rechazada'))
);

-- Productos que contiene cada compra
CREATE TABLE detalle_compra (
    id_detalle      SERIAL PRIMARY KEY,
    id_compra       INTEGER      NOT NULL REFERENCES compras(id_compra) ON DELETE CASCADE,
    id_producto     INTEGER      NOT NULL REFERENCES productos(id_producto),
    cantidad        INTEGER      NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(8,2) NOT NULL
);

-- Bitácora del sistema (auditoría)
CREATE TABLE bitacora (
    id_bitacora SERIAL PRIMARY KEY,
    fecha_hora  TIMESTAMP    NOT NULL DEFAULT NOW(),
    accion      VARCHAR(200) NOT NULL,
    ip          VARCHAR(45)  NOT NULL,
    id_usuario  INTEGER REFERENCES usuarios(id_usuario)
);

-- =====================================================
-- DML: datos de ejemplo
-- (Las contraseñas están en texto plano solo para las pruebas.
--  Cuando arranca la aplicación en Spring se cifran con BCrypt.)
-- =====================================================

INSERT INTO usuarios (nombre, correo, contrasena, rol) VALUES
('Administrador', 'admin@nationalgallery.com',   'admin1234',   'administrador'),
('Empleado Demo', 'empleado@nationalgallery.com', 'empleado1234', 'empleado'),
('Cliente Demo',  'cliente@nationalgallery.com',  'cliente1234',  'cliente');

INSERT INTO obras (titulo, artista, anio, descripcion, imagen, sala) VALUES
('Los girasoles', 'Vincent van Gogh', 1888, 'Pintado en Arlés bajo el sol del sur de Francia para decorar la habitación de su amigo Paul Gauguin en la Casa Amarilla. Con vibrantes tonos de amarillo cromo, Van Gogh transformó una sencilla naturaleza muerta en un símbolo universal de amistad, vitalidad y luz.', 'girasoles.jpg', 'Sala 43'),
('El Temerario remolcado a su último atraque', 'J. M. W. Turner', 1839, 'El legendario navío HMS Temeraire, héroe de la batalla de Trafalgar en 1805, es arrastrado por un moderno remolcador a vapor hacia el desguace bajo un atardecer encendido. Votada como la pintura favorita del Reino Unido, retrata con nostalgia el paso de la era de la vela a la era industrial.', 'temerario.jpg', 'Sala 34'),
('El carro de heno', 'John Constable', 1821, 'Una mirada luminosa y serena a la campiña inglesa junto al molino de Flatford en Suffolk. Cuando se exhibió en el Salón de París de 1824 causó sensación entre los pintores románticos franceses por la frescura de sus nubes en movimiento y el reflejo vivo del agua.', 'carro_heno.jpg', 'Sala 34'),
('Los embajadores', 'Hans Holbein el Joven', 1533, 'Doble retrato a tamaño natural de dos jóvenes diplomáticos franceses en la corte de Enrique VIII, rodeados de instrumentos científicos, globos terráqueos y un laúd con una cuerda rota. En el suelo destaca una famosa calavera anamórfica que solo cobra forma al mirarla en diagonal, recordando la fugacidad de la vida.', 'embajadores.jpg', 'Sala 4'),
('La Venus del espejo', 'Diego Velázquez', 1650, 'El único desnudo conservado del gran maestro del Siglo de Oro español, pintado durante su segundo viaje a Italia. Venus descansa sobre sedas carmesíes mientras Cupido sostiene un espejo cuyo reflejo borroso sigue despertando misterio entre historiadores del arte.', 'venus_espejo.jpg', 'Sala 30'),
('Bañistas en Asnières', 'Georges Seurat', 1884, 'Con apenas veinticuatro años, Seurat inmortalizó a jóvenes trabajadores relajándose a orillas del río Sena mientras al fondo humean las chimeneas industriales de París. Sus pinceladas luminosas anticiparon el puntillismo y cambiaron el rumbo de la pintura moderna.', 'banistas.jpg', 'Sala 41');

INSERT INTO historia (anio, titulo, contenido, imagen) VALUES
(1824, 'Un museo nacido en una casa de ciudad, no en un palacio', 'A diferencia del Louvre o del Prado —nacidos de colecciones reales—, The National Gallery surgió por decisión del Parlamento británico para que el arte perteneciera a toda la ciudadanía. En mayo de 1824 el Estado compró por 57 000 libras las 38 pinturas del banquero John Julius Angerstein y abrió las puertas al público en su propia casa del número 100 de Pall Mall, donde niños, obreros y aristócratas compartían las mismas salas.', 'fundacion.jpg'),
(1838, 'El gran pórtico frente a Trafalgar Square', 'Las donaciones hicieron crecer tan rápido la colección que la casa de Pall Mall quedó pequeña. El arquitecto William Wilkins levantó la actual sede neoclásica en el lado norte de Trafalgar Square reutilizando columnas del antiguo palacio de Carlton House. La ubicación fue elegida estratégicamente en el cruce exacto entre el Londres adinerado del oeste y los barrios obreros del este, para que cualquiera pudiera llegar caminando.', 'edificio.jpg'),
(1855, 'Los viajes de Sir Charles Eastlake y el legado de Turner', 'En 1855 el pintor Sir Charles Lock Eastlake asumió como primer director del museo y recorrió Italia junto a su esposa, la historiadora Lady Elizabeth Eastlake, rescatando retablos renacentistas olvidados que hoy son joyas únicas en el mundo. En esa misma década llegó el inmenso legado de J. M. W. Turner, quien donó sus lienzos con la condición expresa de que su arte se exhibiera gratuitamente para el pueblo británico.', 'temerario.jpg'),
(1890, 'Campañas ciudadanas para salvar tesoros europeos', 'Hacia finales del siglo XIX muchas grandes colecciones privadas corrían riesgo de dispersarse fuera de Europa. Gracias a donaciones públicas y mecenas apasionados, en 1890 ingresó al museo «Los embajadores» de Hans Holbein el Joven, consolidando un recorrido artístico ininterrumpido desde el gótico tardío hasta el esplendor de las cortes europeas.', 'embajadores.jpg'),
(1914, 'Protesta sufragista en las salas y restauración histórica', 'El 10 de marzo de 1914 la activista sufragista Mary Richardson escondió una pequeña hacha bajo su abrigo y dañó «La Venus del espejo» de Velázquez para protestar por el encarcelamiento de Emmeline Pankhurst. El suceso dio la vuelta al mundo, obligó a cerrar temporalmente las galerías y dio origen a técnicas pioneras de conservación científica que devolvieron la vida al lienzo.', 'venus_espejo.jpg'),
(1924, 'Primer centenario: la explosión del color impresionista', 'Al cumplir cien años, un museo famoso por sus maestros antiguos abrió sus puertas al arte moderno gracias al fondo creado por el industrial Samuel Courtauld. Ese mismo año llegaron «Los girasoles» de Vincent van Gogh y «Bañistas en Asnières» de Georges Seurat, llenando las salas londinenses de luz mediterránea y color vibrante.', 'girasoles.jpg'),
(1940, 'Operación Manod: arte oculto en una mina y música bajo las bombas', 'Durante la Segunda Guerra Mundial nueve bombas alcanzaron el edificio de Trafalgar Square, pero ni una sola pintura se perdió: toda la colección había sido evacuada en secreto a cavernas climatizadas dentro de la mina de pizarra de Manod, en las montañas de Gales. Con las salas vacías, la pianista Myra Hess ofreció 1 698 conciertos diarios al mediodía para dar esperanza a los londinenses durante los bombardeos, y cada mes regresaba de la mina «el cuadro del mes» a pedido del público.', 'carro_heno.jpg'),
(1991, 'El Ala Sainsbury y una nueva luz para el Renacimiento', 'Inaugurada en 1991 y diseñada por los arquitectos Robert Venturi y Denise Scott Brown, el Ala Sainsbury amplió el museo hacia el oeste con galerías de piedra gris inspiradas en las iglesias florentinas. Sus tragaluces cenitales fueron diseñados para iluminar con luz natural las tablas doradas de Botticelli, Leonardo da Vinci, Jan van Eyck y Rafael.', 'banistas.jpg'),
(2024, 'Bicentenario NG200: dos siglos de arte libre para el mundo', 'En mayo de 2024 The National Gallery celebró 200 años ininterrumpidos de entrada gratuita bajo el lema «El arte pertenece a todos». Hoy resguarda más de 2 300 obras maestras entre los siglos XIII y XX y recibe a millones de visitantes cada año frente a las fuentes de Trafalgar Square, manteniendo intacto el espíritu abierto con el que nació en 1824.', 'hero.jpg');

INSERT INTO productos (nombre, tipo, descripcion, precio, stock, imagen) VALUES
('Entrada exposición especial', 'entrada',  'Pase preferencial para exposiciones temporales y recorrido guiado multimedia por las salas principales.', 10.00, 500, 'entrada_general.jpg'),
('Entrada estudiante / joven',  'entrada',  'Acceso reducido para estudiantes y menores de 25 años a las exposiciones temporales con audioguía incluida.', 5.00, 300, 'entrada_estudiante.jpg'),
('Guía ilustrada de la colección', 'libro', 'Edición a todo color con la historia detrás de 200 obras imprescindibles del museo, planos y anécdotas.', 18.50,  40, 'guia.jpg'),
('Postal Los girasoles',        'postal',   'Impresión artística en papel texturizado de algodón con «Los girasoles» (1888) de Vincent van Gogh.', 1.50, 200, 'postal_girasoles.jpg'),
('Taza The National Gallery',   'recuerdo', 'Taza de porcelana fina con acabados dorados inspirados en los marcos clásicos de Trafalgar Square.', 9.99,  60, 'taza.jpg'),
('Bolsa de tela de algodón',    'recuerdo', 'Bolsa ecológica resistente estampada con detalles de las obras maestras de la galería.', 7.50,  80, 'bolsa.jpg');

-- Una compra de ejemplo del cliente (2 entradas + 1 postal)
INSERT INTO compras (id_usuario, fecha_visita, total, estado) VALUES
(3, '2026-12-05', 21.50, 'aprobada');

INSERT INTO detalle_compra (id_compra, id_producto, cantidad, precio_unitario) VALUES
(1, 1, 2, 10.00),
(1, 4, 1, 1.50);

INSERT INTO bitacora (accion, ip, id_usuario) VALUES
('Inicio de sesión del administrador',      '172.17.42.10', 1),
('Registro de nuevo usuario: Cliente Demo', '172.17.42.50', 3),
('Compra realizada #1',                     '172.17.42.50', 3);
