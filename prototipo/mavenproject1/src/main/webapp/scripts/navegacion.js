// =============================================
// NAVEGACIÓN ENTRE PANTALLAS
// =============================================
function mostrar(id) {
  document.querySelectorAll('.pantalla').forEach(function(p) {
    p.classList.remove('activa');
  });
  document.getElementById(id).classList.add('activa');
}

function navegar(pagina) {
  window.location.href = pagina;
}

// =============================================
// NAVEGACIÓN ENTRE SECCIONES DEL FORMULARIO
// Con guardado automático al avanzar
// =============================================
var seccionActual = 0;
var totalSecciones = 7;
var guardandoSeccion = false; 
var cargandoInicial = false; // Evita doble clic

async function cambiarSeccion(n) {
  // Si está avanzando (no retrocediendo), guarda primero
  var avanzando = n > seccionActual;

  if (avanzando && !guardandoSeccion && !cargandoInicial && sessionStorage.getItem('modoLectura') !== 'true') {
    guardandoSeccion = true;

    // Deshabilitar botón Siguiente visualmente
    var btnSig = document.querySelector('#sec-' + seccionActual + ' .btn-nav:not(.btn-nav-prev)');
    if (btnSig) {
      btnSig.disabled    = true;
      btnSig.textContent = 'Guardando...';
    }

    await guardarSeccion(seccionActual);

    // Restaurar botón
    if (btnSig) {
      btnSig.disabled    = false;
      btnSig.textContent = seccionActual === 5 ? 'Siguiente →' : 'Siguiente →';
    }

    guardandoSeccion = false;
  }

  // Ocultar la sección actual.
  var secAnterior = document.getElementById('sec-' + seccionActual);
  if (secAnterior) secAnterior.classList.remove('activa');

  seccionActual = n;

  // Sincronizar todos los pasos, incluidos los que se saltaron al reanudar.
  for (var i = 0; i < totalSecciones; i++) {
    var paso = document.getElementById('paso-' + i);
    if (!paso) continue;
    paso.classList.remove('activo');
    if (i < seccionActual) {
      paso.classList.add('completado');
    } else if (i === seccionActual) {
      paso.classList.remove('completado');
      paso.classList.add('activo');
    }
  }

  var secNueva = document.getElementById('sec-' + seccionActual);
  if (secNueva) secNueva.classList.add('activa');

  window.scrollTo({ top: 0, behavior: 'smooth' });
}

// =============================================
// CASILLAS: marcar/desmarcar estilo
// =============================================
function toggleMarcada(input) {
  var label = input.closest('.casilla-item');
  if (input.type === 'radio') {
    document.querySelectorAll('input[name="' + input.name + '"]').forEach(function(r) {
      r.closest('.casilla-item').classList.remove('marcada');
    });
  }
  if (input.checked) {
    label.classList.add('marcada');
  } else {
    label.classList.remove('marcada');
  }
}