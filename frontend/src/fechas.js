const reloj = new Intl.DateTimeFormat('es-CO', {
  timeZone: 'America/Bogota',
  year: 'numeric', month: '2-digit', day: '2-digit',
  hour: '2-digit', minute: '2-digit', hourCycle: 'h23',
})

function ahoraBogota() {
  const instante = new Date()
  const partes = reloj.formatToParts(instante)
  const { year, month, day, hour, minute } = Object.fromEntries(
    partes.map(({ type, value }) => [type, value]),
  )
  return {
    fecha: `${year}-${month}-${day}`,
    hora: `${hour}:${minute}`,
    enMinutoExacto: instante.getUTCSeconds() === 0 && instante.getUTCMilliseconds() === 0,
  }
}

export const hoyBogota = () => ahoraBogota().fecha

// Las fechas de la API son días de calendario, sin desplazamiento horario.
const larga = new Intl.DateTimeFormat('es-CO', { timeZone: 'UTC', dateStyle: 'full' })
const corta = new Intl.DateTimeFormat('es-CO', {
  timeZone: 'UTC', day: 'numeric', month: 'short', year: 'numeric',
})

export function fechaLarga(fecha) {
  const texto = larga.format(new Date(fecha))
  return texto[0].toUpperCase() + texto.slice(1)
}

export function fechaCorta(fecha) {
  return corta.format(new Date(fecha))
}

export function sePuedeCancelar(reserva) {
  const { fecha, hora } = ahoraBogota()
  return reserva.estado === 'CONFIRMADA' &&
    (reserva.fecha > fecha || (reserva.fecha === fecha && reserva.inicio > hora))
}

export function inicioPasado(fecha, inicio) {
  const ahora = ahoraBogota()
  if (fecha !== ahora.fecha) return fecha < ahora.fecha
  if (inicio !== ahora.hora) return inicio < ahora.hora
  return !ahora.enMinutoExacto
}
