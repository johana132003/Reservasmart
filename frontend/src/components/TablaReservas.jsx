import { ChevronRight, Clock3, Eye, Plus, CircleX } from 'lucide-react'
import { Link } from 'react-router'
import { fechaCorta, sePuedeCancelar } from '../fechas'
import { Estado, NombreSala, Vacio } from './ui'

export function NuevaReserva() {
  return (
    <Link className="btn btn-primary" to="/disponibilidad">
      <Plus size={19} aria-hidden="true" /> Nueva reserva
    </Link>
  )
}

export default function TablaReservas({ reservas, salas, abrir }) {
  const porId = new Map(salas.map(sala => [sala.id, sala]))
  if (!reservas.length) {
    return <Vacio mensaje={abrir ? 'No hay reservas para esta consulta.' : 'No hay reservas próximas.'} />
  }
  return (
    <table className="table tabla-datos tabla-reservas" aria-labelledby="titulo-reservas">
      <thead>
        <tr>
          <th scope="col">Sala</th>
          <th scope="col">Fecha</th>
          <th scope="col">Horario</th>
          <th scope="col">Estado</th>
          <th scope="col" className="text-end">{abrir ? 'Acciones' : <span className="visually-hidden">Detalle</span>}</th>
        </tr>
      </thead>
      <tbody>
        {reservas.map(reserva => {
          const sala = porId.get(reserva.salaId) ?? { nombre: 'Sala ' + reserva.salaId }
          const detalle = 'Ver detalle de la reserva ' + reserva.id + ' de ' + sala.nombre
          return (
            <tr key={reserva.id}>
              <td><NombreSala sala={sala} /></td>
              <td data-label="Fecha"><time dateTime={reserva.fecha}>{fechaCorta(reserva.fecha)}</time></td>
              <td data-label="Horario">
                <span className="horas"><Clock3 size={15} aria-hidden="true" />{reserva.inicio} – {reserva.fin}</span>
              </td>
              <td data-label="Estado"><Estado reserva={reserva.estado} /></td>
              {abrir ? (
                <td className="acciones-fila" data-label="Acciones">
                  <button className="boton-icono" onClick={() => abrir(reserva.id)} title="Ver detalle" aria-label={detalle}>
                    <Eye size={18} />
                  </button>
                  {sePuedeCancelar(reserva) && (
                    <button className="boton-icono peligro" onClick={() => abrir(reserva.id, true)}
                      title="Cancelar reserva" aria-label={'Cancelar reserva ' + reserva.id + ' de ' + sala.nombre}>
                      <CircleX size={18} />
                    </button>
                  )}
                </td>
              ) : (
                <td className="celda-enlace">
                  <Link to={'/reservas?reserva=' + reserva.id} className="enlace-fila" aria-label={detalle}>
                    <ChevronRight size={19} />
                  </Link>
                </td>
              )}
            </tr>
          )
        })}
      </tbody>
    </table>
  )
}
