import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { CheckCircle2, LockKeyhole, Search } from 'lucide-react'
import { api } from '../api/client'
import { hoyBogota, fechaLarga, inicioPasado } from '../fechas'
import { Cabecera, Modal, Aviso, Cargando, Vacio } from '../components/ui'

const horas = Array.from({ length: 10 }, (_, i) => String(i + 8).padStart(2, '0') + ':00')

export default function Disponibilidad() {
  const [salas, setSalas] = useState(null)
  const [intento, setIntento] = useState(0)
  const [filtros, setFiltros] = useState(null)
  const [consulta, setConsulta] = useState(null)
  const [resultado, setResultado] = useState(null)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState(null)
  const [franja, setFranja] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const enviando = useRef(false)

  useEffect(() => {
    const control = new AbortController()
    api.salas(control.signal).then(lista => {
      if (control.signal.aborted) return
      setSalas(lista)
      const sala = lista.find(s => s.activa) ?? lista[0]
      if (sala) {
        const inicial = { salaId: sala.id, fecha: hoyBogota(), inicio: '' }
        setFiltros(inicial)
        setConsulta(inicial)
      }
    }).catch(e => {
      if (!control.signal.aborted) setError(e.message)
    })
    return () => control.abort()
  }, [intento])

  useEffect(() => {
    if (!consulta) return
    const control = new AbortController()
    const { salaId, fecha, inicio } = consulta
    api.disponibilidad(salaId, { fecha, inicio }, control.signal).then(datos => {
      if (!control.signal.aborted) setResultado(datos)
    }).catch(e => {
      if (!control.signal.aborted) setError(e.message)
    })
    return () => control.abort()
  }, [consulta])

  function cambiar(cambios) {
    setFiltros({ ...filtros, ...cambios })
    setConsulta(null)
    setResultado(null)
    setError('')
    setAviso(null)
  }

  function consultar(evento) {
    evento.preventDefault()
    setAviso(null)
    setError('')
    setResultado(null)
    setConsulta({ ...filtros })
  }

  async function reservar() {
    if (enviando.current) return
    enviando.current = true
    setGuardando(true)
    const { salaId, fecha } = resultado
    try {
      await api.crearReserva({ salaId, fecha, inicio: franja.inicio })
      setAviso({ tipo: 'exito', mensaje: 'Reserva confirmada.' })
    } catch (e) {
      setAviso({ tipo: 'error', mensaje: e.message })
    } finally {
      setFranja(null)
      setGuardando(false)
      enviando.current = false
      // La franja puede haber caducado o haberse ocupado durante la confirmación.
      const hoy = hoyBogota()
      const actualizar = { ...consulta }
      if (fecha < hoy) actualizar.fecha = hoy
      if (inicioPasado(fecha, franja.inicio)) actualizar.inicio = ''
      setFiltros(actualizar)
      setResultado(null)
      setConsulta(actualizar)
    }
  }

  const sala = salas?.find(s => s.id === resultado?.salaId)
  const cargando = !error && (!salas || (consulta && !resultado))

  return (
    <>
      <Cabecera titulo="Disponibilidad" descripcion="Consulta los horarios de una sala y elige una franja para reservar." />

      {filtros && (
        <form className="panel filtros" onSubmit={consultar}>
          <div>
            <label className="form-label" htmlFor="sala">Sala</label>
            <select id="sala" className="form-select" value={filtros.salaId}
              onChange={e => cambiar({ salaId: Number(e.target.value) })}>
              {salas.map(s => (
                <option key={s.id} value={s.id}>{s.nombre}{s.activa ? '' : ' (inactiva)'}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="form-label" htmlFor="fecha">Fecha</label>
            <input id="fecha" className="form-control" type="date" min={hoyBogota()} required
              value={filtros.fecha} onChange={e => cambiar({ fecha: e.target.value, inicio: '' })} />
          </div>
          <div>
            <label className="form-label" htmlFor="inicio">Franja horaria</label>
            <select id="inicio" className="form-select" value={filtros.inicio}
              onChange={e => cambiar({ inicio: e.target.value })}>
              <option value="">Todas las franjas</option>
              {horas.filter(h => filtros.fecha && !inicioPasado(filtros.fecha, h)).map(h => (
                <option key={h} value={h}>{h}</option>
              ))}
            </select>
          </div>
          <button className="btn btn-primary" type="submit" disabled={cargando || guardando}>
            <Search size={18} aria-hidden="true" /> Consultar
          </button>
        </form>
      )}

      {aviso && (
        <Aviso tipo={aviso.tipo} cerrar={() => setAviso(null)}>
          {aviso.mensaje} {aviso.tipo === 'exito' && <Link to="/reservas">Ver reservas</Link>}
        </Aviso>
      )}
      {error && (
        <Aviso tipo="error">
          {error}
          {!salas && (
            <button className="btn btn-light ms-2" onClick={() => { setError(''); setIntento(intento + 1) }}>
              Reintentar
            </button>
          )}
        </Aviso>
      )}
      {cargando && <Cargando />}
      {salas?.length === 0 && <Vacio mensaje="Crea una sala en Salas para consultar su disponibilidad." />}
      {sala && (
        <section className="panel">
          <div className="titulo-panel">
            <div>
              <h2>{sala.nombre}</h2>
              <p>{fechaLarga(resultado.fecha)}</p>
            </div>
          </div>
          {!resultado.activa ? (
            <Vacio mensaje="La sala está inactiva y no admite reservas." />
          ) : resultado.franjas.length === 0 ? (
            <Vacio mensaje="No quedan franjas para esta fecha. Elige otro día." />
          ) : (
            <div className="franjas">
              {resultado.franjas.map(f => (
                <button key={f.inicio} className="franja" disabled={!f.disponible || guardando}
                  onClick={() => setFranja(f)}>
                  <strong>{f.inicio} – {f.fin}</strong>
                  <span>{f.disponible
                    ? <><CheckCircle2 size={16} aria-hidden="true" /> Libre</>
                    : <><LockKeyhole size={16} aria-hidden="true" /> Ocupada</>}
                  </span>
                </button>
              ))}
            </div>
          )}
        </section>
      )}

      {franja && (
        <Modal titulo="Confirmar reserva" cerrar={() => setFranja(null)} ocupado={guardando}>
          <dl className="detalle">
            <div><dt>Sala</dt><dd>{sala.nombre}</dd></div>
            <div><dt>Fecha</dt><dd>{fechaLarga(resultado.fecha)}</dd></div>
            <div><dt>Horario</dt><dd>{franja.inicio} – {franja.fin} (Bogotá)</dd></div>
          </dl>
          <div className="acciones-modal">
            <button className="btn btn-light" onClick={() => setFranja(null)} disabled={guardando}>Volver</button>
            <button className="btn btn-primary" onClick={reservar} disabled={guardando}>
              {guardando ? 'Reservando…' : 'Confirmar reserva'}
            </button>
          </div>
        </Modal>
      )}
    </>
  )
}
