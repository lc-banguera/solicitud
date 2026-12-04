(() => {
  'use strict';
  const $ = (sel, root = document) => root.querySelector(sel);
  const $$ = (sel, root = document) => [...root.querySelectorAll(sel)];
  const normalizar = t => (t || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();

  /* ---------- Aviso (toast) ---------- */
  const toast = $('#toast');
  if (toast) {
    const cerrar = () => {
      toast.classList.add('saliendo');
      setTimeout(() => toast.remove(), 260);
    };
    $('[data-cerrar-toast]', toast)?.addEventListener('click', cerrar);
    setTimeout(cerrar, 8000);
  }
  // El aviso viaja en la URL; la limpiamos para que no reaparezca al recargar.
  const url = new URL(location.href);
  if (['aviso', 'correo', 'error'].some(k => url.searchParams.has(k))) {
    ['aviso', 'correo', 'error'].forEach(k => url.searchParams.delete(k));
    history.replaceState(null, '', url.pathname + url.search + url.hash);
  }

  /* ---------- Búsqueda y filtro por tipo (en el navegador) ---------- */
  const lista = $('#lista');
  if (lista) {
    const filas = $$('[data-fila]', lista);
    const buscar = $('#buscar');
    const tipo = $('#filtro-tipo');
    const contador = $('#contador');
    const sinResultados = $('#sin-resultados');

    const filtrar = () => {
      const q = normalizar(buscar?.value);
      const t = tipo?.value || '';
      let visibles = 0;
      filas.forEach(fila => {
        const coincide = (!q || normalizar(fila.dataset.texto).includes(q)) && (!t || fila.dataset.tipo === t);
        fila.hidden = !coincide;
        if (coincide) visibles++;
      });
      if (contador) contador.textContent = visibles;
      if (sinResultados) sinResultados.hidden = visibles > 0;
      lista.hidden = visibles === 0;
    };
    buscar?.addEventListener('input', filtrar);
    tipo?.addEventListener('change', filtrar);
  }

  /* ---------- Confirmación de la decisión ---------- */
  const dialogo = $('#dialogo');
  if (!dialogo) return;

  const form = $('#form-decision');
  const campoDecision = $('#decision-valor');
  const titulo = $('#dialogo-titulo');
  const texto = $('#dialogo-texto');
  const bloqueMotivo = $('#bloque-motivo');
  const motivo = $('#motivo');
  const errorMotivo = $('#motivo-error');
  const contador = $('#contador-motivo');
  const confirmar = $('#confirmar');
  const datos = dialogo.dataset;

  const escribir = (el, partes) => {
    el.replaceChildren(...partes.map(p => (typeof p === 'string' ? document.createTextNode(p) : p)));
  };
  const negrita = t => { const b = document.createElement('b'); b.textContent = t; return b; };

  const abrir = decision => {
    const rechaza = decision === 'RECHAZADA';
    campoDecision.value = decision;
    titulo.textContent = rechaza ? 'Rechazar solicitud' : 'Aprobar solicitud';
    escribir(texto, rechaza
      ? [negrita(datos.codigo), ' (', datos.tipo, ' de ', datos.solicitante, '). Cuéntale por qué no se puede aprobar: el motivo se guarda y se envía a ', negrita(datos.correo), '.']
      : [negrita(datos.codigo), ' (', datos.tipo, ' de ', datos.solicitante, ') quedará aprobada y avisaremos a ', negrita(datos.correo), '.']);
    bloqueMotivo.hidden = !rechaza;
    motivo.disabled = !rechaza;
    motivo.classList.remove('invalido');
    errorMotivo.hidden = true;
    confirmar.textContent = rechaza ? 'Confirmar rechazo' : 'Confirmar aprobación';
    confirmar.className = 'btn ' + (rechaza ? 'btn-confirmar-rechazo' : 'btn-aprobar');
    dialogo.showModal();
    if (rechaza) motivo.focus();
  };

  $$('[data-decision]').forEach(b => b.addEventListener('click', () => abrir(b.dataset.decision)));
  $$('[data-cerrar]', dialogo).forEach(b => b.addEventListener('click', () => dialogo.close()));
  // Clic fuera de la tarjeta cierra el diálogo.
  dialogo.addEventListener('mousedown', e => { if (e.target === dialogo) dialogo.close(); });

  motivo.addEventListener('input', () => {
    contador.textContent = `${motivo.value.length} / ${motivo.maxLength}`;
    if (motivo.value.trim()) { motivo.classList.remove('invalido'); errorMotivo.hidden = true; }
  });

  form.addEventListener('submit', e => {
    if (campoDecision.value === 'RECHAZADA' && !motivo.value.trim()) {
      e.preventDefault();
      motivo.classList.add('invalido');
      errorMotivo.hidden = false;
      motivo.focus();
      return;
    }
    confirmar.disabled = true; // evita doble envío
    confirmar.textContent = 'Guardando…';
  });
})();
