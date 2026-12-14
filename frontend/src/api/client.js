function consulta(filtros) {
  const parametros = new URLSearchParams()
  for (const [campo, valor] of Object.entries(filtros)) {
    if (valor != null && valor !== '') parametros.set(campo, valor)
  }
  return parametros.size ? `?${parametros}` : ''
}

async function solicitar(ruta, { method = 'GET', datos, signal } = {}) {
  let respuesta
  let contenido
  try {
    respuesta = await fetch(`/api${ruta}`, {
      method,
      signal,
      headers: datos ? { 'Content-Type': 'application/json' } : undefined,
      body: datos ? JSON.stringify(datos) : undefined,
    })
    contenido = await respuesta.json()
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw Object.assign(new Error('No se pudo conectar con ReservaSmart. Comprueba que el servidor esté en ejecución.'), {
      codigo: 'SERVIDOR_NO_DISPONIBLE',
      status: respuesta?.status ?? 0,
      campos: {},
    })
  }

  if (!respuesta.ok) {
    throw Object.assign(new Error(contenido.mensaje || 'No se pudo completar la solicitud.'), {
      codigo: contenido.codigo || 'ERROR_SOLICITUD',
      status: respuesta.status,
      campos: contenido.campos ?? {},
    })
  }
  return contenido
}

export const api = {
  dashboard: (signal) => solicitar('/dashboard', { signal }),
  salas: (signal) => solicitar('/salas', { signal }),
  sala: (id, signal) => solicitar(`/salas/${id}`, { signal }),
  crearSala: (datos) => solicitar('/salas', { method: 'POST', datos }),
  editarSala: (id, datos) => solicitar(`/salas/${id}`, { method: 'PATCH', datos }),
  desactivarSala: (id) => solicitar(`/salas/${id}/desactivar`, { method: 'PATCH' }),
  disponibilidad: (salaId, { fecha, inicio }, signal) =>
    solicitar(`/salas/${salaId}/disponibilidad${consulta({ fecha, inicio })}`, { signal }),
  reservas: ({ salaId, fecha, estado } = {}, signal) =>
    solicitar(`/reservas${consulta({ salaId, fecha, estado })}`, { signal }),
  reserva: (id, signal) => solicitar(`/reservas/${id}`, { signal }),
  crearReserva: (datos) => solicitar('/reservas', { method: 'POST', datos }),
  cancelarReserva: (id) => solicitar(`/reservas/${id}/cancelar`, { method: 'PATCH' }),
}
