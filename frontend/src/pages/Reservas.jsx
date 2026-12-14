import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router'
import { ListFilter } from 'lucide-react'
import { api } from '../api/client'
import { fechaLarga, sePuedeCancelar } from '../fechas'
import TablaReservas, { NuevaReserva } from '../components/TablaReservas'
import { Aviso, Cabecera, Cargando, Estado, Modal } from '../components/ui'

function DialogoReserva({ id, salas, confirmar, cerrar, alCancelar }) {
  const [reserva, setReserva] = useState(null)
  const [error, setError] = useState('')
  const [cancelando, setCancelando] = useState(false)
  const [confirmacion, setConfirmacion] = useState(confirmar)

  useEffect(() => {
    const control = new AbortController()
    api.reserva(id, control.signal)
      .then(datos => { if (!control.signal.aborted) setReserva(datos) })
      .catch(e => { if (!control.signal.aborted) setError(e.message) })
    return () => control.abort()
  }, [id])

  async function cancelar() {
    if (cancelando) return
    setCancelando(true)
    try {
      await api.cancelarReserva(id)
      alCancelar()
    } catch (e) {
      setError(e.message)
      setCancelando(false)
    }
  }

  const sala = salas.find(s => s.id === reserva?.salaId)
  const posible = reserva && sePuedeCancelar(reserva)
  return (
    <Modal titulo={confirmacion ? 'Cancelar reserva' : 'Detalle de la reserva'} cerrar={cerrar} ocupado={cancelando}>
      {error && <Aviso>{error}</Aviso>}
      {!reserva && !error && <Cargando />}
      {reserva && (
        <>
          {confirmacion && (
            <p>{posible ? '¿Quieres cancelar esta reserva y liberar la franja?' : 'Esta reserva ya no se puede cancelar.'}</p>
          )}
          <dl className="detalle">
            <div><dt>Reserva</dt><dd>#{reserva.id}</dd></div>
            <div><dt>Sala</dt><dd>{sala?.nombre ?? 'Sala ' + reserva.salaId}</dd></div>
            <div><dt>Fecha</dt><dd>{fechaLarga(reserva.fecha)}</dd></div>
            <div><dt>Horario</dt><dd>{reserva.inicio} – {reserva.fin} (Bogotá)</dd></div>
            <div><dt>Estado</dt><dd><Estado reserva={reserva.estado} /></dd></div>
          </dl>
          <div className="acciones-modal">
            <button className="btn btn-light" onClick={cerrar} disabled={cancelando}>
              {confirmacion ? 'Volver' : 'Cerrar'}
            </button>
            {posible && (
              <button className="btn btn-danger" disabled={cancelando}
                onClick={confirmacion ? cancelar : () => setConfirmacion(true)}>
                {cancelando ? 'Cancelando…' : confirmacion ? 'Sí, cancelar reserva' : 'Cancelar reserva'}
              </button>
            )}
          </div>
        </>
      )}
    </Modal>
  )
}

const sinFiltros = { salaId: '', fecha: '', estado: '' }

export default function Reservas() {
  const [parametros, setParametros] = useSearchParams()
  const [filtros, setFiltros] = useState(sinFiltros)
  const [consulta, setConsulta] = useState(sinFiltros)
  const [salas, setSalas] = useState([])
  const [reservas, setReservas] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const id = parametros.get('reserva')

  useEffect(() => {
    const control = new AbortController()
    Promise.all([api.salas(control.signal), api.reservas(consulta, control.signal)])
      .then(([listaSalas, listaReservas]) => {
        if (control.signal.aborted) return
        setSalas(listaSalas)
        setReservas(listaReservas)
      })
      .catch(e => { if (!control.signal.aborted) setError(e.message) })
    return () => control.abort()
  }, [consulta])

  function consultar(valores) {
    setMensaje('')
    setError('')
    setReservas(null)
    setConsulta({ ...valores })
  }

  function abrir(reservaId, confirmar = false) {
    setParametros(confirmar ? { reserva: reservaId, cancelar: '1' } : { reserva: reservaId })
  }

  function cerrar() {
    setParametros({}, { replace: true })
  }

  function alCancelar() {
    cerrar()
    consultar(consulta)
    setMensaje('Reserva cancelada. La franja ha quedado libre.')
  }

  return (
    <>
      <Cabecera titulo="Reservas" descripcion="Consulta el historial y gestiona las próximas reservas.">
        <NuevaReserva />
      </Cabecera>
      <form className="panel filtros" onSubmit={e => { e.preventDefault(); consultar(filtros) }}>
        <div>
          <label className="form-label" htmlFor="sala">Sala</label>
          <select id="sala" className="form-select" value={filtros.salaId}
            onChange={e => setFiltros({ ...filtros, salaId: e.target.value })}>
            <option value="">Todas las salas</option>
            {salas.map(sala => <option key={sala.id} value={sala.id}>{sala.nombre}</option>)}
          </select>
        </div>
        <div>
          <label className="form-label" htmlFor="fecha">Fecha</label>
          <input type="date" className="form-control" id="fecha" value={filtros.fecha}
            onChange={e => setFiltros({ ...filtros, fecha: e.target.value })} />
        </div>
        <div>
          <label className="form-label" htmlFor="estado">Estado</label>
          <select className="form-select" id="estado" value={filtros.estado}
            onChange={e => setFiltros({ ...filtros, estado: e.target.value })}>
            <option value="">Todos los estados</option>
            <option value="CONFIRMADA">Confirmada</option>
            <option value="CANCELADA">Cancelada</option>
          </select>
        </div>
        <button className="btn btn-primary" type="submit"><ListFilter size={19} aria-hidden="true" /> Filtrar</button>
      </form>
      {error && <Aviso>{error} <button className="btn btn-light btn-sm" onClick={() => consultar(consulta)}>Reintentar</button></Aviso>}
      {mensaje && <Aviso tipo="exito" cerrar={() => setMensaje('')}>{mensaje}</Aviso>}
      <section className="panel" aria-labelledby="titulo-reservas">
        <div className="titulo-panel">
          <h2 id="titulo-reservas">Listado de reservas</h2>
          {Object.values(consulta).some(Boolean) && (
            <button type="button" className="enlace" onClick={() => { setFiltros(sinFiltros); consultar(sinFiltros) }}>
              Limpiar filtros
            </button>
          )}
        </div>
        {!reservas && !error && <Cargando />}
        {reservas && <TablaReservas salas={salas} reservas={reservas} abrir={abrir} />}
      </section>
      {/^[1-9]\d*$/.test(id) && (
        <DialogoReserva key={id} id={id} salas={salas} confirmar={parametros.get('cancelar') === '1'}
          cerrar={cerrar} alCancelar={alCancelar} />
      )}
    </>
  )
}
