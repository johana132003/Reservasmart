import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ArrowRight, CalendarCheck, CalendarDays, CalendarX, DoorOpen } from 'lucide-react'
import { api } from '../api/client'
import { Aviso, Cargando } from '../components/ui'
import TablaReservas, { NuevaReserva } from '../components/TablaReservas'
import { fechaLarga, hoyBogota } from '../fechas'
import oficina from '../assets/oficina.svg'

function Indicador({ titulo, valor, icono: Icono, color }) {
  return (
    <div className="panel indicador">
      <span className={'icono-indicador ' + color}><Icono size={26} aria-hidden="true" /></span>
      <div><span>{titulo}</span><strong>{valor}</strong></div>
    </div>
  )
}

export default function Dashboard() {
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)

  useEffect(() => {
    const control = new AbortController()
    Promise.all([api.dashboard(control.signal), api.salas(control.signal)])
      .then(([dashboard, salas]) => {
        if (!control.signal.aborted) setDatos({ ...dashboard, salas })
      })
      .catch(e => { if (!control.signal.aborted) setError(e.message) })
    return () => control.abort()
  }, [revision])

  return (
    <>
      <header className="portada">
        <img src={oficina} alt="" />
        <div>
          <h1>Dashboard</h1>
          <p><CalendarDays size={17} aria-hidden="true" />{fechaLarga(hoyBogota())}</p>
          <NuevaReserva />
        </div>
      </header>
      {error && (
        <Aviso>{error} <button className="btn btn-light btn-sm" onClick={() => {
          setError('')
          setRevision(valor => valor + 1)
        }}>Reintentar</button></Aviso>
      )}
      {!datos && !error && <Cargando />}
      {datos && (
        <>
          <section className="indicadores" aria-label="Resumen de hoy">
            <Indicador icono={DoorOpen} titulo="Salas activas" valor={datos.salasActivas} color="azul" />
            <Indicador icono={CalendarCheck} titulo="Confirmadas hoy" valor={datos.confirmadasHoy} color="verde" />
            <Indicador icono={CalendarX} titulo="Canceladas hoy" valor={datos.canceladasHoy} color="rojo" />
          </section>
          <section className="panel" aria-labelledby="titulo-reservas">
            <div className="titulo-panel">
              <h2 id="titulo-reservas">Próximas reservas</h2>
              <Link to="/reservas">Ver todas <ArrowRight size={17} aria-hidden="true" /></Link>
            </div>
            <TablaReservas reservas={datos.proximas} salas={datos.salas} />
          </section>
        </>
      )}
    </>
  )
}
