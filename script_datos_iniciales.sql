-- Script SQL para cargar datos iniciales de fuentes y colecciones
-- Ejecutar en la base de datos del agregador

-- ============================================
-- 1. INSERTAR FUENTE DINAMICA
-- ============================================
-- Endpoint: POST /api/agregacion/fuentes
-- Body: {"idExterno": 1, "tipoFuente": "DINAMICA", "path": "/api/dinamicas/fuentes"}
INSERT INTO fuente (
    id_fuente_externa,
    resource_path,
    tipoFuente,
    baseUrl,
    adapter,
    ultima_actualizacion
) VALUES (
    1,
    '/api/dinamicas/fuentes',
    'DINAMICA',
    'http://localhost:8082',
    'ADAPTER_DINAMICA',
    NULL
)
ON CONFLICT DO NOTHING; -- Si tu DB soporta esto, sino comentar esta línea

-- ============================================
-- 2. INSERTAR FUENTE ESTATICA
-- ============================================
INSERT INTO fuente (
    id_fuente_externa,
    resource_path,
    tipoFuente,
    baseUrl,
    adapter,
    ultima_actualizacion
) VALUES (
    2,
    '/api/estaticas/fuentes', -- Ajustar según tu configuración
    'ESTATICA',
    'http://localhost:8084',
    'ADAPTER_ESTATICA',
    NULL
)
ON CONFLICT DO NOTHING;

-- ============================================
-- 3. INSERTAR COLECCIÓN
-- ============================================
-- Endpoint: POST /api/agregacion/colecciones
-- Body: {"titulo": "Coleccion1", "descripcion": "Test coleccion1", 
--        "algoritmoConsenso": "MAYORIA_SIMPLE", "criterioDePertenencia": [{}],
--        "fuentes": [{"idFuente": 1, "origen": "ESTATICA"}]}
INSERT INTO "Coleccion" (
    titulo,
    descripcion,
    algoritmo_consenso,
    id_admin
) VALUES (
    'Coleccion1',
    'Test coleccion1',
    'MAYORIA_SIMPLE',
    NULL  -- Ajustar si tienes un administrador
);

-- Obtener el ID de la colección recién insertada (ajustar según tu base de datos)
-- PostgreSQL: usar RETURNING id o SELECT lastval()
-- MySQL: usar LAST_INSERT_ID()
-- En algunos casos necesitarás ejecutar esto por separado:
-- SET @coleccion_id = LAST_INSERT_ID(); -- MySQL
-- o guardar el ID manualmente en una variable

-- ============================================
-- 4. INSERTAR RELACIÓN COLECCIÓN-FUENTE
-- ============================================
-- Relacionar la colección con la fuente ESTATICA (id_fuente_externa=1)
-- NOTA: Ajustar @coleccion_id y @fuente_id según los IDs reales en tu BD
INSERT INTO coleccion_fuente (
    coleccion_id,
    fuente_id
)
SELECT 
    c.id AS coleccion_id,
    f.id AS fuente_id
FROM "Coleccion" c
CROSS JOIN fuente f
WHERE c.titulo = 'Coleccion1'
  AND f.id_fuente_externa = 1
  AND f.tipoFuente = 'ESTATICA'
  AND NOT EXISTS (
      SELECT 1 
      FROM coleccion_fuente cf 
      WHERE cf.coleccion_id = c.id 
      AND cf.fuente_id = f.id
  );

-- ============================================
-- 5. INSERTAR CRITERIO DE PERTENENCIA (opcional)
-- ============================================
-- El criterioDePertenencia viene como [{}], lo cual genera un CriterioSmoke
-- Si quieres insertar un criterio específico, descomenta y ajusta:
/*
INSERT INTO criterio_pertenencia (
    tipo_criterio,
    colecc_id
)
SELECT 
    'SMOKE',  -- o el discriminator correspondiente a CriterioSmoke
    c.id
FROM "Coleccion" c
WHERE c.titulo = 'Coleccion1'
  AND NOT EXISTS (
      SELECT 1 
      FROM criterio_pertenencia cp 
      WHERE cp.colecc_id = c.id
  );
*/

-- ============================================
-- VERIFICACIÓN
-- ============================================
-- Ejecutar estas consultas para verificar los datos insertados:

-- SELECT * FROM fuente WHERE id_fuente_externa IN (1, 2);
-- SELECT * FROM "Coleccion" WHERE titulo = 'Coleccion1';
-- SELECT cf.*, c.titulo, f.tipoFuente, f.id_fuente_externa 
-- FROM coleccion_fuente cf
-- JOIN "Coleccion" c ON cf.coleccion_id = c.id
-- JOIN fuente f ON cf.fuente_id = f.id
-- WHERE c.titulo = 'Coleccion1';

