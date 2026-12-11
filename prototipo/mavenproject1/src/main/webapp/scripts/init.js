window.onload = function() {
  cambiarSeccion(0);
  generarPreguntasMmse();
  generarPreguntasGds();
  generarPreguntasKatz();
  cargandoInicial = true;
  cargarDatosGuardados().then(function(seccion) {
    // En modo lectura se muestra la valoración desde el principio.
    if (sessionStorage.getItem('modoLectura') !== 'true' && seccion > 0) {
      cambiarSeccion(seccion);
    }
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
