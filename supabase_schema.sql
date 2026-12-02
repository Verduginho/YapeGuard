-- ============================================================================
-- YapeGuard Pro - Esquema Completo para Supabase (PostgreSQL + Realtime + RPC)
-- Ejecutar íntegramente en el SQL Editor de Supabase (idempotente).
-- ============================================================================

-- 1. Extensiones requeridas
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. Tabla de Tiendas / Configuración del Jefe (incluye configuración TTS global)
CREATE TABLE IF NOT EXISTS public.tiendas (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre_comercial TEXT NOT NULL,
    ruc_o_alias TEXT DEFAULT '',
    monto_minimo_alerta NUMERIC(10, 2) NOT NULL DEFAULT 1.00,
    monto_alto_alerta NUMERIC(10, 2) NOT NULL DEFAULT 100.00,
    regex_personalizado TEXT DEFAULT '',
    -- Configuración centralizada de Altavoz TTS (solo el Jefe puede modificarla)
    tts_habilitado BOOLEAN NOT NULL DEFAULT TRUE,
    tts_en_jefe BOOLEAN NOT NULL DEFAULT TRUE,
    tts_repeticiones INTEGER NOT NULL DEFAULT 2,
    tts_intervalo_seg INTEGER NOT NULL DEFAULT 2,
    tts_velocidad REAL NOT NULL DEFAULT 0.94,
    tts_tono REAL NOT NULL DEFAULT 0.98,
    tts_volumen_auto BOOLEAN NOT NULL DEFAULT TRUE,
    tts_volumen_porcentaje INTEGER NOT NULL DEFAULT 95,
    tts_timbre TEXT NOT NULL DEFAULT 'ARPEGIO_CRISTALINO',
    tts_perfil_voz TEXT NOT NULL DEFAULT 'SOFIA_EJECUTIVA',
    tts_voz_nombre TEXT DEFAULT '',
    tts_plantilla TEXT NOT NULL DEFAULT 'Pago confirmado... {monto} soles... enviado por {nombre}.',
    tts_plantilla_alerta TEXT NOT NULL DEFAULT 'Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante.',
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Migración idempotente si la tabla tiendas ya existía de una versión anterior
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_habilitado BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_en_jefe BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_repeticiones INTEGER NOT NULL DEFAULT 2;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_intervalo_seg INTEGER NOT NULL DEFAULT 2;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_velocidad REAL NOT NULL DEFAULT 0.94;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_tono REAL NOT NULL DEFAULT 0.98;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_volumen_auto BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_volumen_porcentaje INTEGER NOT NULL DEFAULT 95;
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_timbre TEXT NOT NULL DEFAULT 'ARPEGIO_CRISTALINO';
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_perfil_voz TEXT NOT NULL DEFAULT 'SOFIA_EJECUTIVA';
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_voz_nombre TEXT DEFAULT '';
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_plantilla TEXT NOT NULL DEFAULT 'Pago confirmado... {monto} soles... enviado por {nombre}.';
ALTER TABLE public.tiendas ADD COLUMN IF NOT EXISTS tts_plantilla_alerta TEXT NOT NULL DEFAULT 'Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante.';

-- 3. Tabla de Usuarios de la App (Jefes y Empleados sin cierre de sesión en Auth)
CREATE TABLE IF NOT EXISTS public.usuarios_app (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tienda_id UUID NOT NULL REFERENCES public.tiendas(id) ON DELETE CASCADE,
    jefe_id UUID REFERENCES public.usuarios_app(id) ON DELETE SET NULL,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    nombre_completo TEXT NOT NULL,
    rol TEXT NOT NULL CHECK (rol IN ('JEFE', 'EMPLEADO')),
    caja_asignada TEXT NOT NULL DEFAULT 'Caja Principal',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    en_linea BOOLEAN NOT NULL DEFAULT FALSE,
    ultimo_latido TIMESTAMPTZ DEFAULT NOW(),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_usuarios_tienda_rol ON public.usuarios_app(tienda_id, rol);
CREATE INDEX IF NOT EXISTS idx_usuarios_username ON public.usuarios_app(LOWER(username));

-- 4. Tabla de Categorías de Transacción
CREATE TABLE IF NOT EXISTS public.categorias_transaccion (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tienda_id UUID NOT NULL REFERENCES public.tiendas(id) ON DELETE CASCADE,
    nombre TEXT NOT NULL,
    color_hex TEXT NOT NULL DEFAULT '#2DD4BF',
    icono_nombre TEXT NOT NULL DEFAULT 'storefront',
    es_sistema BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_categorias_tienda ON public.categorias_transaccion(tienda_id);

-- 5. Tabla de Pagos Yape Interceptados y Auditados
CREATE TABLE IF NOT EXISTS public.pagos_yape (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tienda_id UUID NOT NULL REFERENCES public.tiendas(id) ON DELETE CASCADE,
    nombre_pagador TEXT NOT NULL,
    monto NUMERIC(10, 2) NOT NULL,
    codigo_seguridad TEXT,
    texto_notificacion_raw TEXT NOT NULL,
    categoria_id UUID REFERENCES public.categorias_transaccion(id) ON DELETE SET NULL,
    nivel_riesgo TEXT NOT NULL DEFAULT 'SEGURO' CHECK (
        nivel_riesgo IN (
            'SEGURO',
            'SOSPECHOSO_MONTO_BAJO',
            'MONTO_ALTO',
            'POSIBLE_DUPLICADO',
            'PRUEBA_SISTEMA'
        )
    ),
    estado_atencion TEXT NOT NULL DEFAULT 'PENDIENTE' CHECK (
        estado_atencion IN (
            'PENDIENTE',
            'VERIFICADO_DESPACHADO',
            'OBSERVADO_FRAUDE'
        )
    ),
    atendido_por_id UUID REFERENCES public.usuarios_app(id) ON DELETE SET NULL,
    atendido_por_nombre TEXT,
    nota_empleado TEXT,
    anunciado_altavoz BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_hora TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_pagos_tienda_fecha ON public.pagos_yape(tienda_id, fecha_hora DESC);
CREATE INDEX IF NOT EXISTS idx_pagos_riesgo ON public.pagos_yape(tienda_id, nivel_riesgo);
CREATE INDEX IF NOT EXISTS idx_pagos_estado ON public.pagos_yape(tienda_id, estado_atencion);

-- ============================================================================
-- 6. FUNCIONES RPC DE SEGURIDAD Y GESTIÓN (SECURITY DEFINER)
-- ============================================================================

CREATE OR REPLACE FUNCTION public.fn_registrar_jefe_inicial(
    p_nombre TEXT,
    p_username TEXT,
    p_password TEXT,
    p_nombre_tienda TEXT,
    p_ruc_o_alias TEXT DEFAULT ''
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_tienda_id UUID;
    v_jefe_id UUID;
    v_username_clean TEXT;
BEGIN
    v_username_clean := LOWER(TRIM(p_username));

    IF LENGTH(TRIM(p_nombre)) < 2 OR LENGTH(v_username_clean) < 3 OR LENGTH(p_password) < 4 THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Datos inválidos: usuario mín. 3 caracteres y clave mín. 4.');
    END IF;

    IF EXISTS (SELECT 1 FROM public.usuarios_app WHERE LOWER(username) = v_username_clean) THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'El nombre de usuario ya está registrado.');
    END IF;

    INSERT INTO public.tiendas (nombre_comercial, ruc_o_alias)
    VALUES (TRIM(p_nombre_tienda), COALESCE(TRIM(p_ruc_o_alias), ''))
    RETURNING id INTO v_tienda_id;

    INSERT INTO public.usuarios_app (
        tienda_id, jefe_id, username, password_hash, nombre_completo, rol, caja_asignada, activo, en_linea, ultimo_latido
    )
    VALUES (
        v_tienda_id, NULL, v_username_clean, crypt(p_password, gen_salt('bf'::text)),
        TRIM(p_nombre), 'JEFE', 'Administración Central', TRUE, TRUE, NOW()
    )
    RETURNING id INTO v_jefe_id;

    INSERT INTO public.categorias_transaccion (tienda_id, nombre, color_hex, icono_nombre, es_sistema) VALUES
        (v_tienda_id, 'Venta Mostrador', '#2DD4BF', 'storefront', TRUE),
        (v_tienda_id, 'Delivery', '#A855F7', 'delivery_dining', TRUE),
        (v_tienda_id, 'Abarrotes', '#10B981', 'shopping_basket', TRUE),
        (v_tienda_id, 'Bebidas', '#38BDF8', 'local_cafe', TRUE),
        (v_tienda_id, 'Servicio', '#F5D08A', 'build', TRUE),
        (v_tienda_id, 'Pago Sospechoso', '#FB7185', 'warning', TRUE);

    RETURN jsonb_build_object(
        'ok', TRUE,
        'usuario', (SELECT row_to_json(u.*) FROM (
            SELECT id, tienda_id, jefe_id, username, nombre_completo, rol, caja_asignada, activo, en_linea, ultimo_latido, creado_en
            FROM public.usuarios_app WHERE id = v_jefe_id
        ) u),
        'tienda', (SELECT row_to_json(t.*) FROM public.tiendas t WHERE t.id = v_tienda_id)
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_login_usuario(
    p_username TEXT,
    p_password TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_user RECORD;
    v_tienda RECORD;
BEGIN
    SELECT * INTO v_user
    FROM public.usuarios_app
    WHERE LOWER(username) = LOWER(TRIM(p_username))
    LIMIT 1;

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Usuario o contraseña incorrectos.');
    END IF;

    IF v_user.password_hash <> crypt(p_password, v_user.password_hash) THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Usuario o contraseña incorrectos.');
    END IF;

    IF v_user.activo IS NOT TRUE THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Tu acceso fue pausado o bloqueado por el Jefe.');
    END IF;

    UPDATE public.usuarios_app
    SET en_linea = TRUE, ultimo_latido = NOW()
    WHERE id = v_user.id;

    SELECT * INTO v_tienda FROM public.tiendas WHERE id = v_user.tienda_id;

    RETURN jsonb_build_object(
        'ok', TRUE,
        'usuario', jsonb_build_object(
            'id', v_user.id,
            'tienda_id', v_user.tienda_id,
            'jefe_id', v_user.jefe_id,
            'username', v_user.username,
            'nombre_completo', v_user.nombre_completo,
            'rol', v_user.rol,
            'caja_asignada', v_user.caja_asignada,
            'activo', v_user.activo,
            'en_linea', TRUE,
            'ultimo_latido', NOW(),
            'creado_en', v_user.creado_en
        ),
        'tienda', row_to_json(v_tienda)
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_crear_empleado(
    p_jefe_id UUID,
    p_tienda_id UUID,
    p_nombre TEXT,
    p_username TEXT,
    p_password TEXT,
    p_caja TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_jefe RECORD;
    v_emp_id UUID;
    v_username_clean TEXT;
BEGIN
    SELECT * INTO v_jefe
    FROM public.usuarios_app
    WHERE id = p_jefe_id AND tienda_id = p_tienda_id AND rol = 'JEFE' AND activo = TRUE;

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'No autorizado: solo el Jefe activo puede crear empleados.');
    END IF;

    v_username_clean := LOWER(TRIM(p_username));
    IF EXISTS (SELECT 1 FROM public.usuarios_app WHERE LOWER(username) = v_username_clean) THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Ese usuario ya existe en el sistema.');
    END IF;

    INSERT INTO public.usuarios_app (
        tienda_id, jefe_id, username, password_hash, nombre_completo, rol, caja_asignada, activo, en_linea
    )
    VALUES (
        p_tienda_id, p_jefe_id, v_username_clean, crypt(p_password, gen_salt('bf'::text)),
        TRIM(p_nombre), 'EMPLEADO', COALESCE(NULLIF(TRIM(p_caja), ''), 'Caja Principal'), TRUE, FALSE
    )
    RETURNING id INTO v_emp_id;

    RETURN jsonb_build_object(
        'ok', TRUE,
        'empleado', (SELECT row_to_json(u.*) FROM (
            SELECT id, tienda_id, jefe_id, username, nombre_completo, rol, caja_asignada, activo, en_linea, ultimo_latido, creado_en
            FROM public.usuarios_app WHERE id = v_emp_id
        ) u)
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_editar_empleado(
    p_jefe_id UUID,
    p_empleado_id UUID,
    p_nombre TEXT,
    p_username TEXT,
    p_caja TEXT,
    p_nueva_password TEXT DEFAULT NULL
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_jefe RECORD;
    v_username_clean TEXT;
BEGIN
    SELECT * INTO v_jefe FROM public.usuarios_app WHERE id = p_jefe_id AND rol = 'JEFE' AND activo = TRUE;
    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Solo el Jefe puede editar empleados.');
    END IF;

    v_username_clean := LOWER(TRIM(p_username));
    IF EXISTS (
        SELECT 1 FROM public.usuarios_app
        WHERE LOWER(username) = v_username_clean AND id <> p_empleado_id
    ) THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'El nombre de usuario ya está en uso por otra cuenta.');
    END IF;

    UPDATE public.usuarios_app
    SET
        nombre_completo = TRIM(p_nombre),
        username = v_username_clean,
        caja_asignada = TRIM(p_caja),
        password_hash = CASE
            WHEN p_nueva_password IS NOT NULL AND LENGTH(TRIM(p_nueva_password)) >= 4
            THEN crypt(TRIM(p_nueva_password), gen_salt('bf'::text))
            ELSE password_hash
        END
    WHERE id = p_empleado_id AND tienda_id = v_jefe.tienda_id AND rol = 'EMPLEADO';

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Empleado no encontrado en tu tienda.');
    END IF;

    RETURN jsonb_build_object('ok', TRUE);
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_cambiar_estado_empleado(
    p_jefe_id UUID,
    p_empleado_id UUID,
    p_activo BOOLEAN
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_jefe RECORD;
BEGIN
    SELECT * INTO v_jefe FROM public.usuarios_app WHERE id = p_jefe_id AND rol = 'JEFE' AND activo = TRUE;
    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Operación permitida solo al Jefe.');
    END IF;

    UPDATE public.usuarios_app
    SET activo = p_activo,
        en_linea = CASE WHEN p_activo = FALSE THEN FALSE ELSE en_linea END
    WHERE id = p_empleado_id AND tienda_id = v_jefe.tienda_id AND rol = 'EMPLEADO';

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Empleado no encontrado.');
    END IF;

    RETURN jsonb_build_object('ok', TRUE);
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_eliminar_empleado(
    p_jefe_id UUID,
    p_empleado_id UUID
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_jefe RECORD;
BEGIN
    SELECT * INTO v_jefe FROM public.usuarios_app WHERE id = p_jefe_id AND rol = 'JEFE' AND activo = TRUE;
    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Operación permitida solo al Jefe.');
    END IF;

    DELETE FROM public.usuarios_app
    WHERE id = p_empleado_id AND tienda_id = v_jefe.tienda_id AND rol = 'EMPLEADO';

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'error', 'Empleado no encontrado.');
    END IF;

    RETURN jsonb_build_object('ok', TRUE);
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_heartbeat_usuario(
    p_usuario_id UUID,
    p_en_linea BOOLEAN DEFAULT TRUE
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_activo BOOLEAN;
BEGIN
    UPDATE public.usuarios_app
    SET en_linea = p_en_linea, ultimo_latido = NOW()
    WHERE id = p_usuario_id
    RETURNING activo INTO v_activo;

    IF NOT FOUND THEN
        RETURN jsonb_build_object('ok', FALSE, 'existe', FALSE, 'activo', FALSE);
    END IF;

    RETURN jsonb_build_object('ok', TRUE, 'existe', TRUE, 'activo', v_activo);
END;
$$;

-- ============================================================================
-- 7. SEGURIDAD RLS Y CONFIGURACIÓN REALTIME
-- ============================================================================

ALTER TABLE public.tiendas ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.usuarios_app ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categorias_transaccion ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pagos_yape ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "tiendas_all_policy" ON public.tiendas;
CREATE POLICY "tiendas_all_policy" ON public.tiendas FOR ALL USING (TRUE) WITH CHECK (TRUE);

DROP POLICY IF EXISTS "usuarios_select_policy" ON public.usuarios_app;
CREATE POLICY "usuarios_select_policy" ON public.usuarios_app FOR SELECT USING (TRUE);

DROP POLICY IF EXISTS "categorias_all_policy" ON public.categorias_transaccion;
CREATE POLICY "categorias_all_policy" ON public.categorias_transaccion FOR ALL USING (TRUE) WITH CHECK (TRUE);

DROP POLICY IF EXISTS "pagos_all_policy" ON public.pagos_yape;
CREATE POLICY "pagos_all_policy" ON public.pagos_yape FOR ALL USING (TRUE) WITH CHECK (TRUE);

ALTER TABLE public.tiendas REPLICA IDENTITY FULL;
ALTER TABLE public.pagos_yape REPLICA IDENTITY FULL;
ALTER TABLE public.usuarios_app REPLICA IDENTITY FULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables
        WHERE pubname = 'supabase_realtime' AND tablename = 'tiendas'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.tiendas;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables
        WHERE pubname = 'supabase_realtime' AND tablename = 'pagos_yape'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.pagos_yape;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables
        WHERE pubname = 'supabase_realtime' AND tablename = 'usuarios_app'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.usuarios_app;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_publication_tables
        WHERE pubname = 'supabase_realtime' AND tablename = 'categorias_transaccion'
    ) THEN
        ALTER PUBLICATION supabase_realtime ADD TABLE public.categorias_transaccion;
    END IF;
END $$;
