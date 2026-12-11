package com.mycompany.mavenproject1;

import java.io.BufferedReader;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.json.JSONObject;

@WebServlet("/api/valoraciones/seccion")
public class ValoracionesSeccionServlet extends HttpServlet {

    private final ValoracionDao dao = new ValoracionDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");
        JSONObject respuesta = new JSONObject();

        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = req.getReader()) {
                String linea;
                while ((linea = br.readLine()) != null) sb.append(linea);
            }

            JSONObject json = new JSONObject(sb.toString());
            int valoracionId = json.getInt("valoracionId");
            int seccion = json.getInt("seccion");

            if (valoracionId <= 0) {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                throw new IllegalArgumentException("ID de valoración inválido.");
            }

            switch (seccion) {
                case 1:
                    guardarEntorno(json);
                    guardarPatronVida(json);
                    break;
                case 6:
                    guardarKatz(json, valoracionId);
                    break;
                default:
                    res.setStatus(HttpServletResponse.SC_NOT_IMPLEMENTED);
                    throw new IllegalArgumentException(
                        "El guardado de esta sección todavía no está implementado."
                    );
            }

            respuesta.put("ok", true);
            respuesta.put("mensaje", "Sección guardada correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            if (res.getStatus() < 400) res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            respuesta.put("ok", false);
            respuesta.put("mensaje", e.getMessage() == null ? "No se pudo guardar la sección." : e.getMessage());
        }

        res.getWriter().print(respuesta.toString());
    }

    private void guardarEntorno(JSONObject json) throws Exception {
        entorno e = new entorno();
        e.setValoracionId(json.getInt("valoracionId"));
        e.setTipoPiso(json.getJSONArray("tipoPiso").toString());
        e.setTipoPared(json.getJSONArray("tipoPared").toString());
        e.setTipoTecho(json.getJSONArray("tipoTecho").toString());
        e.setTipoLuz(json.getJSONArray("tipoLuz").toString());
        e.setAbastecimientoAgua(json.getJSONArray("abastecimientoAgua").toString());
        e.setPurificacionAgua(json.getJSONArray("purificacionAgua").toString());
        e.setDrenaje(json.getJSONArray("drenaje").toString());
        e.setTratamientoBasura(json.getJSONArray("tratamientoBasura").toString());
        e.setFaunaNociva(json.getJSONArray("faunaNociva").toString());
        e.setAnimalesDomesticos(json.getJSONArray("animalesDomesticos").toString());
        e.setNumAnimales(json.optString("numAnimales", null));
        e.setAnimalesVacunados(json.optString("animalesVacunados", null));
        dao.insertarEntorno(e);
    }

    private void guardarPatronVida(JSONObject json) throws Exception {
        PatronVida p = new PatronVida();
        p.setValoracionId(json.getInt("valoracionId"));
        p.setRelacionFamiliar(json.optString("relacionFamiliar"));
        p.setIngresoEconomico(json.optString("ingresoEconomico"));
        p.setDependenciaEconomica(json.optString("dependenciaEconomica"));
        p.setEstadoNutricional(json.optString("estadoNutricional"));
        p.setCabello(json.optString("cabello"));
        p.setMucosas(json.optString("mucosas"));
        p.setPiel(json.optString("piel"));
        p.setLabios(json.optString("labios"));
        p.setEncias(json.optString("encias"));
        p.setNarizOrejas(json.optString("narizOrejas"));
        p.setUnas(json.optString("unas"));
        p.setSistemaOseo(json.optString("sistemaOseo"));
        p.setEstadoGeneral(json.optString("estadoGeneral"));
        p.setKgSubidos(json.optString("kgSubidos"));
        p.setKgPerdidos(json.optString("kgPerdidos"));
        p.setDentadura(json.optString("dentadura"));
        p.setGuisaAlimentos(json.optString("guisaAlimentos"));
        p.setProblemaCavidadOral(json.optString("problemaCavidadOral"));
        p.setProblemaDentalComer(json.optString("problemaDentalComer"));
        p.setProblemaDigestion(json.optString("problemaDigestion"));
        p.setAlimentosPuedeComer(json.optString("alimentosPuedeComer"));
        p.setDesayuno(json.getJSONArray("desayuno").toString());
        p.setComida(json.getJSONArray("comida").toString());
        p.setCena(json.getJSONArray("cena").toString());
        p.setCepilladoDientes(json.optString("cepilladoDientes"));
        p.setBano(json.optString("bano"));
        p.setCambioRopa(json.optString("cambioRopa"));
        p.setLavadoManos(json.getJSONArray("lavadoManos").toString());
        p.setEnfermedadPresente(json.optString("enfermedadPresente"));
        p.setTieneTratamiento(json.optString("tieneTratamiento"));
        dao.insertarPatronVida(p);
    }

    private void guardarKatz(JSONObject json, int valoracionId) throws Exception {
        String[] campos = {"katz0", "katz1", "katz2", "katz3", "katz4", "katz5"};
        int[] respuestas = new int[campos.length];
        int puntaje = 0;

        for (int i = 0; i < campos.length; i++) {
            if (!json.has(campos[i]) || json.isNull(campos[i])) {
                throw new IllegalArgumentException("Falta responder una actividad del Índice Katz.");
            }
            respuestas[i] = json.getInt(campos[i]);
            if (respuestas[i] != 0 && respuestas[i] != 1) {
                throw new IllegalArgumentException("Respuesta inválida en el Índice Katz.");
            }
            puntaje += respuestas[i];
        }

        String interpretacion;
        if (puntaje == 0) interpretacion = "Independiente";
        else if (puntaje <= 2) interpretacion = "Dependencia leve";
        else interpretacion = "Dependencia severa";

        dao.insertarKatz(valoracionId, respuestas, puntaje, interpretacion);
    }
}
