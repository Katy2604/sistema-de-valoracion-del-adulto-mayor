// =============================================
// ESTADO GLOBAL DE LA VALORACIÓN
// =============================================
var valoracionId = null; // Se llena al guardar sección 1

// =============================================
// RECOLECTORES DE DATOS POR SECCIÓN
// =============================================

function recolectarSeccion0() {
  return {
    nombrePaciente:   val('nombrePaciente'),
    edadPaciente:     val('edadPaciente'),
    generoPaciente:   val('generoPaciente'),
    lugarNacimiento:  val('lugarNacimiento'),
    domicilio:        val('domicilio'),
    fechaIngreso:     val('fechaIngreso'),
    religion:         val('religion'),
    escolaridad:      val('escolaridad'),
    estadoCivil:      val('estadoCivil'),
    ocupacion:        val('ocupacion'),
    dependencia:      val('dependencia'),
    cuandoAcude:      val('cuandoAcude'),
    capazDecisiones:  val('capazDecisiones'),
    responsable:      val('responsable'),
    llevaTratamiento: val('llevaTratamiento'),
    serviciosSalud:   chks('serviciosSalud')
  };
}

function recolectarSeccion1() {
  return {
    tipoPiso:           chks('tipoPiso'),
    tipoPared:          chks('tipoPared'),
    tipoTecho:          chks('tipoTecho'),
    tipoLuz:            chks('tipoLuz'),
    abastecimientoAgua: chks('abastecimientoAgua'),
    purificacionAgua:   chks('purificacionAgua'),
    drenaje:            chks('drenaje'),
    tratamientoBasura:  chks('tratamientoBasura'),
    faunaNociva:        chks('faunaNociva'),
    animalesDomesticos: chks('animalesDomesticos'),

    numAnimales:        val('numAnimales'),
    animalesVacunados:  val('animalesVacunados'), 
    relacionFamiliar: val('relacionFamiliar'),
        ingresoEconomico: val('ingresoEconomico'),
        dependenciaEconomica: val('dependenciaEconomica'),

        estadoNutricional: radio('nutricional'),
        
        peso: val('peso'),
        talla: val('talla'),
        imc: val('imc'),

        cabello: val('cabello'),
        mucosas: val('mucosas'),
        piel: val('piel'),
        labios: val('labios'),
        encias: val('encias'),
        narizOrejas: val('narizOrejas'),
        unas: val('unas'),
        sistemaOseo: val('sistemaOseo'),
        estadoGeneral: val('estadoGeneral'),

        kgSubidos: val('kgSubidos'),
        kgPerdidos: val('kgPerdidos'),

        dentadura: val('dentadura'),
        guisaAlimentos: val('guisaAlimentos'),

        problemaCavidadOral: val('problemaCavidad'),
        problemaDentalComer: val('problemaDental'),
        problemaDigestion: val('problemaDigestion'),

        alimentosPuedeComer: val('alimentosPuedeComer'),

        desayuno: chks('desayuno'),
        comida: chks('comida'),
        cena: chks('cena'),

        cepilladoDientes: val('cepillado'),
        bano: val('bano'),
        cambioRopa: val('cambioRopa'),

        lavadoManos: chks('lavadoManos'),

        enfermedadPresente: val('enfermedadPresente'),
        tieneTratamiento: val('tieneTratamiento')
  };
}

function recolectarSeccion2() { return { seccion: 2 }; }
function recolectarSeccion3() { return { seccion: 3 }; }
function recolectarSeccion4() { return { seccion: 4 }; }
function recolectarSeccion5() { return { seccion: 5 }; }
function recolectarSeccion6() {
  var datos = {};
  for (var i = 0; i < 6; i++) {
    var respuesta = document.querySelector('input[name="katz' + i + '"]:checked');
    if (!respuesta) {
      throw new Error('Responde las seis actividades del Índice Katz antes de finalizar.');
    }
    datos['katz' + i] = parseInt(respuesta.value, 10);
  }
  return datos;
}

// =============================================
// GUARDADO POR SECCIÓN
// =============================================

async function guardarSeccion(seccion) {
  try {
    if (seccion === 0) {
      if (!valoracionId) valoracionId = sessionStorage.getItem('valoracionId');

      var datos = recolectarSeccion0();
      var body = new URLSearchParams();
      Object.keys(datos).forEach(function(clave) {
        if (clave !== 'serviciosSalud') body.append(clave, datos[clave] == null ? '' : datos[clave]);
      });
      datos.serviciosSalud.forEach(function(servicio) {
        body.append('serviciosSalud', servicio);
      });
      if (valoracionId) body.append('valoracionId', valoracionId);

      var res = await fetch('../api/valoraciones', { method: 'POST', body: body });
      var json = await res.json();
      if (!res.ok || !json.ok || !json.valoracionId) {
        throw new Error(json.mensaje || 'No se pudieron guardar los datos generales.');
      }
      valoracionId = json.valoracionId;
      sessionStorage.setItem('valoracionId', valoracionId);
    } else {
      if (!valoracionId) valoracionId = sessionStorage.getItem('valoracionId');
      if (!valoracionId) throw new Error('No se encontró la valoración activa.');

      var datosSeccion = window['recolectarSeccion' + seccion]();
      datosSeccion.valoracionId = valoracionId;
      datosSeccion.seccion = seccion;

      var resSeccion = await fetch('../api/valoraciones/seccion', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(datosSeccion)
      });
      var jsonSeccion = await resSeccion.json();
      if (!resSeccion.ok || !jsonSeccion.ok) {
        throw new Error(jsonSeccion.mensaje || 'No se pudo guardar la sección ' + (seccion + 1) + '.');
      }
    }

    mostrarToast('Guardado correctamente ✓');
    return true;
  } catch (e) {
    console.error('Error guardando sección', seccion, e);
    mostrarToast(e.message || 'Error de conexión al guardar.', true);
    return false;
  }
}

// =============================================
// FINALIZAR VALORACIÓN (sección 7)
// =============================================

async function finalizarYGuardar() {
  var guardado = await guardarSeccion(6);
  if (!guardado) return;

  if (!valoracionId) valoracionId = sessionStorage.getItem('valoracionId');
  if (!valoracionId) {
    mostrarToast('No se encontró la valoración activa.', true);
    return;
  }

  try {
    var res = await fetch('../api/valoraciones', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: new URLSearchParams({ valoracionId: valoracionId })
    });
    var json = await res.json();

    if (!res.ok || !json.ok) {
      throw new Error(json.mensaje || 'No se pudo finalizar la valoración.');
    }

    mostrarToast('Valoración completada. Regresando al panel…');
    sessionStorage.removeItem('valoracionId');
    window.location.replace('dashboard-estudiante.html');
  } catch (e) {
    console.error('Error al finalizar la valoración:', e);
    mostrarToast(e.message || 'Error de conexión al finalizar.', true);
  }
}

// =============================================
// HELPERS DE LECTURA DE CAMPOS
// =============================================

function val(id) {
  var el = document.getElementById(id);
  return el ? el.value : '';
}

function chks(name) {
  return Array.from(document.querySelectorAll('input[name="' + name + '"]:checked'))
              .map(function(el) { return el.value; });
}

function radio(name) {
  var el = document.querySelector('input[name="' + name + '"]:checked');
  return el ? el.value : '';
}

// =============================================
// TOAST DE NOTIFICACIÓN
// =============================================

function mostrarToast(mensaje, esError) {
  var toast = document.getElementById('toast-guardado');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'toast-guardado';
    toast.style.cssText = [
      'position:fixed', 'bottom:24px', 'right:24px',
      'padding:10px 20px', 'border-radius:8px',
      'font-family:Montserrat,sans-serif', 'font-size:0.82rem',
      'font-weight:600', 'z-index:9999',
      'transition:opacity 0.3s', 'box-shadow:0 4px 12px rgba(0,0,0,0.15)'
    ].join(';');
    document.body.appendChild(toast);
  }
  toast.style.background = esError ? '#c0392b' : '#27ae60';
  toast.style.color      = '#fff';
  toast.textContent      = mensaje;
  toast.style.opacity    = '1';
  clearTimeout(toast._timer);
  toast._timer = setTimeout(function() { toast.style.opacity = '0'; }, 2500);
}

// =============================================
// CARGA DE DATOS GUARDADOS AL RETOMAR
// =============================================

async function cargarDatosGuardados() {
  var id = sessionStorage.getItem('valoracionId');
  if (!id) return;
  valoracionId = id;

  try {
    var res  = await fetch('../api/valoraciones?id=' + id);
    var json = await res.json();
    if (!json.ok) return;

    // Sección 1 - paciente
    setVal('nombrePaciente',  json.nombrePaciente);
    setVal('edadPaciente',    json.edadPaciente);
    setVal('generoPaciente',  json.generoPaciente);
    setVal('lugarNacimiento', json.lugarNacimiento);
    setVal('domicilio',       json.domicilio);
    setVal('fechaIngreso',    json.fechaIngreso);
    setVal('religion',        json.religion);
    setVal('escolaridad',     json.escolaridad);
    setVal('estadoCivil',     json.estadoCivil);
    setVal('ocupacion',       json.ocupacion);
    setVal('dependencia',     json.dependencia);
    setVal('cuandoAcude',     json.cuandoAcude);
    setVal('responsable',     json.responsable);
    setChks('serviciosSalud', json.serviciosSalud);
    if (json.capazDecisiones != null) setVal('capazDecisiones', json.capazDecisiones ? 'Sí' : 'No');
    if (json.llevaTratamiento != null) setVal('llevaTratamiento', json.llevaTratamiento ? 'Sí' : 'No');

    // Sección 2 - entorno
    setChks('tipoPiso',           json.tipoPiso);
    setChks('tipoPared',          json.tipoPared);
    setChks('tipoTecho',          json.tipoTecho);
    setChks('tipoLuz',            json.tipoLuz);
    setChks('abastecimientoAgua', json.abastecimientoAgua);
    setChks('purificacionAgua',   json.purificacionAgua);
    setChks('drenaje',            json.drenaje);
    setChks('tratamientoBasura',  json.tratamientoBasura);
    setChks('faunaNociva',        json.faunaNociva);
    setChks('animalesDomesticos', json.animalesDomesticos);
    setVal('numAnimales',         json.numAnimales);
    setVal('animalesVacunados',   json.animalesVacunados);

    // Sección 2 - patrón de vida
    setVal('relacionFamiliar',     json.relacionFamiliar);
    setVal('ingresoEconomico',     json.ingresoEconomico);
    setVal('dependenciaEconomica', json.dependenciaEconomica);
    setRadio('nutricional',        json.estadoNutricional);
    setVal('peso', json.peso);
    setVal('talla',json.talla);
    setVal('imc', json.imc);
    setVal('cabello',      json.cabello);
    setVal('mucosas',      json.mucosas);
    setVal('piel',         json.piel);
    setVal('labios',       json.labios);
    setVal('encias',       json.encias);
    setVal('narizOrejas',  json.narizOrejas);
    setVal('unas',         json.unas);
    setVal('sistemaOseo',  json.sistemaOseo);
    setVal('estadoGeneral',json.estadoGeneral);
    setVal('kgSubidos',    json.kgSubidos);
    setVal('kgPerdidos',   json.kgPerdidos);
    setVal('dentadura',    json.dentadura);
    setVal('guisaAlimentos',      json.guisaAlimentos);
    setVal('problemaCavidad',     json.problemaCavidad);
    setVal('problemaDental',      json.problemaDental);
    setVal('problemaDigestion',   json.problemaDigestion);
    setVal('alimentosPuedeComer', json.alimentosPuedeComer);
    setChks('desayuno',    json.desayuno);
    setChks('comida',      json.comida);
    setChks('cena',        json.cena);
    setVal('cepillado',    json.cepillado);
    setVal('bano',         json.bano);
    setVal('cambioRopa',   json.cambioRopa);
    setChks('lavadoManos', json.lavadoManos);
    setVal('enfermedadPresente', json.enfermedadPresente);
    setVal('tieneTratamiento',   json.tieneTratamiento);
// Al final del bloque try, antes del catch:
// Determinar última sección con datos
return json.seccionActual || 0;
  } catch (e) {
      
    console.error('Error cargando:', e); return 0;
  }
}

function setVal(id, v) {
  var el = document.getElementById(id);
  if (el && v != null && v !== 'null') el.value = v;
}

function setChks(name, arr) {
  if (!arr) return;
  var vals = Array.isArray(arr) ? arr : [];
  document.querySelectorAll('input[name="' + name + '"]').forEach(function(el) {
    el.checked = vals.indexOf(el.value) > -1;
    if (el.checked) el.closest('.casilla-item').classList.add('marcada');
  });
}

function setRadio(name, v) {
  if (!v) return;
  var el = document.querySelector('input[name="' + name + '"][value="' + CSS.escape(v) + '"]');
  if (el) { el.checked = true; el.closest('.casilla-item').classList.add('marcada'); }
}
