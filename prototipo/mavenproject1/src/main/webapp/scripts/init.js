window.onload = function() {
  cambiarSeccion(0);
  generarPreguntasMmse();
  generarPreguntasGds();
  generarPreguntasKatz();
  cargandoInicial = true;
  cargarDatosGuardados().then(function() {
    // Siempre iniciar en Datos generales.
    // Los datos guardados se cargan, pero no se salta automáticamente
    // a otra sección ni se marcan pasos como completados sin revisión.
    cargandoInicial = false;
  });
  
 if (sessionStorage.getItem('modoLectura') === 'true') {
  document.querySelectorAll('input, select, textarea').forEach(function(el) {
    el.disabled = true;
  });
  document.querySelector('.btn-cerrar').onclick = function() {
    sessionStorage.removeItem('modoLectura');
    var rol = sessionStorage.getItem('usuarioRol');
    window.location.href = rol === 'maestro'
      ? 'dashboard-maestro.html'
      : 'dashboard-estudiante.html';
  };
}
};

function salir() {
  var rol = sessionStorage.getItem('usuarioRol');
  window.location.href = rol === 'maestro' ? 'dashboard-maestro.html' : 'dashboard-estudiante.html';
}
