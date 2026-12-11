package com.mycompany.mavenproject1;

import java.sql.*;
import org.json.JSONObject;

public class ValoracionDao {

    // ── Crea el registro raíz en valoraciones ────────────
    public int insertar(Valoracion v) {
        String sql = "INSERT INTO valoraciones (usuario_id, completada) VALUES (?, ?)";
        try (Connection con = Dbconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, v.getUsuarioId());
            ps.setBoolean(2, v.isCompletada());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ── Marca una valoración como completada ─────────────
    public boolean marcarCompletada(int valoracionId) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE valoraciones SET completada = 1 WHERE id = ?";
        try (Connection con = Dbconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, valoracionId);
            return ps.executeUpdate() == 1;
        }
    }

    // ── Inserta o actualiza paciente_datos ───────────────
    public void insertarPacienteDatos(PacienteDatos p, int valoracionId) throws SQLException, ClassNotFoundException {
        // Usa INSERT ... ON DUPLICATE KEY UPDATE para soportar guardado parcial
        String sql =
            "INSERT INTO paciente_datos " +
            "(valoracion_id, nombre, edad, genero, lugar_nacimiento, domicilio, " +
            " fecha_ingreso, religion, escolaridad, estado_civil, ocupacion, " +
            " dependencia_institucion, servicios_salud, cuando_acude_medico, " +
            " capaz_decisiones, responsable, lleva_tratamiento) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) " +
            "ON DUPLICATE KEY UPDATE " +
            " nombre=VALUES(nombre), edad=VALUES(edad), genero=VALUES(genero), " +
            " lugar_nacimiento=VALUES(lugar_nacimiento), domicilio=VALUES(domicilio), " +
            " fecha_ingreso=VALUES(fecha_ingreso), religion=VALUES(religion), " +
            " escolaridad=VALUES(escolaridad), estado_civil=VALUES(estado_civil), " +
            " ocupacion=VALUES(ocupacion), dependencia_institucion=VALUES(dependencia_institucion), " +
            " servicios_salud=VALUES(servicios_salud), cuando_acude_medico=VALUES(cuando_acude_medico), " +
            " capaz_decisiones=VALUES(capaz_decisiones), responsable=VALUES(responsable), " +
            " lleva_tratamiento=VALUES(lleva_tratamiento)";

        try (Connection con = Dbconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getValoracionId());
            ps.setString(2, p.getNombre());

            if (p.getEdad() != null) ps.setInt(3, p.getEdad());
            else                     ps.setNull(3, Types.TINYINT);

            ps.setString(4,  nullIfBlank(p.getGenero()));
            ps.setString(5, p.getLugarNacimiento());
            ps.setString(6, p.getDomicilio());

            if (p.getFechaIngreso() != null && !p.getFechaIngreso().isEmpty())
                ps.setDate(7, Date.valueOf(p.getFechaIngreso()));
            else
                ps.setNull(7, Types.DATE);

            ps.setString(8,  p.getReligion());
            ps.setString(9,  nullIfBlank(p.getEscolaridad()));
            ps.setString(10, nullIfBlank(p.getEstadoCivil()));
            ps.setString(11, p.getOcupacion());
            ps.setString(12, p.getDependenciaInstitucion());
            ps.setString(13, p.getServiciosSalud());
            ps.setString(14, nullIfBlank(p.getCuandoAcudeMedico()));

            if (p.getCapazDecisiones() != null) ps.setBoolean(15, p.getCapazDecisiones());
            else                                ps.setNull(15, Types.TINYINT);

            ps.setString(16, p.getResponsable());

            if (p.getLlevaTratamiento() != null) ps.setBoolean(17, p.getLlevaTratamiento());
            else                                 ps.setNull(17, Types.TINYINT);

            ps.executeUpdate();
        }
    }
    
    // ── Inserta o actualiza entorno ──────────────────────
public void insertarEntorno(entorno e) throws SQLException, ClassNotFoundException {
    String columnas = "tipo_piso, tipo_pared, tipo_techo, tipo_luz, abastecimiento_agua, " +
        "purificacion_agua, drenaje, tratamiento_basura, fauna_nociva, animales_domesticos, " +
        "num_animales, animales_vacunados";

    String insertar = "INSERT INTO entorno (valoracion_id, " + columnas + ") " +
        "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
    String actualizar = "UPDATE entorno SET tipo_piso=?, tipo_pared=?, tipo_techo=?, tipo_luz=?, " +
        "abastecimiento_agua=?, purificacion_agua=?, drenaje=?, tratamiento_basura=?, " +
        "fauna_nociva=?, animales_domesticos=?, num_animales=?, animales_vacunados=? WHERE id=?";

    try (Connection con = Dbconnection.getConnection()) {
        Integer idExistente = null;
        try (PreparedStatement buscar = con.prepareStatement(
                "SELECT id FROM entorno WHERE valoracion_id=? ORDER BY id LIMIT 1")) {
            buscar.setInt(1, e.getValoracionId());
            try (ResultSet rs = buscar.executeQuery()) {
                if (rs.next()) idExistente = rs.getInt("id");
            }
        }

        if (idExistente == null) {
            try (PreparedStatement ps = con.prepareStatement(insertar)) {
                ps.setInt(1, e.getValoracionId());
                bindEntorno(ps, e, 2);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = con.prepareStatement(actualizar)) {
                bindEntorno(ps, e, 1);
                ps.setInt(13, idExistente);
                ps.executeUpdate();
            }
        }
    }
}

private void bindEntorno(PreparedStatement ps, entorno e, int inicio) throws SQLException {
    ps.setString(inicio++, e.getTipoPiso());
    ps.setString(inicio++, e.getTipoPared());
    ps.setString(inicio++, e.getTipoTecho());
    ps.setString(inicio++, e.getTipoLuz());
    ps.setString(inicio++, e.getAbastecimientoAgua());
    ps.setString(inicio++, e.getPurificacionAgua());
    ps.setString(inicio++, e.getDrenaje());
    ps.setString(inicio++, e.getTratamientoBasura());
    ps.setString(inicio++, e.getFaunaNociva());
    ps.setString(inicio++, e.getAnimalesDomesticos());
    ps.setString(inicio++, nullIfBlank(e.getNumAnimales()));
    ps.setString(inicio, nullIfBlank(e.getAnimalesVacunados()));
}

public void insertarPatronVida(PatronVida p) throws SQLException, ClassNotFoundException {
    String columnas =
        "relacion_familiar, ingreso_economico, dependencia_economica, estado_nutricional, " +
        "cabello, mucosas, piel, labios, encias, nariz_orejas, unas, sistema_oseo, estado_general, " +
        "kg_subidos, kg_perdidos, dentadura, guisa_alimentos, problema_cavidad_oral, " +
        "problema_dental_comer, problema_digestion, alimentos_puede_comer, desayuno, comida, cena, " +
        "cepillado_dientes, bano, cambio_ropa, lavado_manos, enfermedad_presente, tiene_tratamiento";

    String insertar = "INSERT INTO patron_vida (valoracion_id, " + columnas + ") VALUES (" +
        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    String actualizar = "UPDATE patron_vida SET " +
        "relacion_familiar=?, ingreso_economico=?, dependencia_economica=?, estado_nutricional=?, " +
        "cabello=?, mucosas=?, piel=?, labios=?, encias=?, nariz_orejas=?, unas=?, sistema_oseo=?, estado_general=?, " +
        "kg_subidos=?, kg_perdidos=?, dentadura=?, guisa_alimentos=?, problema_cavidad_oral=?, " +
        "problema_dental_comer=?, problema_digestion=?, alimentos_puede_comer=?, desayuno=?, comida=?, cena=?, " +
        "cepillado_dientes=?, bano=?, cambio_ropa=?, lavado_manos=?, enfermedad_presente=?, tiene_tratamiento=? " +
        "WHERE id=?";

    try (Connection con = Dbconnection.getConnection()) {
        Integer idExistente = null;
        try (PreparedStatement buscar = con.prepareStatement(
                "SELECT id FROM patron_vida WHERE valoracion_id=? ORDER BY id LIMIT 1")) {
            buscar.setInt(1, p.getValoracionId());
            try (ResultSet rs = buscar.executeQuery()) {
                if (rs.next()) idExistente = rs.getInt("id");
            }
        }

        if (idExistente == null) {
            try (PreparedStatement ps = con.prepareStatement(insertar)) {
                ps.setInt(1, p.getValoracionId());
                bindPatronVida(ps, p, 2);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = con.prepareStatement(actualizar)) {
                bindPatronVida(ps, p, 1);
                ps.setInt(31, idExistente);
                ps.executeUpdate();
            }
        }
    }
}

private void bindPatronVida(PreparedStatement ps, PatronVida p, int inicio) throws SQLException {
    ps.setString(inicio++, nullIfBlank(p.getRelacionFamiliar()));
    ps.setString(inicio++, nullIfBlank(p.getIngresoEconomico()));
    ps.setString(inicio++, nullIfBlank(p.getDependenciaEconomica()));
    ps.setString(inicio++, nullIfBlank(p.getEstadoNutricional()));
    ps.setString(inicio++, nullIfBlank(p.getCabello()));
    ps.setString(inicio++, nullIfBlank(p.getMucosas()));
    ps.setString(inicio++, nullIfBlank(p.getPiel()));
    ps.setString(inicio++, nullIfBlank(p.getLabios()));
    ps.setString(inicio++, nullIfBlank(p.getEncias()));
    ps.setString(inicio++, nullIfBlank(p.getNarizOrejas()));
    ps.setString(inicio++, nullIfBlank(p.getUnas()));
    ps.setString(inicio++, nullIfBlank(p.getSistemaOseo()));
    ps.setString(inicio++, nullIfBlank(p.getEstadoGeneral()));
    ps.setString(inicio++, nullIfBlank(p.getKgSubidos()));
    ps.setString(inicio++, nullIfBlank(p.getKgPerdidos()));
    ps.setString(inicio++, nullIfBlank(p.getDentadura()));
    ps.setString(inicio++, nullIfBlank(p.getGuisaAlimentos()));
    ps.setString(inicio++, nullIfBlank(p.getProblemaCavidadOral()));
    ps.setString(inicio++, nullIfBlank(p.getProblemaDentalComer()));
    ps.setString(inicio++, nullIfBlank(p.getProblemaDigestion()));
    ps.setString(inicio++, nullIfBlank(p.getAlimentosPuedeComer()));
    ps.setString(inicio++, p.getDesayuno());
    ps.setString(inicio++, p.getComida());
    ps.setString(inicio++, p.getCena());
    ps.setString(inicio++, nullIfBlank(p.getCepilladoDientes()));
    ps.setString(inicio++, nullIfBlank(p.getBano()));
    ps.setString(inicio++, nullIfBlank(p.getCambioRopa()));
    ps.setString(inicio++, p.getLavadoManos());
    ps.setString(inicio++, nullIfBlank(p.getEnfermedadPresente()));
    ps.setString(inicio, nullIfBlank(p.getTieneTratamiento()));
}

public void insertarKatz(int valoracionId, int[] respuestas, int puntaje,
                         String interpretacion) throws SQLException, ClassNotFoundException {
    String[] columnas = {"bano", "vestido", "uso_wc", "movilidad", "continencia", "alimentacion"};
    try (Connection con = Dbconnection.getConnection()) {
        Integer idExistente = null;
        try (PreparedStatement buscar = con.prepareStatement(
                "SELECT id FROM katz WHERE valoracion_id=? ORDER BY id LIMIT 1")) {
            buscar.setInt(1, valoracionId);
            try (ResultSet rs = buscar.executeQuery()) {
                if (rs.next()) idExistente = rs.getInt("id");
            }
        }

        if (idExistente == null) {
            String sql = "INSERT INTO katz (valoracion_id, bano, vestido, uso_wc, movilidad, " +
                "continencia, alimentacion, puntaje_total, interpretacion) VALUES (?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, valoracionId);
                for (int i = 0; i < respuestas.length; i++) ps.setInt(i + 2, respuestas[i]);
                ps.setInt(8, puntaje);
                ps.setString(9, interpretacion);
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE katz SET bano=?, vestido=?, uso_wc=?, movilidad=?, continencia=?, " +
                "alimentacion=?, puntaje_total=?, interpretacion=? WHERE id=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (int i = 0; i < respuestas.length; i++) ps.setInt(i + 1, respuestas[i]);
                ps.setInt(7, puntaje);
                ps.setString(8, interpretacion);
                ps.setInt(9, idExistente);
                ps.executeUpdate();
            }
        }
    }
}

    // ── Mapeo interno ─────────────────────────────────────
    private Valoracion mapear(ResultSet rs) throws SQLException {
        Valoracion v = new Valoracion();
        v.setId(rs.getInt("id"));
        v.setUsuarioId(rs.getInt("usuario_id"));
        v.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        v.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
        v.setCompletada(rs.getBoolean("completada"));
        return v;
    }
    
    public JSONObject obtenerDatosGuardados(int valoracionId) {
    JSONObject out = new JSONObject();
    try (Connection con = Dbconnection.getConnection()) {

        // paciente_datos
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM paciente_datos WHERE valoracion_id=?")) {
            ps.setInt(1, valoracionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.put("nombrePaciente",   rs.getString("nombre"));
                out.put("edadPaciente",     rs.getObject("edad"));
                out.put("generoPaciente",   rs.getString("genero"));
                out.put("lugarNacimiento",  rs.getString("lugar_nacimiento"));
                out.put("domicilio",        rs.getString("domicilio"));
                out.put("fechaIngreso",     rs.getString("fecha_ingreso"));
                out.put("religion",         rs.getString("religion"));
                out.put("escolaridad",      rs.getString("escolaridad"));
                out.put("estadoCivil",      rs.getString("estado_civil"));
                out.put("ocupacion",        rs.getString("ocupacion"));
                out.put("dependencia",      rs.getString("dependencia_institucion"));
                out.put("serviciosSalud",   new org.json.JSONArray(rs.getString("servicios_salud") != null ? rs.getString("servicios_salud") : "[]"));
                out.put("cuandoAcude",      rs.getString("cuando_acude_medico"));
                out.put("capazDecisiones",  rs.getObject("capaz_decisiones"));
                out.put("responsable",      rs.getString("responsable"));
                out.put("llevaTratamiento", rs.getObject("lleva_tratamiento"));
            }
        }

        // entorno
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM entorno WHERE valoracion_id=?")) {
            ps.setInt(1, valoracionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String[] jsonCols = {"tipo_piso","tipo_pared","tipo_techo","tipo_luz",
                    "abastecimiento_agua","purificacion_agua","drenaje","tratamiento_basura",
                    "fauna_nociva","animales_domesticos"};
                String[] jsKeys   = {"tipoPiso","tipoPared","tipoTecho","tipoLuz",
                    "abastecimientoAgua","purificacionAgua","drenaje","tratamientoBasura",
                    "faunaNociva","animalesDomesticos"};
                for (int i = 0; i < jsonCols.length; i++) {
                    String raw = rs.getString(jsonCols[i]);
                    out.put(jsKeys[i], new org.json.JSONArray(raw != null ? raw : "[]"));
                }
                out.put("numAnimales",       rs.getString("num_animales"));
                out.put("animalesVacunados", rs.getString("animales_vacunados"));
            }
        }

        // patron_vida
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM patron_vida WHERE valoracion_id=?")) {
            ps.setInt(1, valoracionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.put("relacionFamiliar",    rs.getString("relacion_familiar"));
                out.put("ingresoEconomico",    rs.getString("ingreso_economico"));
                out.put("dependenciaEconomica",rs.getString("dependencia_economica"));
                out.put("estadoNutricional",   rs.getString("estado_nutricional"));
                out.put("cabello",  rs.getString("cabello"));
                out.put("mucosas",  rs.getString("mucosas"));
                out.put("piel",     rs.getString("piel"));
                out.put("labios",   rs.getString("labios"));
                out.put("encias",   rs.getString("encias"));
                out.put("narizOrejas",  rs.getString("nariz_orejas"));
                out.put("unas",         rs.getString("unas"));
                out.put("sistemaOseo",  rs.getString("sistema_oseo"));
                out.put("estadoGeneral",rs.getString("estado_general"));
                out.put("kgSubidos",    rs.getString("kg_subidos"));
                out.put("kgPerdidos",   rs.getString("kg_perdidos"));
                out.put("dentadura",    rs.getString("dentadura"));
                out.put("guisaAlimentos",       rs.getString("guisa_alimentos"));
                out.put("problemaCavidad",      rs.getString("problema_cavidad_oral"));
                out.put("problemaDental",       rs.getString("problema_dental_comer"));
                out.put("problemaDigestion",    rs.getString("problema_digestion"));
                out.put("alimentosPuedeComer",  rs.getString("alimentos_puede_comer"));
                String[] jsonCols2 = {"desayuno","comida","cena","lavado_manos"};
                String[] jsKeys2   = {"desayuno","comida","cena","lavadoManos"};
                for (int i = 0; i < jsonCols2.length; i++) {
                    String raw = rs.getString(jsonCols2[i]);
                    out.put(jsKeys2[i], new org.json.JSONArray(raw != null ? raw : "[]"));
                }
                out.put("cepillado",        rs.getString("cepillado_dientes"));
                out.put("bano",             rs.getString("bano"));
                out.put("cambioRopa",       rs.getString("cambio_ropa"));
                out.put("enfermedadPresente",rs.getString("enfermedad_presente"));
                out.put("tieneTratamiento", rs.getString("tiene_tratamiento"));
            }
        }
        
                // Detectar siguiente sección sin completar
        int seccionActual = 0;
        if (out.has("tipoPiso")) seccionActual = 2;
        out.put("seccionActual", seccionActual);
    } catch (Exception e) { e.printStackTrace(); return null; }
    return out;
}
    
    private String nullIfBlank(String s) {
    return (s == null || s.trim().isEmpty()) ? null : s.trim();
}
}


